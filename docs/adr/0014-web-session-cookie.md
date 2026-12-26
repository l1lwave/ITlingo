# ADR 0014: web session in an HttpOnly cookie

Status: accepted (2026-12-26)

## Context

The web app keeps its JWT in `localStorage`, where any script on the page can read it. The iOS app keeps
the same JWT in the Keychain and sends it in the `Authorization` header; that is fine and must keep working.

## Decision

1. The web app sends the header `X-ITlingo-Client: web` on every API request. When login, register or
   `/api/auth/google/exchange` carries it, the backend sets the JWT in a cookie and leaves `token` out of the
   body. Without the header the response is unchanged (iOS, older clients).
2. Cookie: `itlingo_session`, `HttpOnly`, `Secure`, `SameSite=Strict`, `Path=/api`, `Max-Age` = JWT lifetime.
   `Secure` is on by default; only `SESSION_COOKIE_SECURE=false` (local http development) turns it off.
3. `JwtAuthFilter` uses the `Authorization` header first. Only when there is none does it read the cookie.
4. CSRF: a request authenticated by the cookie that is not GET, HEAD or OPTIONS needs the
   `X-ITlingo-Client: web` header, otherwise 403. A cross-origin page cannot send this header without a CORS
   preflight, and CORS allows only the configured origin. `SameSite=Strict` is the second layer. Header
   (Bearer) requests need nothing extra.
5. `POST /api/auth/logout` clears the cookie; it is public and idempotent, and needs the client header.
6. The web app stores only the profile (id, name, email) in `localStorage`, never a token. An old stored
   session with a token is deleted at start; the user signs in again once.

## Consequences

- Web and API must be served from one site (the Vite proxy or a reverse proxy), as today.
- The JWT itself stays stateless: logging out removes the cookie but does not revoke a copied token before
  it expires (24 h). Revocation is out of scope.
