# Move the app to the dark style with the Byte mascot

Source of truth for the look: `design/app-style.html` (approved). Decisions: ADR 0004.

## Subtasks

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| T12 | senior-dev | `frontend/src/index.css`, `frontend/index.html` (theme-color), `frontend/src/App.tsx`, `frontend/src/components/mascot/**` (new), `frontend/src/components/nav/**` (new), `frontend/src/pages/ProfilePage.tsx` (new), `frontend/src/i18n/**`, `frontend/src/api.ts` (only `progress` call + type) | — |
| T13 | junior-backend, then junior-tester | `backend/src/main/java/com/itlingo/progress/**` (new read endpoint), `backend/src/main/java/com/itlingo/content/ContentService.java` (one new read method), tests | — |
| T14 | junior-frontend | `frontend/src/pages/TopicsPage.tsx` (becomes the path), `frontend/src/pages/path.css` (new) | T12, T13 merged |
| T15 | junior-frontend | `frontend/src/pages/QuizPage.tsx`, `frontend/src/pages/quiz.css` (new), `frontend/src/components/lesson/**` (new: LessonComplete, StreakScreen) | T12 merged |

T12 and T13 run in parallel. T14 and T15 run in parallel: each page has its own CSS file and T12 adds
**all** i18n keys in advance, so neither junior edits the dictionaries (no merge conflicts).

## T12 — dark shell (senior-dev)

- `index.css`: dark tokens from the mock (`--bg #0e151b`, `--surface #17212a`, `--surface-2 #1f2b35`,
  `--line #2a3843`, `--text #f1f5f9`, `--muted #8796a4`, `--teal #14d3a0`/`--teal-dark #0a9c75`,
  `--blue #2fb3ff`/`--blue-dark #1680c2`, `--orange #ff9a1f`, `--gold #ffcb3d`, `--red #ff5a5f`/
  `--red-dark #c8343a`, `--red-bg #2a1c20`, `--green-bg` for the correct panel), Inter Variable for the
  app, the 3D button system (`.btn`, `.btn-teal`, `.btn-red`, `.btn-ghost`, uppercase labels), and a
  reduced-motion block that never breaks layout. Keep every class that the current pages use working
  until T14/T15 replace them. The login screen must look exactly as before.
- `<meta name="theme-color">` → `#0e151b` (the login page still sets its own while mounted).
- `components/mascot/Byte.tsx`: `<Byte mood size label? />`, SVG ported from the mock, ids unique per
  instance (no global `<defs>` clashes), `aria-hidden` without `label`, `role="img"` + `aria-label` with
  one; optional idle bounce animation (off under reduced motion).
- `components/nav/`: `TopStats` (streak 🔥 orange and XP ⚡ gold with SVG icons, translated aria labels)
  and `BottomNav` (Path, Profile; active state as in the mock; ≥ 44 px targets; safe-area bottom
  padding). The signed-in layout: `TopStats` on top, page content, `BottomNav` fixed at the bottom
  (except on the quiz route, which is full screen).
- `pages/ProfilePage.tsx` at `/profile`: Byte (wave), name, email, streak and XP, `LanguageSwitch`,
  log out (same logout logic as today, moved from the old top bar). Remove the old white top bar.
- `api.ts`: add `progress(token)` → `GET /api/me/progress` with type `TopicProgress { slug; total; correct }`.
- i18n: add every key below to `en.ts` and `ru.ts`, plus a plural helper (Russian one/few/many,
  English one/other) so `t` can render "1 день / 2 дня / 5 дней".
- Stats shared state: the layout loads `/api/me/stats` once and exposes a `refreshStats()` so pages can
  update the header after answers.

### Texts (key → RU / EN)

