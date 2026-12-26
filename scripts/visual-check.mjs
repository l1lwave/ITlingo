#!/usr/bin/env node
// Visual check of a checkout's frontend in real (headless) Chrome at phone size.
//
// It builds the checkout's frontend, starts the checkout's backend on its own port with the
// `itlingo_smoke` database, serves the build through a tiny local server that proxies /api (without
// an Origin header, so CORS is not involved), registers a throwaway test user, walks through the main
// screens in Russian and English, and saves a screenshot of each. It also fails on console errors,
// CSP violations, a session token readable by scripts, uncaught exceptions, failed API calls and horizontal overflow.
//
// It never touches the developer's app (5173 / 8081) or the `itlingo` database.
//
// Usage: node scripts/visual-check.mjs <checkout-path> [output-dir]
// Exit codes: 0 all checks passed, 1 a check failed, 2 bad usage or missing tools.
import { spawn, spawnSync } from 'node:child_process';
import { randomBytes } from 'node:crypto';
import { createServer } from 'node:http';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, readdirSync, rmSync, statSync, writeFileSync } from 'node:fs';
import { homedir, tmpdir } from 'node:os';
import { extname, join, resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

const BACKEND_PORT = Number(process.env.VISUAL_BACKEND_PORT || 8091);
const WEB_PORT = Number(process.env.VISUAL_WEB_PORT || 5175);
const CDP_PORT = Number(process.env.VISUAL_CDP_PORT || 9334);
const VIEWPORT = { width: 390, height: 844 };
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

const checkout = process.argv[2] ? resolve(process.argv[2]) : '';
if (!checkout || !existsSync(join(checkout, 'frontend/package.json')) || !existsSync(join(checkout, 'backend/pom.xml'))) {
  console.error('usage: node scripts/visual-check.mjs <checkout-path> [output-dir]');
  process.exit(2);
}
const outDir = resolve(process.argv[3] || join(tmpdir(), `itlingo-visual-${Date.now()}`));
mkdirSync(outDir, { recursive: true });

function findChrome() {
  if (process.env.CHROME && existsSync(process.env.CHROME)) return process.env.CHROME;
  const base = join(homedir(), '.cache/puppeteer/chrome-headless-shell');
  if (!existsSync(base)) return null;
  const versions = readdirSync(base).sort().reverse();
  for (const v of versions) {
    for (const d of readdirSync(join(base, v))) {
      const bin = join(base, v, d, 'chrome-headless-shell');
      if (existsSync(bin)) return bin;
    }
  }
  return null;
}

function portBusy(port) {
  return spawnSync('lsof', ['-ti', `tcp:${port}`, '-sTCP:LISTEN']).stdout.toString().trim() !== '';
}

const chromeBin = findChrome();
if (!chromeBin) {
  console.error('VISUAL FAIL: chrome-headless-shell not found (set CHROME=<path> to a Chrome or headless shell binary)');
  process.exit(2);
}
for (const p of [BACKEND_PORT, WEB_PORT, CDP_PORT]) {
  if (portBusy(p)) { console.error(`VISUAL FAIL: port ${p} is already in use`); process.exit(1); }
}
if (!existsSync(join(checkout, 'frontend/node_modules'))) {
  console.error('VISUAL FAIL: frontend/node_modules is missing; run `npm ci` in the checkout first');
  process.exit(2);
}

// The pages get the checkout's own security headers, so a CSP mistake is reported as a violation below.
const headersFile = join(checkout, 'frontend/security-headers.js');
if (!existsSync(headersFile)) {
  console.error('VISUAL FAIL: frontend/security-headers.js is missing; the pages would be checked without their CSP');
  process.exit(1);
}
const pageHeaders = (await import(pathToFileURL(headersFile))).securityHeaders;

// Database credentials: the environment, else backend/.env of the repository holding this script, else of the checkout.
function dbSetting(name) {
  if (process.env[name]) return process.env[name];
  for (const file of [join(import.meta.dirname, '../backend/.env'), join(checkout, 'backend/.env')]) {
    if (!existsSync(file)) continue;
    const line = readFileSync(file, 'utf8').split('\n').find((l) => l.startsWith(`${name}=`));
    if (line && line.length > name.length + 1) return line.slice(name.length + 1);
  }
  console.error(`VISUAL FAIL: ${name} is not set: run scripts/init-dev-env.sh or export it`);
  process.exit(2);
}
const backendSettings = {
  JWT_SECRET: randomBytes(48).toString('base64'), // random, only for this run
  SESSION_COOKIE_SECURE: 'false', // the pages are served over http
  SPRING_DATASOURCE_USERNAME: dbSetting('SPRING_DATASOURCE_USERNAME'),
  SPRING_DATASOURCE_PASSWORD: dbSetting('SPRING_DATASOURCE_PASSWORD'),
};

const issues = [];
const children = [];
let server;
let chromeProfile;

function cleanup() {
  // Every child leads its own process group, so this also stops the JVM that spring-boot:run forks. Never kill by
  // port: the listener may belong to another visual check that started at the same time.
  for (const child of children) { try { process.kill(-child.pid, 'SIGTERM'); } catch { /* already gone */ } }
  if (server) server.close();
  if (chromeProfile) rmSync(chromeProfile, { recursive: true, force: true, maxRetries: 10 });
}
process.on('exit', cleanup);
for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => process.exit(1));

