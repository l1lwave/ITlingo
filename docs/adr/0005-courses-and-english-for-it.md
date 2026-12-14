# ADR 0005: Courses — programming languages and English for IT

Date: 2026-12-02. Status: accepted.

## Context

The user asked for a switcher of programming languages in the top-left corner and for a new kind of
course: professional English with programming-only vocabulary, to prepare for interviews in English.
Until now all topics formed one flat list (Java Basics, SQL, Networking, Git).

## Decision

1. **Courses.** New entity `Course { slug, title, titleRu, kind: PROGRAMMING | LANGUAGE, position }`.
   Starter courses, in this order: `java` (Java), `python` (Python), `javascript` (JavaScript),
   `english-it` (English for IT / Английский для IT, kind LANGUAGE).
2. **Topics belong to a course** through a nullable `course_id`. A topic with no course is a **shared
   programming topic**: it is shown in every PROGRAMMING course after the course's own topics. LANGUAGE
   courses show only their own topics. Existing content: Java Basics → `java`; SQL, Networking, Git →
   shared.
3. **API.** `GET /api/courses?lang=` (public) → `[{ slug, title, kind }]` in `position` order.
   `GET /api/topics?lang=&course=` → the course's own topics (by title) followed by shared topics for
   PROGRAMMING courses; without `course` the endpoint keeps returning all topics (backward compatible);
   unknown course → 404. `GET /api/me/progress` is unchanged (all topics; the client filters).
4. **Seeding existing databases.** The seeder becomes an idempotent upsert of the starter content:
   missing courses, topics (by slug) and questions (by topic slug + English prompt) are inserted,
   course links of starter topics are set when null, missing Russian fields are filled. Nothing is ever
   deleted, and existing English text is never changed.
5. **English for IT content.** Terms and interview phrases stay in English in both interface languages
   (in quotes); the question and the answer options are in the interface language, e.g. RU «Что
   означает «to deploy»?» with Russian definitions, EN “What does ‘to deploy’ mean?” with English
   definitions. Option order is identical in both languages.
6. **Client.** The chosen course is stored on the device (`localStorage['itlingo.course']`, default the
   first course). Streak and XP stay global. Course badges are our own two-letter monograms — no
   official logos (they are trademarks).

## Consequences

- One schema change (new table, one nullable column) handled by `ddl-auto: update`; old rows stay valid.
- New courses start small (2–3 topics); more content is regular junior-backend work later.
- If per-course XP or syncing the chosen course across devices is wanted, it needs a new decision.
