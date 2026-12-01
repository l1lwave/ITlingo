# Mobile-first design

## Goal

Most users will use ITlingo on a phone. Make every screen comfortable at 360–430 px width: no
horizontal scrolling, large touch targets, a quiz screen with a progress bar and a bottom action bar
that respects the iPhone safe area. Desktop (≥ 640 px) must still look good. Behaviour, API calls and
auth logic do not change.

## Design decisions

- Mobile-first CSS: base styles target phones; `@media (min-width: 640px)` adds the wider layout.
- Content column max-width 560 px, centred.
- Colour tokens as CSS variables in `:root`:
  `--green #16a34a`, `--green-dark #15803d`, `--green-bg #dcfce7`, `--blue #2563eb`,
  `--red #dc2626`, `--red-dark #b91c1c`, `--red-bg #fee2e2`, `--text #1f2937`, `--muted #6b7280`,
  `--border #e5e7eb`, `--bg #f5f7fb`, `--surface #ffffff`, `--radius 16px`.
- Touch targets at least 48 px high; option buttons at least 56 px.
- Primary buttons are full width with a "pressed" 3D look: `box-shadow: 0 4px 0 var(--green-dark)`,
  and on `:active` they move down 2 px with a smaller shadow.
- Inputs use `font-size: 16px` so iOS Safari does not zoom in.
- Safe areas: `viewport-fit=cover` plus `env(safe-area-inset-*)` padding on the top bar and the
  bottom action bar.
- Hover effects only inside `@media (hover: hover)`; animations disabled under
  `@media (prefers-reduced-motion: reduce)`.
- Visible keyboard focus: `:focus-visible { outline: 3px solid var(--blue); outline-offset: 2px; }`.
- Original look; no Duolingo assets, mascot or name.

## Subtasks

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| T1 | junior-frontend | `frontend/index.html`, `frontend/src/index.css`, `frontend/src/App.tsx`, `frontend/src/pages/TopicsPage.tsx`, `frontend/src/pages/LoginPage.tsx` | — |
| T2 | junior-frontend | `frontend/src/pages/QuizPage.tsx`, `frontend/src/index.css` | T1 merged (same CSS file) |

### T1 — base mobile layout, top bar, login, topics

Acceptance criteria:
- `index.html`: title `ITlingo`; viewport `width=device-width, initial-scale=1, viewport-fit=cover`;
  `theme-color` `#16a34a`; `apple-mobile-web-app-title` `ITlingo`.
- Global CSS: `box-sizing: border-box` everywhere, colour variables, `-webkit-text-size-adjust: 100%`,
  `min-height: 100dvh`, `-webkit-tap-highlight-color: transparent` on buttons and links.
- Top bar sticky at the top, 56 px plus safe-area top padding; brand left, user name and a compact
  "Log out" ghost button right (min 44 px touch target, long names truncated with an ellipsis).
- `main`: padding 16 px, bottom padding includes the safe-area inset, max-width 560 px centred.
- Login: card full width on phones; inputs full width, 48 px high, 16 px font; email field has
  `type="email"`, `inputMode="email"`, `autoComplete="email"`, `autoCapitalize="none"`; password has
  `autoComplete` `current-password` (login) or `new-password` (register); display name has
  `autoComplete="nickname"`. Submit logic unchanged.
- Topics page: stats shown as two chips in one row (`🔥 N` streak and `⭐ N XP`, each with an
  `aria-label`); topic cards in one column on phones, two columns from 640 px; each card is a full
  width tappable row with title, description and a `›` chevron on the right.
- `npm run lint` and `npm run build` pass.

### T2 — mobile quiz screen

Acceptance criteria:
- Header row: close link `✕` to `/` (`aria-label="Close lesson"`, 44 px touch target) and a
  `<progress>` bar styled via CSS (no inline styles) with `max = questions.length` and
  `value = index + (result ? 1 : 0)`.
- Prompt in large, readable text; options as full-width buttons at least 56 px high with
  `aria-pressed` reflecting selection; existing `selected` / `correct` / `wrong` states keep their colours.
- A fixed bottom action bar (full width, inner content max-width 560 px, bottom padding includes the
  safe-area inset):
  - before checking: the "Check answer" button, disabled until an option is selected;
  - after checking: green panel (`Correct!` and `+N XP` when gained) or red panel (`Not quite.`),
    the explanation, and a "Continue" button (red variant when wrong).
- The quiz content has enough bottom padding that the fixed bar never covers the last option.
- "Lesson complete" screen: centred card with a 🎉, the heading, and a full-width button-styled link
  back to topics.
- No change to API calls, state logic, or the order of questions.
- `npm run lint` and `npm run build` pass.

## Verification

- No frontend test runner exists, so no automated UI tests (recorded as open debt).
- Reviewer REVIEW on each branch, FINAL_BUILD on `develop`.
- Tech lead checks the result visually at 375×812 (phone) and at desktop width.

## Risks

- `100dvh` and `env()` are unsupported in very old browsers; they fall back to normal layout.
- Fixed bottom bar can cover content if the explanation is long: mitigated by generous bottom padding.
