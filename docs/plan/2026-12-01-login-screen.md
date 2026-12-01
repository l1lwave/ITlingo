# Login screen from the approved design

## Goal

Replace the current login page with the approved mobile design in `design/login-screen.html`: dark
aurora background with stars, logo and name, and in the bottom third three buttons ("Продолжить с
Apple", "Продолжить с Google", "Продолжить с почтой"), legal links, and a "Последний вход" badge.
Email sign-in and registration must keep working against the existing API.

## Decisions

- **Apple and Google:** the backend has no OAuth. The buttons are shown as designed, but pressing them
  shows a toast "Вход через Apple/Google скоро будет доступен" and does not record a last-login method.
  Real OAuth is a separate future task (needs Apple and Google developer accounts).
- **One screen, no tabs:** the email panel signs in by default. A small text link under the submit
  button, "Нет аккаунта? Создать", switches the panel to registration (adds a name field; the button
  becomes "Создать аккаунт"); the link then reads "Уже есть аккаунт? Войти".
- **Validation** matches the backend: name 2–100 characters, valid email, password at least 6.
  API errors (`{"error": ...}`) are shown inline under the fields with `role="alert"`.
- **Last login method:** saved in `localStorage` key `itlingo.lastLoginMethod` (value `email` only for
  now) after a successful login or registration; the badge goes on the matching button.
- **No fake status bar:** the mock's iPhone status bar is not used in the app; the real one is the
  phone's. Use safe-area padding instead.
- **Full screen:** the login route renders without the app top bar and without the `main` padding.
  While the login screen is shown, `<meta name="theme-color">` is set to `#05070d` and restored after.
- **Font:** Inter, self-hosted (ADR 0002), on the login screen only.
- **Language:** login screen texts are Russian as in the approved design; the rest of the app is still
  English (open question for the user).
- **Isolation from global CSS:** `index.css` styles every `button` (green, full width, 3D shadow). All
  login styles live under `.login-screen` and must override those globals.

## Subtasks

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| T5 | junior-frontend | `frontend/src/components/login/AuroraBackground.tsx`, `frontend/src/components/login/LoginIcons.tsx`, `frontend/src/components/login/login.css` (all new) | — |
| T6 | senior-dev | `frontend/src/pages/LoginPage.tsx`, `frontend/src/App.tsx`, `frontend/src/components/login/*`, `frontend/package.json`, `frontend/package-lock.json` | T5 merged |

T6 goes to senior-dev: it rewrites the login and registration flow, changes routing, and adds a
dependency.

### T5 acceptance criteria

- `AuroraBackground`: the aurora blobs, curtains, stars canvas and fade from the mock as a React
  component. Stars use `useEffect` with full cleanup (cancel the animation frame, remove the resize
  listener); no animation under `prefers-reduced-motion`; animation paused while the tab is hidden.
- `LoginIcons`: `AppleIcon`, `GoogleIcon`, `MailIcon`, `ItlingoLogo` as SVG components with
  `aria-hidden`.
- `login.css`: every style from the mock that the screen needs (no status bar), prefixed under
  `.login-screen`, overriding the global `button` rules from `index.css`.
- Components are not used anywhere yet; `npm run lint` and `npm run build` pass.

### T6 acceptance criteria

- The decisions above, using the T5 components.
- Existing behaviour kept: successful login/registration calls `onLogin(session)` exactly as today;
  token handling in `api.ts` unchanged.
- Visual match with the mock at 390×844: logo and buttons in the bottom third, buttons 52 px high with
  14 px radius, email panel slides in without layout jump in sign-in mode.
- `npm run lint` and `npm run build` pass.

## Verification

- Reviewer REVIEW on both branches and FINAL_BUILD on `develop`.
- Tech lead checks in the browser at 390×844: sign-in with an existing account, registration with a new
  test account, an error for a wrong password, the Apple/Google toast, the badge after reload, and that
  the topics page still looks right after login.