// Ends the run at once: a request to a dead Chrome or backend would otherwise wait forever.
function abort(reason) {
  console.error(`VISUAL FAIL: ${reason}`);
  process.exit(1);
}
const TIME_LIMIT_S = 240;
setTimeout(() => abort(`not finished within ${TIME_LIMIT_S} s`), TIME_LIMIT_S * 1000);

// 1. Build the checkout's frontend.
const build = spawnSync('npm', ['run', 'build'], { cwd: join(checkout, 'frontend'), encoding: 'utf8', timeout: 120_000 });
if (build.status !== 0) {
  console.error('VISUAL FAIL: frontend build failed\n' + (build.stdout + build.stderr).split('\n').slice(-20).join('\n'));
  process.exit(1);
}
const dist = join(checkout, 'frontend/dist');

// 2. Start the checkout's backend on its own port and database.
if (portBusy(BACKEND_PORT)) abort(`port ${BACKEND_PORT} was taken during the build (another visual check?)`);
const backendLog = [];
const backend = spawn('mvn', ['-B', 'spring-boot:run'], {
  detached: true,
  cwd: join(checkout, 'backend'),
  env: {
    ...process.env,
    ...backendSettings,
    SERVER_PORT: String(BACKEND_PORT),
    SPRING_DATASOURCE_URL: 'jdbc:mysql://localhost:3306/itlingo_smoke?createDatabaseIfNotExist=true',
  },
});
children.push(backend);
backend.stdout.on('data', (d) => backendLog.push(d.toString()));
backend.stderr.on('data', (d) => backendLog.push(d.toString()));
const started = await (async () => {
  for (let i = 0; i < 150; i++) {
    const log = backendLog.join('');
    // Failures first: the content seeder runs after Spring logs "Started", so its crash comes later.
    if (/APPLICATION FAILED|Application run failed|BUILD FAILURE/.test(log) || backend.exitCode !== null) return false;
    // Ready only after the seeder's summary line, so no request races the seeding transaction.
    if (/Started .* in .* seconds/.test(log) && /Content seeder:/.test(log)) return true;
    await sleep(1000);
  }
  return false;
})();
if (!started) {
  const lines = backendLog.join('').replace(/\x1b\[[0-9;]*m/g, '').split('\n').filter((l) => /ERROR|Caused by|FAILED/.test(l));
  console.error('VISUAL FAIL: backend did not start\n' + lines.slice(0, 15).join('\n'));
  process.exit(1);
}
backend.on('exit', () => abort('the backend stopped during the check'));
if (backend.exitCode !== null) abort('the backend stopped during the check');

// 3. Serve the build and proxy /api to the backend (no Origin header -> no CORS involvement).
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.svg': 'image/svg+xml',
  '.png': 'image/png', '.woff2': 'font/woff2', '.webmanifest': 'application/manifest+json', '.json': 'application/json' };
server = createServer(async (req, res) => {
  try {
    if (req.url.startsWith('/api/')) {
      const chunks = [];
      for await (const c of req) chunks.push(c);
      const headers = { ...req.headers };
      delete headers.host; delete headers.origin; delete headers.referer; delete headers['content-length'];
      const upstream = await fetch(`http://localhost:${BACKEND_PORT}${req.url}`, {
        method: req.method, headers, body: chunks.length ? Buffer.concat(chunks) : undefined,
      });
      const answer = { 'content-type': upstream.headers.get('content-type') || 'application/json' };
      // The session is a cookie (ADR 0014). The request's Cookie header is passed on with the others above.
      const setCookie = upstream.headers.getSetCookie();
      if (setCookie.length) answer['set-cookie'] = setCookie;
      res.writeHead(upstream.status, answer);
      res.end(Buffer.from(await upstream.arrayBuffer()));
      return;
    }
    let file = join(dist, decodeURIComponent(req.url.split('?')[0]));
    if (!file.startsWith(dist) || !existsSync(file) || statSync(file).isDirectory()) file = join(dist, 'index.html');
    res.writeHead(200, { ...pageHeaders, 'content-type': MIME[extname(file)] || 'application/octet-stream' });
    res.end(readFileSync(file));
  } catch (e) {
    res.writeHead(502); res.end(String(e));
  }
});
await new Promise((r) => server.listen(WEB_PORT, '127.0.0.1', r));
const BASE = `http://localhost:${WEB_PORT}`;

