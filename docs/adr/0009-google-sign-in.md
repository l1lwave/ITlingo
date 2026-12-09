# ADR 0009: Google sign-in

Date: 2026-12-09. Status: accepted. Apple sign-in is dropped for now (branch J1, merged c030647): it needs a paid
Apple Developer account and HTTPS, so it is not planned.

## Context

The login screen shows "Continue with Google". It is not wired yet. The owner created a Google OAuth
client of type "Web application". Its Client ID is not a secret: it appears in the browser by design.
The Client secret is not needed for this flow and must not be stored in the repository or sent in chat.

## Decision

1. **ID-token flow, no server-side redirect.** The frontend loads Google Identity Services
   (`https://accounts.google.com/gsi/client`, script tag in `frontend/index.html`, no npm package). Google
   returns a signed ID token (JWT) to the page. The page sends it to the backend. No redirect URI and no
   client secret are needed.
2. **Backend endpoint** `POST /api/auth/google` with body `{ "idToken": "..." }`, public (added to
   `SecurityConfig` like `/api/auth/login`). The backend verifies the token with Google's public keys
   (`com.google.api-client:google-api-client`, `GoogleIdTokenVerifier`, pinned version in `pom.xml`).
   Checks: signature, `iss` is `accounts.google.com` or `https://accounts.google.com`, `aud` equals the
   configured Client ID, token not expired, `email_verified` is true. Anything else → 401 with a generic message.
3. **Account rules.** Find the user by the verified email. If none, create one: `name` from the token,
   `email`, and a random password hash that nobody knows (so password login cannot succeed for it).
   If a user with this email already exists, sign them in (the email was verified by Google).
   The response is the same `AuthResponse` as login, so the JWT and the rest of the app do not change.
   No schema change: the existing `users` columns are enough. Store nothing from the token except name and email.
4. **Configuration.** Backend: `GOOGLE_CLIENT_ID` environment variable, read in `application.yml` as
   `${GOOGLE_CLIENT_ID:}`. An empty value disables the endpoint (returns 503). Frontend: `VITE_GOOGLE_CLIENT_ID`
   in `frontend/.env.local` (ignored by git; check `.gitignore`), plus a placeholder `frontend/.env.example`.
   If the frontend variable is empty, the Google button is hidden, so the screen stays valid.
5. **Logging.** Never log or print the ID token, the JWT or the Client ID beyond the startup check.

## Rules that stay

- Password login, the email form and the JWT in localStorage (known debt) are unchanged.
- The email/password flow and the `/api/auth/*` routes keep their behaviour.
- Privacy and terms text must mention Google sign-in (data received: name and email) before the button is live
  for everyone. This is a content change, handled separately with the owner.

## Consequences

- Backend: one new dependency (pinned in `pom.xml`, reviewed by the reviewer), one controller method, one service
  method, configuration, tests with a mocked verifier. The auth module is senior-dev work.
- Frontend: Google button wired to GIS, the ID token sent to `api.ts`, the button hidden when no Client ID.
- Ops: the owner must add `http://localhost:5173` to the OAuth client's authorised JavaScript origins for
  development; production origin later. Until the app is published in Google Cloud, only test users can sign in.
