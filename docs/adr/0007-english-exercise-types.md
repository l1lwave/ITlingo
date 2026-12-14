# ADR 0007: Exercise types for English — translate and listen

Date: 2026-12-03. Status: accepted. Research: researcher report of 2026-12-03 (caniuse, MDN, WebKit bug 225298,
Azure Pronunciation Assessment docs).

## Context

English-for-IT lessons need more than multiple choice: translating RU→EN and EN→RU, and short listening
passages followed by questions. A "repeat the phrase into the microphone" task was considered and
dropped by the user on 2026-12-03 (see "Rejected" below).

## Decision

1. **Question types:** `CHOICE` (today's behaviour, default), `TRANSLATE`, `LISTEN`.
   - `LISTEN` is a choice question with an English `audioText` passage the client reads aloud with the
     browser's `speechSynthesis` (play/replay buttons; the text itself is not shown before answering).
   - `TRANSLATE` has a direction (`RU_EN` or `EN_RU`); the prompt (localized instruction + the source
     sentence) is shown; accepted answers are stored server-side and never sent to the client.
2. **Grading is server-side** for text answers: normalise (lowercase, unify apostrophes/quotes, `ё`→`е`,
   strip punctuation, collapse spaces), word-level edit distance against every accepted answer,
   `score = 1 − distance / max(answerWords, 1)` clamped to 0..100 %. Pass ≥ 80 %. The result returns
   `score` and the closest accepted answer as `expected`. XP and streak rules do not change. Mistakes
   (ADR 0006) include these types automatically.
3. **No new services, accounts or dependencies.** `speechSynthesis` voices vary by device; acceptable.

## Rejected

- Speech recognition (repeat a phrase into the microphone). Free option: browser Web Speech API — not in
  Firefox, not in an installed iOS home-screen app, sends audio to the browser vendor, measures
  intelligibility rather than pronunciation. Paid option: Azure Pronunciation Assessment. Can be revisited
  in a separate ADR.

## Consequences

- Schema: new nullable columns on `questions` (type, direction, audio text) and a new table for accepted
  answers; existing rows default to CHOICE.
- The answers endpoint accepts either an option index or a text.
