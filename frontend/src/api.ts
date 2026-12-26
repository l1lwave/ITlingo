import type { Lang } from './i18n';
import {
  clearSignOutPending,
  endSession,
  expireSession,
  getAuth,
  isSignOutPending,
  startSession,
  toSession,
  type Session,
} from './session';

export type Topic = { slug: string; title: string; description: string };
// PROGRAMMING courses are programming languages; LANGUAGE is English for IT (ADR 0005).
export type Course = { slug: string; title: string; kind: 'PROGRAMMING' | 'LANGUAGE' };
// Exercise types (ADR 0007, ADR 0008). A missing or null type means CHOICE (older backends, older rows).
export type QuestionType = 'CHOICE' | 'TRANSLATE' | 'LISTEN' | 'WORD_BANK' | 'TRANSCRIBE' | 'MATCH';
// Direction of a TRANSLATE or WORD_BANK question: RU_EN = translate Russian into English.
export type TranslationDirection = 'RU_EN' | 'EN_RU';
// TRANSLATE has no options and the prompt is the source sentence; LISTEN carries the English passage
// the client reads aloud (TRANSCRIBE too). WORD_BANK carries the shuffled tiles (correct words and
// decoys, not marked); MATCH carries the left and right items, each side shuffled, without the pairing.
// Never includes the correct answer or the accepted translations. Lists that do not apply are empty;
// older backends may omit them.
export type Question = {
  id: number;
  prompt: string;
  options: string[];
  type?: QuestionType | null;
  direction?: TranslationDirection | null;
  audioText?: string | null;
  bank?: string[] | null;
  left?: string[] | null;
  right?: string[] | null;
};
// One MATCH pair: [index into Question.left, index into Question.right] as received by the client.
export type IndexPair = [number, number];
// A question whose latest attempt by the user was wrong (ADR 0006); never includes the correct answer.
export type MistakeQuestion = Question & { topicSlug: string };
export type AnswerResult = {
  correct: boolean;
  correctIndex: number;
  explanation: string;
  xpGained: number;
  totalXp: number;
  streakDays: number;
  // Text types (TRANSLATE, WORD_BANK, TRANSCRIBE; correctIndex is then -1): match 0-100 and the closest
  // accepted answer. MATCH: score is the percent of right pairs, expected is null. Null for CHOICE, LISTEN.
  score?: number | null;
  expected?: string | null;
  // Text types only: passed, but differs from the closest accepted answer only by a/an/the.
  // Always set on the client: answer() and answerText() default it to false when missing.
  articleOnly: boolean;
};
// Wire shape of POST /api/answers: older backends do not send articleOnly.
type AnswerResponse = Omit<AnswerResult, 'articleOnly'> & { articleOnly?: boolean | null };
const toAnswerResult = (r: AnswerResponse): AnswerResult => ({ ...r, articleOnly: r.articleOnly === true });
// Longest text answer the backend accepts (Question.MAX_ANSWER_LENGTH).
export const MAX_ANSWER_LENGTH = 500;
export type Stats = { xp: number; streakDays: number };
// Per-topic progress, in the order of GET /api/topics: correct = questions answered correctly at least once.
export type TopicProgress = { slug: string; total: number; correct: number };
// IT English flashcard (ADR 0006 point 4); meaning follows the interface language, term and example stay English.
export type Flashcard = { slug: string; term: string; meaning: string; example: string };

// Theory (ADR 0013, plan 2026-12-20). Public reads; the reader renders the blocks, the client never parses markdown.
export type TheoryCourse = { slug: string; title: string };
export type TheoryChapter = { slug: string; title: string; questionCount: number };
// Clickable English word; key is the lowercase glossary key (apostrophes normalised to ').
export type TheoryInline =
  | { type: 'word'; text: string; key: string }
  | { type: 'text'; text: string }
  | { type: 'code'; text: string }
  | { type: 'strong'; inlines: TheoryInline[] }
  | { type: 'em'; inlines: TheoryInline[] }
  // chapter + anchor for links to another chapter (or this one); href for external links.
  | { type: 'link'; inlines: TheoryInline[]; chapter?: string | null; anchor?: string | null; href?: string | null }
  | { type: 'br' };
