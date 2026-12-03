# English exercise types: translate and listen

Decisions: ADR 0007. (The speaking task was removed by the user on 2026-12-03.)

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| E1 | senior-dev | `backend/src/main/java/com/itlingo/content/**`, `progress/**`, tests | — |
| E2 | junior-backend | `StarterContent.java` (new topic with example exercises) | E1 merged |
| E3 | senior-dev | `frontend/src/hooks/**`, `components/lesson/**`, `components/exercise/**` (new), `pages/quiz.css`, `api.ts` (answer + question types), `i18n` (`exercise.*` keys) | E1 merged |

E2 and E3 run in parallel after E1.

## E1 — backend (senior-dev)
- `Question.type` (enum CHOICE/TRANSLATE/LISTEN, stored as string, null treated as CHOICE),
  `direction` (RU_EN/EN_RU, TRANSLATE only), `audioText` (TEXT, LISTEN only); accepted answers in a new
  table `question_answers(question_id, position, text)` (TRANSLATE: 1–5 accepted translations).
  Existing rows stay valid.
- Question views (topic questions and mistakes) add `type`, `direction` (TRANSLATE), `audioText`
  (LISTEN). Never send accepted answers, never the correct index. TRANSLATE has no options (`[]`).
- `POST /api/answers`: body `{questionId, selectedIndex}` (CHOICE/LISTEN) or `{questionId, text}`
  (TRANSLATE). Validate: the right shape for the question type, text not blank and ≤ 500 chars, else
  400. Grading per ADR point 2 in one class with unit tests (normalisation, apostrophes, ё, punctuation,
  word distance, threshold 80 %, best of accepted answers). Response adds `score` (0–100, TRANSLATE) and
  `expected` (closest accepted answer). For TRANSLATE `correctIndex` is -1. XP/streak unchanged.
- StarterContent supports the new fields so adding an exercise is one entry; the seeder inserts them on
  insert (never rewrites existing questions). Tests; SMOKE OK.

## E2 — example exercises (junior-backend)
New `english-it` topic after the existing ones: `translate-and-listen` «Перевод и аудирование» /
"Translate and Listen", 7 items:
- 4 × TRANSLATE: 2 × RU_EN (e.g. «Я исправил баг в форме входа.» → "I fixed a bug in the login form.",
  "I fixed the bug in the login form.", "I've fixed a bug in the login form."; «Можешь посмотреть мой
  пул-реквест?» → "Can you review my pull request?", "Could you review my pull request?", "Can you look
  at my pull request?") and 2 × EN_RU (e.g. "The release is planned for Friday." → «Релиз запланирован на
  пятницу.», «Релиз назначен на пятницу.», «Выпуск запланирован на пятницу.»; one more of your own).
- 1 LISTEN passage (a 3–4 sentence stand-up update, plain English, ~45 words) with 3 LISTEN questions
  (each carries the same `audioText`): what was done yesterday, what is planned today, what is blocking.
- Original wording, explanations in both languages. SMOKE OK; seeder line shows 1 topic and 7 questions.

## E3 — frontend (senior-dev)
- Lesson engine renders by type; CHOICE unchanged. Components in `components/exercise/`:
  - `ListenExercise`: play/replay buttons (speechSynthesis, `en-US` voice if available, rate 0.9,
    started from a tap; cancel on unmount), then the options; if `speechSynthesis` is missing, show the
    passage text instead.
  - `TranslateExercise`: direction label, source sentence, a textarea (autocapitalize off, spellcheck
    off), submit with the existing check button.
  - Result panel for TRANSLATE shows `exercise.yourAnswer` / `exercise.expected` and the score.
- i18n `exercise.*` keys (both languages): play, replay, listenHint, translateToEnglish,
  translateToRussian, yourAnswerPlaceholder, yourAnswer, expected, score.
- lint, build, VISUAL OK (existing screens unchanged). New exercise screens are checked by the tech lead
  in the browser.

## Verification
Reviewer on each branch (SMOKE / VISUAL as applicable, content check for E2). Tech lead: browser check of
both new types in RU and EN.
