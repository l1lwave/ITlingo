# Polish after the dark style rollout

Findings from the tech lead's browser check on 2026-12-01 and the T15 review.

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| P1 | junior-frontend | `frontend/src/pages/TopicsPage.tsx`, `frontend/src/pages/path.css` | — |
| P2 | junior-frontend | `frontend/src/components/lesson/LessonComplete.tsx`, `frontend/src/components/lesson/lesson.css`, `frontend/src/i18n/en.ts`, `frontend/src/i18n/ru.ts` (only `complete.subtitle`) | — |
| P3 | senior-dev | `frontend/src/pages/QuizPage.tsx`, `frontend/src/hooks/useLessonSession.ts` (new) | — |

All three touch different files and run in parallel.

## P1 — current node is always teal
The current node (first topic that is not done) uses the teal "active" look even when its state is
`new` (0 correct), like the mock; the progress ring and the START bubble stay. Non-current `new` nodes
stay grey; `done` and `started` unchanged. The aria-label still reflects the real state.

## P2 — lesson complete screen
- Confetti must never overlap the title, subtitle or the stat cards at 360–430 px: keep the pieces in
  the area around Byte only.
- `complete.subtitle` becomes neutral, because finishing a lesson does not mean every answer was right:
  RU «Вы закончили урок «{topic}».», EN «You finished the “{topic}” lesson.».

## P3 — extract the lesson logic
Move all lesson state and logic from `QuizPage` into `useLessonSession(slug)` (questions loading with
the stale-response guard, mid-lesson language switch, submit guard, generation counter, lesson stats
refs, refreshStats handling, finish and streak decision). `QuizPage` keeps only rendering. Behaviour
must be identical; target `QuizPage` ≤ ~120 lines and the hook ≤ ~200 lines.

## Verification
Reviewer on each branch; FINAL_BUILD; tech lead replays a full lesson (wrong + right answer, language
switch mid-lesson, lesson complete, streak) at 390×844.