export type TheoryListItem = { depth: number; inlines: TheoryInline[] };
export type TheoryBlock =
  | { type: 'heading'; level: number; id: string; inlines: TheoryInline[] }
  | { type: 'paragraph'; inlines: TheoryInline[] }
  | { type: 'list'; ordered: boolean; items: TheoryListItem[] }
  | { type: 'code'; language: string; text: string }
  | { type: 'table'; head: TheoryInline[][]; rows: TheoryInline[][][] }
  | { type: 'image'; src: string; alt: string }
  | { type: 'quote'; inlines: TheoryInline[] }
  | { type: 'rule' };
export type TheoryChapterContent = { slug: string; title: string; blocks: TheoryBlock[] };
// Russian translation per lowercase English word.
export type TheoryGlossary = Record<string, string>;

// Start of Google sign-in (ADR 0010): a plain navigation, the backend redirects to Google and back.
// Same base as request() below (relative, through the Vite proxy in development).
export const GOOGLE_SIGN_IN_URL = '/api/auth/oauth2/google';

// ApiError status when no response arrived at all (offline, connection dropped, server unreachable).
export const NO_RESPONSE = 0;

// Thrown by every API call that gets a non-2xx response or no response; status lets callers map errors.
// The message is for debugging only: screens show requestErrorMessage() or errorMessage() instead.
export class ApiError extends Error {
  status: number;

  constructor(message: string, status: number) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

// Marks the web app: the backend then keeps the session in an HttpOnly cookie instead of returning a token, and
// accepts the cookie on requests that change something (CSRF protection, ADR 0014).
const CLIENT_HEADERS = { 'X-ITlingo-Client': 'web' };

// Signing out must not hang on a slow connection.
const SIGN_OUT_TIMEOUT_MS = 5000;
// A sign-in that hangs would keep the other tabs from signing in or out (see COOKIE_LOCK).
const SIGN_IN_TIMEOUT_MS = 15000;

const isRejected = (status: number) => status === 401 || status === 403;

async function send(path: string, options: RequestInit = {}): Promise<Response> {
  try {
    return await fetch(path, { ...options, headers: { 'Content-Type': 'application/json', ...CLIENT_HEADERS } });
  } catch {
    throw new ApiError('No response', NO_RESPONSE);
  }
}

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await send(path, options);
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    throw new ApiError(body?.error ?? `Request failed (${res.status})`, res.status);
  }
  return res.json() as Promise<T>;
}

// A request that needs a signed-in user; the browser adds the session cookie. The backend answers 403 (not 401)
// when the cookie is missing, invalid or expired. Network errors and 5xx never end the session.
async function userRequest<T>(path: string, options?: RequestInit): Promise<T> {
  const { epoch } = getAuth();
  try {
    return await request<T>(path, options);
  } catch (error) {
    if (error instanceof ApiError && isRejected(error.status)) await checkSession(epoch);
    throw error;
  }
}

let sessionCheck: { epoch: number; done: Promise<void> } | null = null;

// Several requests can be refused at once; they share one check.
function checkSession(epoch: number): Promise<void> {
  if (epoch !== getAuth().epoch || signingOut) return Promise.resolve();
  if (sessionCheck?.epoch !== epoch) {
    const check = { epoch, done: askWhoIsSignedIn(epoch) };
    sessionCheck = check;
    void check.done.finally(() => {
      if (sessionCheck === check) sessionCheck = null;
    });
  }
  return sessionCheck.done;
}

// The refused request may have carried an older cookie than the browser has now (another tab signed in again), and
// scripts cannot compare cookies. So the backend is asked about the current one before the session ends.
async function askWhoIsSignedIn(epoch: number): Promise<void> {
  let current: Session | null;
  try {
    current = toSession(await request<unknown>('/api/auth/me'));
  } catch (error) {
    if (!(error instanceof ApiError) || !isRejected(error.status)) return; // unknown: keep the session
    current = null;
  }
  const auth = getAuth();
  if (auth.epoch !== epoch) return; // a session started or ended in the meantime
  if (current === null) expireSession();
  else if (current.userId !== auth.session?.userId) startSession(current);
}

