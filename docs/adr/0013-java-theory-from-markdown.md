# 0013. Java theory: markdown chapters served by the backend

Status: accepted (2026-12-20)

## Context

The team wants a fourth bottom-menu tab "Theory" (book icon). It opens a course picker (only Java for now), then
the chapters of the course, then a reader. The reader shows the English text of the Java interview material from
`JAVADEVELOP/java-interview-en` (24 markdown files, about 105k words, 247 code blocks, 6 tables, 12 images).
Every word outside code examples is clickable and shows its Russian translation, the same way as the quiz texts.
Web and iOS must show the same content.

## Decision

1. The source markdown files and images are copied into the backend classpath under
   `backend/src/main/resources/theory/java/`. The backend parses them at startup into a block model; web and iOS
   render the blocks. Neither client parses markdown.
2. A new module `com.itlingo.theory` with `TheoryService` (public API) and `TheoryController`. It depends on nothing
   else in the project.
3. Translations live in `theory/java/glossary.json` (lowercase English word to Russian). The web and iOS clients
   load it once per course, the same way the quiz glossary is loaded.
4. The endpoints are public GET (like topics and flashcards). Images must be public too, because `<img>` on the
   web and `AsyncImage` on iOS cannot send the JWT. The matcher is added to `SecurityConfig`, which is a senior-dev
   file.
5. No database table: theory is read-only content loaded at startup.

## Consequences

- The backend fails to start if a chapter file is missing or the glossary is invalid (the startup check and
  `scripts/smoke-backend.sh` catch it).
- The translations of about 2,800 words are a data file. A backend test checks that every word token of every chapter
  has a translation, so a missing word fails the build.
- The content is in English, as the task requires. The UI texts around it (titles, buttons) use the normal i18n.
- Inline code (`like this`) and code blocks are not clickable. The task says "every word except code examples".
- Updating the material means replacing the files in `theory/java/` and regenerating the glossary.
