# ADR 0007: Exercise types for English — speak, translate, listen

Date: 2026-12-03. Status: accepted. Research: researcher report of 2026-12-03 (caniuse, MDN, WebKit bug 225298,
Azure Pronunciation Assessment docs).

## Context

English-for-IT lessons need more than multiple choice: repeating a phrase into the microphone with an
accuracy check, translating RU→EN and EN→RU, and short listening passages followed by questions. The
user asked what is needed to recognise speech.

Findings: the browser Web Speech API (`SpeechRecognition` / `webkitSpeechRecognition`) is free and works
in Chrome (Android, desktop) and Safari (iOS 14.5+, macOS), not in Firefox; audio is sent to the browser
vendor's speech service; it needs a secure context (HTTPS or localhost), a user gesture and microphone
permission; it is reported NOT to work in an installed iOS home-screen web app. It recognises words, so a
transcript comparison measures intelligibility, not sound-level pronunciation. Real pronunciation scores
need a paid service (e.g. Azure Pronunciation Assessment) with an account, a backend token endpoint and
explicit consent. `speechSynthesis` (TTS) is widely available but voices vary by device.

## Decision

1. **Question types:** `CHOICE` (today's behaviour, default), `TRANSLATE`, `SPEAK`, `LISTEN`.
   - `LISTEN` is a choice question with an English `audioText` passage the client reads aloud with
     `speechSynthesis` (play/replay buttons; the text itself is not shown before answering).
   - `TRANSLATE` has a direction (`RU_EN` or `EN_RU`); the prompt (localized instruction + the source
     sentence) is shown; accepted answers are stored server-side and never sent to the client.
   - `SPEAK` shows an English target phrase; the user says it; the client sends the recognised text.
2. **Grading is server-side** for text answers: normalise (lowercase, unify apostrophes/quotes, strip
   punctuation, collapse spaces), word-level edit distance against every accepted answer (and, for SPEAK,
   every recognition alternative the client sent), `score = 1 − distance / max(answerWords, 1)` clamped
   to 0..100 %. Pass ≥ 80 %. The result returns `score` and the best `expected` text. XP and streak rules
   do not change. Mistakes (ADR 0006) include these types automatically.
3. **Speech recognition MVP = browser Web Speech API**, `lang = 'en-US'`, `maxAlternatives = 3`, one
   phrase per tap, `continuous = false`. Before the first use, our own consent dialog explains that the
   browser may send the audio to its speech service, that ITlingo does not store audio, and that typing is
   always possible. If the API is missing, consent is declined, or the app runs as an iOS home-screen app,
   the SPEAK task offers a typed answer instead. Wording in the UI: "recognised", never "pronunciation
   score".
4. **No new services, accounts or dependencies.** Upgrade path (separate ADR when wanted): Azure
   Pronunciation Assessment behind a backend token endpoint for real pronunciation scores; server-side
   neural TTS for consistent voices.

## Consequences

- Schema: new nullable columns on `questions` (type, direction, audio text) and a new table for accepted
  answers; existing rows default to CHOICE.
- The answers endpoint accepts either an option index or text(s).
- SPEAK quality depends on the browser; iOS installed-PWA users type instead.