// Sign-ins and sign-outs change the one cookie that all tabs share, so they run one at a time across tabs: the
// answer to an old sign-out can never remove the cookie of a newer sign-in. Browsers offer locks on https and
// localhost only; elsewhere the order holds within this tab.
const COOKIE_LOCK = 'itlingo.session-cookie';
let lastCookieTask: Promise<unknown> = Promise.resolve();

function changeCookie<T>(task: () => Promise<T>, signal?: AbortSignal): Promise<T> {
  if (navigator.locks) return navigator.locks.request(COOKIE_LOCK, { signal }, task);
  const run = lastCookieTask.then(task);
  lastCookieTask = run.catch(() => undefined);
  return run;
}

// The sign-out of this tab that is on its way, if any.
let signingOut: Promise<boolean> | null = null;

// True when the cookie is gone, or when onlyIf says that there is nothing to sign out any more. The time limit covers
// the wait for other tabs too.
function removeCookie(onlyIf: () => boolean = () => true): Promise<boolean> {
  const signal = AbortSignal.timeout(SIGN_OUT_TIMEOUT_MS);
  signingOut ??= changeCookie(
    async () => !onlyIf() || (await send('/api/auth/logout', { method: 'POST', signal })).ok,
    signal,
  )
    .catch(() => false)
    .finally(() => {
      signingOut = null;
    });
  return signingOut;
}

// Login, registration and the Google code exchange: the cookie arrives with the response, the body is the profile.
function signInRequest(path: string, body: object): Promise<Session> {
  return changeCookie(async () => {
    // Starts here, so waiting for another tab does not use up the time.
    const signal = AbortSignal.timeout(SIGN_IN_TIMEOUT_MS);
    const answer = await request<unknown>(path, { method: 'POST', body: JSON.stringify(body), signal }).catch(
      (error: unknown) => {
        // The time can also run out while the body is read. The cookie may be set by then; without a profile the
        // app stays on the login screen, and the next sign-in replaces the cookie.
        throw signal.aborted ? new ApiError('No response', NO_RESPONSE) : error;
      },
    );
    const session = toSession(answer);
    if (!session) throw new ApiError('Unexpected sign-in response', NO_RESPONSE);
    // Before the lock is released, so a waiting retry of an old sign-out leaves the new cookie alone.
    clearSignOutPending();
    return session;
  });
}

function langQuery(lang: Lang): string {
  return new URLSearchParams({ lang }).toString();
}

