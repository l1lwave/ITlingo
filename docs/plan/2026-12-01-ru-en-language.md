# Russian / English language choice

## Goal

The user picks Russian or English; the whole app follows: login screen, top bar, topics, quiz,
messages, and the learning content (topic titles and descriptions, questions, options, explanations).
Decisions in ADR 0003.

## Subtasks

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| T8 | senior-dev | `backend/src/main/java/com/itlingo/content/**`, `backend/src/main/java/com/itlingo/progress/ProgressController.java`, `ProgressService.java` | — |
| T8-tests | junior-tester | `backend/src/test/**` (same branch as T8) | T8 committed |
| T9 | senior-dev | `frontend/src/i18n/**` (new), `frontend/src/main.tsx`, `frontend/src/api.ts`, `frontend/src/App.tsx` (only the provider and the login-route switch, no top bar text yet), `frontend/src/pages/LoginPage.tsx`, `frontend/src/components/login/**` | — |
| T10 | junior-frontend | `frontend/src/App.tsx` (top bar), `frontend/src/pages/TopicsPage.tsx`, `frontend/src/pages/QuizPage.tsx`, `frontend/src/i18n/en.ts`, `frontend/src/i18n/ru.ts`, `frontend/src/index.css` | T8 and T9 merged |

T8 and T9 touch different parts and run in parallel. T10 is a routine translation job for a junior once
the infrastructure (T9) and the API parameter (T8) exist.

### T8 acceptance criteria (backend)

- Russian fields stored next to English ones; options keep their order in both languages.
- `lang` query parameter on the three endpoints; `ru` returns Russian with per-field fallback to English;
  missing or unknown values return English; never return `correctIndex` in question lists.
- Seeder: new databases get both languages; existing databases get the Russian translations of the 7
  starter questions and 4 topics filled in idempotently on startup.
- `mvn -B clean verify` passes; then junior-tester adds tests (service fallback logic, controller `lang`
  handling for both public endpoints, answers endpoint returns the localized explanation).

### T9 acceptance criteria (frontend core)

- `src/i18n/`: `en.ts` (source dictionary, `as const`), `ru.ts` typed against it, `LanguageProvider`,
  `useI18n()` → `{ lang, setLang, t }`, `LanguageSwitch` (two-option RU/EN segmented control, ≥ 44 px
  touch target, `aria-pressed`, styled for both the dark login screen and the light top bar via a
  `variant` prop). Storage key `itlingo.lang`, browser-language default, `<html lang>` kept in sync.
- `api.ts`: `topics`, `questions`, `answer` take a `lang` argument and send `?lang=`; nothing else in
  `api.ts` changes (tokens, session, `ApiError`).
- Login screen fully translated (all texts, toasts, validation and error messages, legal line,
  "Последний вход" badge) with the switch placed at the top right of the login screen, inside the
  safe area, not overlapping the toast.
- Existing pages keep working; topics and quiz pages are not translated yet (T10).

### T10 acceptance criteria (frontend pages)

- Top bar: "Log out" translated, `LanguageSwitch` (light variant) between the user name and the
  button; fits at 360 px width (long names still truncate).
- Topics and quiz pages: every visible string through `t()`, including aria-labels and the progress
  label; pass `lang` to the API calls and reload topics/questions when the language changes.
- Changing language mid-quiz reloads the current topic's questions in the new language and keeps the
  position if the question list is the same length; otherwise restarts the lesson.

## Verification

- Reviewer REVIEW on each branch, FINAL_BUILD on `develop`.
- Tech lead checks in the browser at 390×844 in both languages: login screen, topics, a full quiz
  answer, switching mid-quiz, and that the choice survives a reload.
