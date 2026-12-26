# ADR 0001: PWA with a manifest and a minimal service worker, no asset or API caching

Date: 2026-12-01. Status: accepted.

## Context

Most ITlingo users are on phones and should be able to install the app to the home screen and open
it in standalone mode. Research (Chrome install criteria on web.dev and developer.chrome.com, MDN,
WebKit blog) found:

- Chrome needs a web app manifest (name/short_name, 192 and 512 px icons, start_url, standalone
  display). The menu "Install app" works without a service worker; the automatic install prompt may
  still look for a service worker with a `fetch` handler.
- iOS Safari (16.4+) reads the manifest `display`, `name` and `id`; install is always manual via
  Share → Add to Home Screen; `apple-touch-icon` (180×180) still wins over manifest icons.
- All quiz data comes from a JWT-protected API, so offline quizzes are not possible without a much
  larger design. Caching the app shell risks users being stuck on an old version after a deploy.
- `vite-plugin-pwa` 2.0 supports Vite 8 but adds Workbox and a precache we do not need.

## Decision

1. Ship a web app manifest, original ITlingo icons (192, 512, a separate maskable 512 with the logo
   inside the central 80% safe zone, and a 180×180 apple-touch-icon), and the related meta tags.
2. Ship a small hand-written service worker (`public/sw.js`) that:
   - caches only `offline.html` and, since T48 (no inline code under the CSP), its `offline.js` and
     `offline.css` (versioned cache name, old caches deleted on activate);
   - handles only top-level navigation requests, network-first, falling back to `offline.html`, and
     those two files, cache-first;
   - never intercepts `/api/*` or any non-GET request and never caches the app's JS/CSS assets or API responses;
   - is registered only in production builds (`import.meta.env.PROD`), never in `npm run dev`.
3. Do not add `vite-plugin-pwa` or Workbox.

## Consequences

- Installable on Android (menu install, and the automatic prompt where Chrome shows it) and iOS
  (manual Add to Home Screen), opening standalone.
- No stale-version risk: JS, CSS and API data always come from the network.
- Without a connection the user sees a branded offline screen instead of the browser error page;
  quizzes still need the network.
- If offline quizzes are wanted later, revisit with a new ADR (asset precaching plus an update flow).
