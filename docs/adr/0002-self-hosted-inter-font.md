# ADR 0002: Self-host the Inter font with @fontsource-variable/inter

Date: 2026-12-01. Status: accepted.

## Context

The approved login screen design (`design/login-screen.html`) uses the Inter font. The mock loads it
from Google Fonts. In the app that would add a request to a third party on every first visit (privacy,
and it fails without a network), and the PWA has no asset caching (ADR 0001).

## Decision

Add `@fontsource-variable/inter` (5.3.0, licence OFL-1.1, last published July 2026) as a frontend
dependency and import it once in the login screen code. Use `font-family: 'Inter Variable', system-ui,
-apple-system, sans-serif` on the login screen only. Do not load Google Fonts.

## Consequences

- The font is bundled and served from our own origin; no third-party requests.
- The bundle grows by the Inter woff2 files (loaded only when the font is used).
- The rest of the app keeps the system font for now; switching the whole app to Inter is a later,
  separate decision.
