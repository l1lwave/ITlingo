# ADR 0004: Dark app style, the "Byte" mascot, and a learning path without locks

Date: 2026-12-01. Status: accepted.

## Context

The user approved the concept in `design/app-style.html`: a dark interface with chunky 3D buttons,
a learning path of round nodes, celebration screens, and an original mascot — Byte (Байт), a cartoon
computer. The style is inspired by popular language-learning apps; their name, mascot, icons and
fonts must not be copied.

## Decision

1. **Theme:** the signed-in app switches to the dark palette of the mock (tokens in `index.css`).
   The login screen keeps its approved aurora design.
2. **Mascot:** one React component `Byte` with moods `happy | wave | joy | cool | oops`, ported from the
   mock's SVG. Decorative uses are `aria-hidden`; meaningful uses get a translated label.
3. **Path:** each topic is one node, in the order of `GET /api/topics`. Node state comes from a new
   endpoint `GET /api/me/progress` → `[{ slug, total, correct }]` (questions answered correctly at least
   once): `done` when `correct == total > 0`, `started` when `0 < correct < total`, `new` otherwise.
   The first node that is not `done` is the current one. **No locks** — every topic stays available.
4. **Navigation:** a bottom bar with two tabs, Path (`/`) and Profile (`/profile`). The profile shows
   name, email, streak, XP, the language switch, and log out.
5. **Lesson statistics are computed on the client** for the finished lesson: XP gained (sum of
   `xpGained`), accuracy (questions answered correctly on the first try / total), time (from the first
   question shown to the last answer). The streak screen appears after a lesson when the streak from the
   answers is higher than the streak loaded before the lesson; the week row is derived from the streak
   length (the last N days up to today).
6. **Not built now:** daily goal, sharing, leaderboards, hearts. They would need product decisions.

## Consequences

- One small read-only backend endpoint; no schema change.
- All new texts go through the i18n module in both languages; Russian plurals are needed (день/дня/дней).
- If topic locking or daily goals are wanted later, they need a new ADR.
