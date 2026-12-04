# ADR 0008: More exercise types for English

Date: 2026-12-04. Status: proposed. Extends ADR 0007.

## Context

ADR 0007 added TRANSLATE and LISTEN. The user asked for more task types: word bank, fill in the blank,
transcription, what-you-hear, matching pairs, audio pairs, picture choice and typed translation. Some of
them need no new code: they are content in the existing CHOICE and LISTEN types.

## Decision

Types are grouped by what they need.

**Content only, no new code (CHOICE or LISTEN with existing fields):**
- Fill in the blank: a CHOICE question whose prompt contains `___`, for example "She ___ the bug yesterday."
  Options are the forms, one correct.
- What-you-hear, first version: a LISTEN question whose `audioText` is one word or short phrase and whose
  options are similar-sounding spellings (for example "ship / sheep", "deploy / employ").

**New types, backend and frontend:**
- `WORD_BANK`: the learner builds a sentence from shuffled word tiles. The bank holds the correct words and
  1–2 decoy words. The answer is the word sequence; the server grades the joined text with the existing
  grader (ADR 0007 point 2) and the article rule (E4). The bank is sent to the client without the order.
  Stored as accepted answers; the bank words are a new list field on the question.
- `TRANSCRIBE`: LISTEN audio plays (with a slow button at rate 0.6), the learner types what was heard. Graded
  like TRANSLATE, direction is always English. Answer field `text`.
- `MATCH`: pairs of left and right items, for example term and meaning, or word and its audio button (audio
  pairs are MATCH where the left item is played with speechSynthesis). The answer is the list of left-right
  index pairs; it is correct only if every pair is right. No timer in this version. Stored as a list of
  pairs per question.

**Needs assets, second round:**
- Picture choice (`imageUrl` on a CHOICE question). The app needs images. Options: the user provides them,
  or simple SVG icons are drawn. Decision on the source is needed before this round.

## Rules that stay

- Accepted answers, the correct index and the match pairs never leave the server except as the
  shuffled bank tiles the client needs.
- XP, streak and attempts work as before; every type records an attempt so mistakes include it.
- Existing rows keep their type. New columns are nullable. Seeded text is never rewritten, so wording is
  checked before merge.

## Consequences

- Backend: 3 new type values, bank and pair fields, grading for ordered tokens and pairs.
- Frontend: 3 new exercise components (word bank tiles, typed transcription, pair matching).
- Content: fill-in-blank and what-you-hear items can be added without code.
- Speech: the slow button and the audio pairs use the same browser `speechSynthesis` as ADR 0007.

## Accepted exposure

- TRANSCRIBE sends `audioText` to the browser, because speech is produced on the client. The typed text
  can therefore be read from the network response. LISTEN already has the same exposure. Accepted: the
  feature is for practice, not for graded exams, and server-side speech synthesis is future work.
- MATCH returns a percent score for each attempt, so pairs can be recovered with repeated submissions.
  Accepted: XP is awarded once per question, so the gain is small. Attempt limits are future work.
- The shuffle order is random per question (`questions.shuffle_seed`, set by the seeder on insert) and is
  never returned. It is not derivable from the question id or from the views.
