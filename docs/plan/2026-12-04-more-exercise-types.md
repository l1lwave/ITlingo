# More exercise types for English

Decisions: ADR 0008. Status: proposed, waiting for the user's go-ahead.

## Round 1 (no images)

| Id | Owner | Scope | Depends on |
|----|-------|-------|------------|
| F1 | senior-dev | backend: `WORD_BANK`, `TRANSCRIBE`, `MATCH` types; fields; grading for tokens and pairs; views without answers; tests; SMOKE OK | — |
| F2 | junior-backend | content: fill-in-the-blank items (CHOICE with `___`) and what-you-hear items (LISTEN with similar-sounding options) for `english-it`, one new topic `sound-and-fill`; wording checked by reviewer | — (content only, CHOICE/LISTEN exist) |
| F3 | senior-dev | frontend: `WordBankExercise`, `TranscribeExercise`, `MatchExercise` components in `components/exercise/`; slow playback button; i18n `exercise.*` keys | F1 merged |
| F4 | junior-backend | content: word bank, transcription and match items for the same topic `sound-and-fill` (or a second topic) | F1 merged |

F2 can run right away; F3 and F4 wait for F1.

## Round 2 (after the user decides on images)

- Picture choice (`imageUrl`): the user provides images or the team draws SVG icons; then one backend
  field and one frontend view for CHOICE with an image.

## Verification

Reviewer on each branch (SMOKE OK for backend, VISUAL OK plus content check for content branches).
Tech lead checks each new type in the browser in RU and EN, including the word bank on a phone screen and
match pairs without overflow.