export const api = {
  register: (email: string, displayName: string, password: string) =>
    signInRequest('/api/auth/register', { name: displayName, email, password }),
  login: (email: string, password: string) => signInRequest('/api/auth/login', { email, password }),
  // Trades the one-time code from /login?code=... after Google sign-in for the session (ADR 0010);
  // same response as login. A code works once and for at most 60 seconds.
  googleExchange: (code: string) => signInRequest('/api/auth/google/exchange', { code }),
  // Signs the user out. The session ends in this browser even when the backend does not confirm that the cookie is
  // gone; the sign-out then stays pending, see retrySignOut.
  signOut: async (): Promise<void> => {
    const { epoch } = getAuth();
    const confirmed = await removeCookie();
    // Unless another tab has changed the session in the meantime.
    if (getAuth().epoch === epoch) endSession(confirmed);
  },
  // Finishes a pending sign-out. Does nothing when there is none, or when a new sign-in has replaced the cookie.
  retrySignOut: async (): Promise<void> => {
    if (getAuth().signOutFailed && (await removeCookie(isSignOutPending))) clearSignOutPending();
  },
  // True unless the backend says Google sign-in is not configured (503). HEAD with manual redirects:
  // when configured, the answer is a redirect to Google that the browser does not follow.
  googleAvailable: async (): Promise<boolean> => {
    try {
      const res = await fetch(GOOGLE_SIGN_IN_URL, { method: 'HEAD', redirect: 'manual', headers: CLIENT_HEADERS });
      return res.status !== 503;
    } catch {
      return false;
    }
  },
  // Content endpoints take the interface language; the backend falls back to English.
  // JSON only on the frontend (ADR 0012); the backend Protobuf variant is not requested.
  courses: (lang: Lang = 'en') => request<Course[]>(`/api/courses?${langQuery(lang)}`),
  // Without a course the backend returns all topics; with one, only that course's topics.
  topics: (lang: Lang = 'en', course?: string) =>
    request<Topic[]>(`/api/topics?${langQuery(lang)}${course ? `&course=${encodeURIComponent(course)}` : ''}`),
  questions: (slug: string, lang: Lang = 'en') =>
    request<Question[]>(`/api/topics/${encodeURIComponent(slug)}/questions?${langQuery(lang)}`),
  answer: (questionId: number, selectedIndex: number, lang: Lang = 'en') =>
    userRequest<AnswerResponse>(
      `/api/answers?${langQuery(lang)}`,
      { method: 'POST', body: JSON.stringify({ questionId, selectedIndex }) },
    ).then(toAnswerResult),
  // TRANSLATE, WORD_BANK and TRANSCRIBE answer: non-blank text, at most MAX_ANSWER_LENGTH characters (400 otherwise).
  answerText: (questionId: number, text: string, lang: Lang = 'en') =>
    userRequest<AnswerResponse>(
      `/api/answers?${langQuery(lang)}`,
      { method: 'POST', body: JSON.stringify({ questionId, text }) },
    ).then(toAnswerResult),
  // MATCH answer: one pair per left item, each right item used once (400 otherwise).
  answerPairs: (questionId: number, pairs: IndexPair[], lang: Lang = 'en') =>
    userRequest<AnswerResponse>(
      `/api/answers?${langQuery(lang)}`,
      { method: 'POST', body: JSON.stringify({ questionId, pairs }) },
    ).then(toAnswerResult),
  // Oldest mistake first, at most 20. Without a course, mistakes from all topics.
  mistakes: (lang: Lang = 'en', course?: string) =>
    userRequest<MistakeQuestion[]>(
      `/api/me/mistakes?${langQuery(lang)}${course ? `&course=${encodeURIComponent(course)}` : ''}`,
    ),
  stats: () => userRequest<Stats>('/api/me/stats'),
  progress: () => userRequest<TopicProgress[]>('/api/me/progress'),
  // Public. The course is required by the backend (400 without it); flashcards are in learning order.
  flashcards: (lang: Lang = 'en', course: string) =>
    request<Flashcard[]>(`/api/flashcards?${langQuery(lang)}&course=${encodeURIComponent(course)}`),
  // Theory reads are public (ADR 0013): no session, no language parameter.
  theoryCourses: () => request<TheoryCourse[]>('/api/theory/courses'),
  theoryChapters: (course: string) =>
    request<TheoryChapter[]>(`/api/theory/${encodeURIComponent(course)}/chapters`),
  theoryChapter: (course: string, chapter: string) =>
    request<TheoryChapterContent>(
      `/api/theory/${encodeURIComponent(course)}/chapters/${encodeURIComponent(chapter)}`,
    ),
  theoryGlossary: (course: string) => request<TheoryGlossary>(`/api/theory/${encodeURIComponent(course)}/glossary`),
};

// URL of a theory image. The block's src is relative to /api/theory/{course}/ (for example
// images/SQL/image.png); each path segment is encoded. Returns null for anything that is not a plain
// relative path, so the reader shows the alt text instead.
export function theoryImageUrl(course: string, src: string): string | null {
  if (src === '' || src.startsWith('/') || src.includes('\\')) return null;
  const segments = src.split('/');
  if (segments.some((segment) => segment === '' || segment === '..' || segment === '.')) return null;
  return `/api/theory/${encodeURIComponent(course)}/${segments.map(encodeURIComponent).join('/')}`;
}