// 4. Headless Chrome over the DevTools protocol.
chromeProfile = mkdtempSync(join(tmpdir(), 'itlingo-visual-chrome-'));
const chrome = spawn(chromeBin, [`--remote-debugging-port=${CDP_PORT}`, `--user-data-dir=${chromeProfile}`,
  '--no-first-run', '--hide-scrollbars', 'about:blank'], { stdio: 'ignore', detached: true });
children.push(chrome);
chrome.on('exit', () => abort('Chrome stopped during the check'));
let target;
for (let i = 0; i < 50 && !target; i++) {
  try { target = (await (await fetch(`http://127.0.0.1:${CDP_PORT}/json/list`)).json()).find((t) => t.type === 'page'); } catch { /* not up yet */ }
  if (!target) await sleep(200);
}
if (!target) abort('Chrome did not open its DevTools port');
const ws = new WebSocket(target.webSocketDebuggerUrl);
ws.addEventListener('close', () => abort('the DevTools connection to Chrome was closed'));
await new Promise((r) => ws.addEventListener('open', r, { once: true }));
let nextId = 1;
const pending = new Map();
let currentStep = 'startup';
ws.addEventListener('message', (m) => {
  const msg = JSON.parse(m.data);
  if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg.result || {}); pending.delete(msg.id); return; }
  if (msg.method === 'Runtime.exceptionThrown') {
    issues.push(`[${currentStep}] uncaught exception: ${msg.params.exceptionDetails.exception?.description?.split('\n')[0] || msg.params.exceptionDetails.text}`);
  } else if (msg.method === 'Runtime.consoleAPICalled' && msg.params.type === 'error') {
    issues.push(`[${currentStep}] console.error: ${msg.params.args.map((a) => a.value ?? a.description ?? '').join(' ').slice(0, 200)}`);
  } else if (msg.method === 'Log.entryAdded' && msg.params.entry.source === 'security' && msg.params.entry.level === 'error') {
    // CSP violations are browser log entries, not console.error calls.
    issues.push(`[${currentStep}] security: ${msg.params.entry.text.slice(0, 300)}`);
  } else if (msg.method === 'Network.responseReceived') {
    const { url, status } = msg.params.response;
    if (url.includes('/api/') && status >= 500) issues.push(`[${currentStep}] API ${status}: ${url}`);
  }
});
const send = (method, params = {}) => new Promise((resolveSend) => {
  const id = nextId++; pending.set(id, resolveSend); ws.send(JSON.stringify({ id, method, params }));
});
const evaluate = async (expression) => {
  const r = await send('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true });
  if (r.exceptionDetails) throw new Error(`[${currentStep}] script error: ${r.exceptionDetails.text}`);
  return r.result.value;
};
await send('Runtime.enable'); await send('Page.enable'); await send('Network.enable'); await send('Log.enable');
await send('Emulation.setDeviceMetricsOverride', { ...VIEWPORT, deviceScaleFactor: 2, mobile: true });
await send('Emulation.setTouchEmulationEnabled', { enabled: true });
// Reduced motion makes screenshots stable (no mid-animation frames).
await send('Emulation.setEmulatedMedia', { features: [{ name: 'prefers-reduced-motion', value: 'reduce' }] });

const shots = [];
async function go(path) { await send('Page.navigate', { url: BASE + path }); await sleep(1800); }
async function shot(name) {
  currentStep = name;
  const overflow = await evaluate('document.documentElement.scrollWidth - window.innerWidth');
  if (overflow > 0) issues.push(`[${name}] horizontal overflow of ${overflow}px`);
  const { data } = await send('Page.captureScreenshot', { format: 'png' });
  const file = join(outDir, `${String(shots.length + 1).padStart(2, '0')}-${name}.png`);
  writeFileSync(file, Buffer.from(data, 'base64'));
  shots.push(file);
}
const clickLastButton = `(() => { const b = [...document.querySelectorAll('button.btn, a.btn')].filter(e => !e.disabled).pop(); if (!b) throw new Error('no .btn to click'); b.click(); return b.textContent; })()`;
const pickOption = (i) => `(() => { const o = document.querySelectorAll('.quiz-option'); if (!o[${i}]) throw new Error('option ${i} missing'); o[${i}].click(); return o.length; })()`;

// ADR 0014: the session token must be out of reach of page scripts.
async function checkNoTokenInScripts() {
  const found = await evaluate(`(() => {
    const jwt = /eyJ[\\w-]+\\.[\\w-]+\\.[\\w-]+/;
    const places = [];
    for (const [name, storage] of [['localStorage', localStorage], ['sessionStorage', sessionStorage]]) {
      for (let i = 0; i < storage.length; i++) if (jwt.test(storage.getItem(storage.key(i)))) places.push(name + '.' + storage.key(i));
    }
    return places.join(', ');
  })()`);
  if (found) issues.push(`[${currentStep}] a session token is readable by scripts in ${found}`);
  // document.cookie would prove nothing: pages are outside the cookie's path. So the browser is asked for its flags.
  // Never print the cookie itself: its value is the token.
  const { cookies = [] } = await send('Network.getCookies', { urls: [`${BASE}/api/auth/me`] });
  const session = cookies.find((c) => c.name === 'itlingo_session');
  if (!session) issues.push(`[${currentStep}] no session cookie after sign-in`);
  else if (!session.httpOnly || session.sameSite !== 'Strict') {
    issues.push(`[${currentStep}] session cookie: httpOnly=${session.httpOnly}, sameSite=${session.sameSite}; expected true, Strict`);
  }
}

let failed = false;
try {
  const email = `visual-${Date.now()}@example.test`;
  for (const lang of ['ru', 'en']) {
    currentStep = `setup-${lang}`;
    await go('/login');
    await evaluate(`localStorage.clear(); localStorage.setItem('itlingo.lang', '${lang}'); true`);
    await go('/login');
    await shot(`login-${lang}`);

    // Fresh user per language, so the lesson flow always reaches the streak screen. Signs in like the web app: the
    // backend sets the session cookie, and only the profile goes to localStorage.
    const reg = await evaluate(`fetch('/api/auth/register', { method: 'POST',
      headers: { 'Content-Type': 'application/json', 'X-ITlingo-Client': 'web' },
      body: JSON.stringify({ name: 'Visual Check', email: '${lang}-${email}', password: 'visual123' }) })
      .then(async r => { const s = await r.json(); if ('token' in s) return 'a token in the body';
        if (r.ok) localStorage.setItem('itlingo.session', JSON.stringify(s)); return r.status; })`);
    if (reg !== 201) throw new Error(`registration failed with ${reg}`);

    await go('/'); await shot(`path-${lang}`);
    await checkNoTokenInScripts();
    await go('/profile'); await shot(`profile-${lang}`);

    // Full one-question lesson FIRST, while the new user's streak is still 0, so the streak grows
    // during this lesson and the streak screen appears (git: option 0 is correct).
    await go('/topics/git/lesson'); await shot(`quiz-${lang}`);
    await evaluate(pickOption(0)); await sleep(200);
    await evaluate(clickLastButton); await sleep(1500); await shot(`quiz-correct-${lang}`);
    await evaluate(clickLastButton); await sleep(1500); await shot(`lesson-complete-${lang}`);
    await evaluate(clickLastButton); await sleep(1500); await shot(`streak-${lang}`);
    await evaluate(clickLastButton); await sleep(1500); await shot(`path-after-lesson-${lang}`);

    // Wrong answer in a two-question topic (java: option 0 is wrong).
    await go('/topics/java/lesson');
    await evaluate(pickOption(0)); await sleep(200);
    await evaluate(clickLastButton); await sleep(1500); await shot(`quiz-wrong-${lang}`);

    // Practice area (ADR 0006): the wrong java answer above is now a mistake to review.
    await go('/practice'); await shot(`practice-${lang}`);
    await go('/practice/mistakes'); await shot(`mistakes-${lang}`);
    await go('/practice/cards'); await shot(`cards-${lang}`);
    await checkNoTokenInScripts();
  }
} catch (e) {
  failed = true;
  issues.push(`scenario stopped: ${e.message}`);
}

ws.close();
console.log(`Screenshots (${shots.length}) in ${outDir}:`);
for (const s of shots) console.log('  ' + s);
if (issues.length || failed) {
  console.log('VISUAL FAIL:');
  for (const i of issues) console.log('  - ' + i);
  process.exit(1);
}
console.log('VISUAL OK: no console errors, no CSP violations, no token readable by scripts, no uncaught exceptions, no 5xx API calls, no horizontal overflow. Now LOOK at every screenshot.');
process.exit(0);
