# ADR 0006: Practice — review of mistakes and IT English flashcards

Date: 2026-12-02. Status: accepted.

## Context

The user wants a separate Practice area: repeat the questions they got wrong, and play word cards with
professional IT English.

## Decision

1. **Navigation.** A third bottom-nav tab, Practice (`/practice`), between Path and Profile. The
   Practice page offers two activities: "Review mistakes" (with a count) and "IT English cards".
2. **Mistakes = questions whose latest attempt by the user is wrong.** Answering such a question
   correctly (anywhere) removes it from the list. Scope: the current course's topics (own + shared for
   programming courses), the same set as the path. API: `GET /api/me/mistakes?lang=&course=` →
   `[{ id, prompt, options, topicSlug }]` (never the correct answer), oldest mistake first, at most 20.
   Without `course`, all topics.
3. **Mistakes session reuses the quiz** (`/practice/mistakes`): same screen, answer flow, XP rules
   (`POST /api/answers` unchanged — XP only for the first correct answer of a question ever), lesson
   complete and streak screens. The lesson engine (`useLessonSession`) gets a question *source*:
   a topic slug or the mistakes list. The mistakes list is fetched once when the session starts; it is
   not re-filtered while the user is answering.
4. **Flashcards are separate content**: `Flashcard { slug, course (english-it), term, meaning,
   meaningRu, example, position }`, seeded idempotently like questions (by slug; texts never
   overwritten). API: `GET /api/flashcards?lang=&course=english-it` (public) →
   `[{ slug, term, meaning, example }]` in position order; `meaning` follows the interface language,
   `term` and `example` stay in English.
5. **Flashcard progress is on the device** (`localStorage['itlingo.cards.known']`, a list of slugs).
   Session: unknown cards first; "Know it" marks a card known; "Again" puts it at the end; when every
   card of the session is known, a result screen offers to practise all cards again (clears the known
   list). Flashcards give no XP and do not affect the streak.

## Consequences

- One new table (`flashcards`) and two read endpoints; no change to existing tables.
- The lesson hook becomes source-agnostic; regressions there are high-risk, so a senior owns it and the
  reviewer compares behaviour with the previous version.
- Card progress does not sync across devices; spaced repetition can come later with its own ADR.
