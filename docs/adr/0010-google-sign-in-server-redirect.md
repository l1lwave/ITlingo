# ADR 0010: Google sign-in through a server-side OAuth2 redirect

Date: 2026-12-10. Status: accepted. Supersedes decisions 1 and 4 of [ADR 0009](0009-google-sign-in.md)
(browser-side Google Identity Services and the ID-token endpoint). Decisions 3 and 5 of ADR 0009 stay.

## Context

ADR 0009 used Google Identity Services (GIS) in the browser. In development the owner's browser reports
`The given origin is not allowed for the given client ID` and Google's `gsi/status` answers 403, even with
`http://localhost:5173` in the authorised JavaScript origins of the client `Web client 2`. The GIS button runs
several Google checks in the page (origin, FedCM, third-party cookies, account list), and any of them can
refuse the sign-in before our code runs. Debugging them one by one costs time and depends on the browser.

A server-side redirect flow (Spring Security `oauth2Login`) has fewer moving parts: the browser only follows
links, and Google never runs a script on our page. The owner has to create a client secret for it.

## Decision

1. **Server-side authorisation code flow.** The login screen's "Continue with Google" is a plain link to
   `/api/auth/oauth2/google`. Spring Security sends the browser to Google; Google returns to the backend
   with a code; the backend exchanges it for tokens and reads the verified identity. The frontend never
   handles Google tokens.
2. **Dependency.** Add `org.springframework.boot:spring-boot-starter-oauth2-client` (version managed by the
   Spring Boot BOM, no version in `pom.xml`). This is the only new dependency. The senior-dev proves the
   build and the start (`scripts/smoke-backend.sh`) with it.
3. **Redirect URI.** The redirect URI is set explicitly, not derived from the request host, because the
   browser reaches the backend through the Vite proxy on `http://localhost:5173`:
   `http://localhost:5173/api/auth/oauth2/callback/google` in development. The owner adds exactly this URI to
   the authorised redirect URIs of the OAuth client. Production URI: decided later, same pattern.
4. **Configuration.** Backend environment variables, never in files that git tracks:
   - `GOOGLE_CLIENT_ID` (already used; public value),
   - `GOOGLE_CLIENT_SECRET` (new; secret, supplied by the owner in their shell or local environment).
   If either is empty, the Google link answers 503 and the frontend hides the button (same as now).
   `application.yml` holds only `${GOOGLE_CLIENT_ID:}` and `${GOOGLE_CLIENT_SECRET:}`, no defaults.
   The secret is never printed, logged or put in a test fixture; tests mock the provider.
5. **Account rules.** Unchanged from ADR 0009 decision 3: the user is found by the verified email
   (`email_verified` must be true) or created with an unknown password hash. The success handler issues the
   same JWT as password login and returns the user to the app through a short-lived one-time code: the JWT
   is stored on the server for at most 60 seconds, the browser is redirected to `/login?code=<random>`, and
   the frontend trades the code once for the usual auth response with `POST /api/auth/google/exchange`
   (public). The JWT never appears in a URL (neither query nor fragment).
6. **Security.** `state` and PKCE are used by Spring Security by default; keep them on. Failed or cancelled
   sign-ins redirect to `/login?error=google` with no details. Login rate limiting from S1 applies to
   `/api/auth/oauth2/**` as well.

## Rules that stay

- Password login, the email form and the JWT in localStorage (known debt) are unchanged.
- The email verification rule and the `{google}` marker from S1 (if S1 is merged) decide which accounts
  Google can sign in to. The two branches must be reconciled by the senior-dev, not by the frontend.
- Privacy and terms text must mention Google sign-in before the button is live for everyone (unchanged).

## Consequences

- Backend: one dependency, one configuration block, a success handler and a failure handler inside
  `com.itlingo.auth`, tests with a mocked provider. Senior-dev work.
- Frontend: the Google button becomes a link (`/api/auth/oauth2/google`); `googleIdentity.ts` and the GIS
  script tag are removed; `VITE_GOOGLE_CLIENT_ID` is no longer used by the frontend.
- Ops, owner: in Google Cloud, `Web client 2` gets the redirect URI from decision 3 and a client secret is
  created and copied into the local environment as `GOOGLE_CLIENT_SECRET`. The secret is not sent in chat.
- Until the owner creates the secret, Google sign-in stays disabled (503), and password login works.
- Note (G1): the one-time code lives in memory of one backend instance (60 s, single use, at most 10 000
  pending). Several instances would need sticky sessions or a shared store. The OAuth2 authorization
  request (state, nonce, PKCE verifier) is kept in the HTTP session between the start and the callback;
  the session is invalidated right after the callback. Spring Security 6.2 adds PKCE only for public
  clients, so it is switched on explicitly for this confidential client.
