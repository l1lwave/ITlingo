# English exercise types: speak, translate, listen

Decisions: ADR 0007.

| Id | Owner | Files | Depends on |
|----|-------|-------|------------|
| E1 | senior-dev | `backend/src/main/java/com/itlingo/content/**`, `progress/**`, tests | — |
| E2 | junior-backend | `StarterContent.java` (new topic with example exercises) | E1 merged |
| E3 | senior-dev | `frontend/src/hooks/**`, `components/lesson/**`, `components/exercise/**` (new), `pages/quiz.css`, `api.ts` (answer + question types), `i18n` (`exercise.*` keys) | E1 merged |

E2 and E3 run in parallel after E1.

## E1 — backend (senior-dev)
- `Question.type` (enum CHOICE/TRANSLATE/SPEAK/LISTEN, stored as string, null treated as CHOICE),
  `direction` (RU_EN/EN_RU, TRANSLATE only), `audioText` (TEXT, LISTEN only); accepted answers in a new
  table `question_answers(question_id, position, text)` (SPEAK: the target phrase; TRANSLATE: 1–5
  accepted translations). Existing rows stay valid.
- Question views (topic questions and mistakes) add `type`, `direction` (TRANSLATE), `audioText`
  (LISTEN), `phrase` (SPEAK target phrase — the user must see it). Never send accepted answers for
  TRANSLATE, never the correct index.
- `POST /api/answers`: body `{questionId, selectedIndex}` (CHOICE/LISTEN) or `{questionId, texts: [..]}`
  (TRANSLATE: one text; SPEAK: up to 5 recognition alternatives). Validate: the right shape for the
  question type, ≤ 5 texts, each ≤ 500 chars, else 400. Grading per ADR point 2 in one class with unit
  tests (normalisation, apostrophes, punctuation, word distance, threshold 80 %, best of alternatives).
  Response adds `score` (0–100, text types) and `expected` (best accepted answer; for SPEAK the phrase).
  For text types `correctIndex` is -1. XP/streak unchanged.
- StarterContent supports the new fields so adding an exercise is one entry; the seeder inserts them on
  insert (never rewrites existing questions). Tests; SMOKE OK.

## E2 — example exercises (junior-backend)
New `english-it` topic after the existing ones: `speak-and-listen` «Говорим и слушаем» / "Speak and
Listen", 7 items:
- 2 × SPEAK: short workday phrases (e.g. "I'll push the fix today.", "Could you review my pull
  request?"); prompt RU «Произнесите фразу:» / EN "Say the phrase:"; explanation = when you'd say it.
- 2 × TRANSLATE: RU_EN «Я исправил баг в форме входа.» (accept e.g. "I fixed a bug in the login form.",
  "I fixed the bug in the login form.", "I've fixed a bug in the login form.") and EN_RU "The release is
  planned for Friday." (accept natural Russian variants, e.g. «Релиз запланирован на пятницу.», «Релиз
  назначен на пятницу.», «Выпуск запланирован на пятницу.»).
- 1 LISTEN passage (a 3–4 sentence stand-up update, plain English, ~45 words) with 3 LISTEN questions
  (each carries the same `audioText`): what was done yesterday, what is planned today, what is blocking.
- Original wording, explanations in both languages. SMOKE OK; seeder line shows 1 topic and 7 questions.

## E3 — frontend (senior-dev)
- Lesson engine renders by type; CHOICE unchanged. Components in `components/exercise/`:
  - `ListenExercise`: play/replay buttons (speechSynthesis, `en-US` voice if available, rate 0.9,
    started from a tap; cancel on unmount), then the options.
  - `TranslateExercise`: direction label, source sentence, a textarea (autocapitalize off, spellcheck
    off), submit with the existing check button.
  - `SpeakExercise`: the phrase, a big mic button (states idle / listening / recognised), consent dialog
    before the first use (`localStorage['itlingo.mic.consent']`), shows what was recognised; "type
    instead" link; automatic typed fallback when unsupported, declined, or iOS standalone. Sends up to 3
    alternatives.
  - Result panel shows `exercise.recognised` "Распознано верно на {score}%" / "Recognised {score}%
    correctly" for SPEAK, `exercise.yourAnswer` / `exercise.expected` for TRANSLATE.
- i18n `exercise.*` keys (both languages): sayPhrase, tapToSpeak, listening, recognised, typeInstead,
  micUnsupported, micConsentTitle, micConsentText, micConsentAccept, micConsentDecline, play, replay,
  translateToEnglish, translateToRussian, yourAnswerPlaceholder, yourAnswer, expected.
- lint, build, VISUAL OK (existing screens unchanged). New exercise screens are checked by the tech lead
  in the browser (typed paths), and by the user on a real phone for the microphone.

## Verification
Reviewer on each branch (SMOKE / VISUAL as applicable, content check for E2). Tech lead: browser check of
all four types with typed fallbacks; the user checks the microphone on their phone/computer.
