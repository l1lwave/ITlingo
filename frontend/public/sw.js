// ITlingo service worker (see docs/adr/0001-pwa-without-asset-caching.md).
// Caches only the offline page and its own script and stylesheet; the app's JS, CSS, assets and /api/*
// always go to the network.

// Change this name whenever offline.html, offline.js or offline.css changes: a new name makes browsers fetch the
// files again and delete the old copies.
const CACHE = 'itlingo-offline-v2';
const OFFLINE_URL = '/offline.html';
const OFFLINE_ASSETS = ['/offline.js', '/offline.css'];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches
      .open(CACHE)
      // Bypass the HTTP cache so the stored offline page is always fresh.
      .then((cache) =>
        cache.addAll([OFFLINE_URL, ...OFFLINE_ASSETS].map((url) => new Request(url, { cache: 'reload' }))),
      )
      .then(() => self.skipWaiting()),
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches
      .keys()
      .then((names) =>
        Promise.all(
          names
            // Delete only our own outdated caches.
            .filter((name) => name.startsWith('itlingo-') && name !== CACHE)
            .map((name) => caches.delete(name)),
        ),
      )
      .then(() => self.clients.claim()),
  );
});

self.addEventListener('fetch', (event) => {
  const request = event.request;
  if (request.method !== 'GET') {
    return;
  }

  const url = new URL(request.url);
  if (url.origin !== self.location.origin || url.pathname.startsWith('/api/')) {
    return; // Cross-origin or API: never intercept.
  }

  // Cache first, so the cached offline page always gets the files stored together with it.
  if (OFFLINE_ASSETS.includes(url.pathname)) {
    event.respondWith(caches.match(url.pathname).then((cached) => cached || fetch(request)));
    return;
  }

  if (request.mode !== 'navigate') {
    return; // Not a page navigation: let the browser handle it.
  }

  // Network-first; show the offline page only when the network fails.
  event.respondWith(
    fetch(request).catch(() =>
      caches.match(OFFLINE_URL).then(
        (cached) =>
          cached ||
          new Response('You are offline.', {
            status: 503,
            headers: { 'Content-Type': 'text/plain; charset=utf-8' },
          }),
      ),
    ),
  );
});
