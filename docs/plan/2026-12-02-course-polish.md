# Course polish: learning order of topics, option font in English for IT

Findings from the tech lead's browser check after the courses rollout (ADR 0005).

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| O1 | senior-dev | `backend/src/main/java/com/itlingo/content/**`, tests | — |
| O2 | junior-frontend | `frontend/src/App.tsx` (provider placement only), `frontend/src/components/nav/AppLayout.tsx`, `frontend/src/pages/QuizPage.tsx`, `frontend/src/components/lesson/QuizOptions.tsx`, `frontend/src/pages/quiz.css` | — |

## O1 — topics in learning order
Problem: topics are sorted by English title, so "Async JavaScript" comes before "JavaScript Basics" and
"Interview Phrases" before "Teamwork and Git".
- Add a nullable `position` (int) to `Topic`. The seeder sets it from the order of `StarterContent.TOPICS`
  (the index in that list) — on insert, and for existing starter topics when `position` is null or
  differs from the starter order (position is ordering metadata, not learner-facing text, so updating it
  is allowed; English/Russian texts are still never overwritten).
- Ordering everywhere topics are listed (`listTopics` with and without a course, `questionIdsByTopic`):
  by `position` (nulls last), then English title. For PROGRAMMING courses: own topics, then shared
  topics, each in that order.
- Keep the shared topics in the current StarterContent order unless there is a clear learning reason.
- Tests; `mvn -B clean verify`; SMOKE OK.

## O2 — readable options in English for IT
Problem: quiz options use a monospace font, which suits code but makes English definitions and
interview phrases look like code.
- Move `CourseProvider` so it wraps every signed-in route, including the full-screen quiz route (today it
  wraps only `AppLayout`). Keep TopStats/BottomNav out of the quiz.
- In the quiz, when the current course's `kind` is `LANGUAGE`, options use the regular UI font (Inter)
  with normal letter-spacing; PROGRAMMING courses keep the monospace font. Use a modifier class.
- Known limitation (accepted): opening an English-for-IT topic by direct link while another course is
  selected shows the monospace font.
- `npm run lint`, `npm run build`, VISUAL OK with screenshots inspected (the script's quiz screens are
  programming topics and must look unchanged).

## Verification
Reviewer per branch (SMOKE OK for O1, VISUAL OK for O2). After merge the tech lead restarts the backend
(the seeder fills `position` in the developer's database), runs FINAL_BUILD, and checks in the browser:
JavaScript and English for IT paths in the new order, and an English-for-IT question with the regular
font.