| Key | RU | EN |
|---|---|---|
| nav.label | Навигация | Navigation |
| nav.path | Путь | Path |
| nav.profile | Профиль | Profile |
| mascot.label | Байт, маскот ITlingo | Byte, the ITlingo mascot |
| path.kicker | Тема {n} · {correct} из {total} | Topic {n} · {correct} of {total} |
| path.start | Начать | Start |
| path.allDone | Все темы пройдены! | All topics done! |
| path.allDoneHint | Повторяйте темы, чтобы держать серию. | Review topics to keep your streak. |
| path.nodeDone | {title}: пройдена | {title}: done |
| path.nodeStarted | {title}: {correct} из {total} | {title}: {correct} of {total} |
| path.nodeNew | {title}: не начата | {title}: not started |
| profile.title | Профиль | Profile |
| profile.streak | Серия | Streak |
| profile.xp | Опыт | Experience |
| profile.language | Язык | Language |
| quiz.question | Вопрос | Question |
| quiz.combo | Правильно подряд: {n} | Correct in a row: {n} |
| quiz.correctAnswer | Правильный ответ: {answer} | Correct answer: {answer} |
| quiz.gotIt | Понятно | Got it |
| complete.title | Урок пройден! | Lesson complete! |
| complete.subtitle | Тема «{topic}» пройдена. | You finished “{topic}”. |
| complete.xp | Всего XP | Total XP |
| complete.accuracy | Точность | Accuracy |
| complete.time | Время | Time |
| complete.continue | Продолжить | Continue |
| streak.title | {n} день подряд! / {n} дня подряд! / {n} дней подряд! | {n} day streak! / {n} day streak! |
| streak.hint | Заходите завтра, чтобы не потерять серию. | Come back tomorrow to keep your streak. |
| streak.continue | Продолжить | Continue |

Existing `quiz.*`, `topics.*` and `app.logout` keys stay.

## T13 — topic progress endpoint (junior-backend, then junior-tester)

- `GET /api/me/progress` (authenticated, like `/api/me/stats`) → JSON array of
  `{ "slug": string, "total": number, "correct": number }` for **every** topic, in the same order as
  `GET /api/topics` (topics with no questions have total 0).
- `correct` = number of distinct questions of that topic the user has answered correctly at least once.
- Implementation: `ContentService.questionIdsByTopic()` → ordered `Map<String, List<Long>>` (read-only);
  `AttemptRepository` query for the distinct question ids the user answered correctly;
  `ProgressService.topicProgress(userId)` builds the list; endpoint in `ProgressController`.
  XP/streak code untouched.
- `mvn -B clean verify` and `scripts/smoke-backend.sh` must pass. Then junior-tester: service test
  (no attempts, partial, full, topic without questions) and `@WebMvcTest` (200 shape, rejected without
  a token).

## T14 — path home (junior-frontend)

Rebuild `TopicsPage` as the path from the mock (screen 1) inside the T12 layout: current-topic banner
(teal, `path.kicker` + title; `path.allDone` when everything is done), zigzag nodes (done = teal with
check, started = teal with progress ring + `path.start` bubble on the current one, new = dark grey with
code icon), Byte (wave) beside the current node, tap a node → `/topics/{slug}`. Topics in the chosen
language, progress from `api.progress`; reload topics when the language changes. Styles in `path.css`
only. Works at 360–430 px.

## T15 — quiz, lesson complete, streak (junior-frontend)

Restyle `QuizPage` as in mock screen 2 (full screen, no bottom nav): close ✕, gradient progress bar,
combo counter (correct in a row in this lesson, shown from 2), `quiz.question` label, Byte next to the
prompt (`happy` before answering, `joy` when correct, `oops` when wrong), dark 3D options, bottom panel
green (correct, `quiz.correct` + `+N XP`) or red (`quiz.wrong` + `quiz.correctAnswer` with the option
text + explanation) with `quiz.continue`/`quiz.gotIt`. Keep all current logic (language switch
mid-lesson, stale-response guard, lang on API calls). Call `refreshStats()` after each answer.
After the last question show `LessonComplete` (Byte joy, confetti, three stat cards per ADR 0004), then,
if the streak grew during this lesson, `StreakScreen` (Byte cool on the flame, plural title, week row
derived from the streak with localized weekday names via `Intl.DateTimeFormat`), then back to `/`.
Styles in `quiz.css` and the lesson components only.

## Verification

Reviewer on every branch (backend branch with SMOKE OK), FINAL_BUILD on `develop`, then the tech lead
checks in the browser at 360×780 and 390×844 in both languages: path states, a full lesson with a wrong
and a right answer, lesson complete, streak screen, profile, logout, login screen unchanged.
