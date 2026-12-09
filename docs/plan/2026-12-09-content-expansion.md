# Content expansion: English (main focus), programming books, Java interview

Decisions: this plan. Owner: techlead. Status: in progress.

## Scope

The user asked for many questions across all topics, ordered from basic to hard, with most of the effort on
English. Sources: the five books listed by the user, and Java interview articles.

- English: about 60 % of the new questions.
- Programming (Python, JavaScript, Java, clean code): about 25 %.
- Java interview questions: about 15 %, grouped into their own topic and ordered from basic to hard.

## Source rules (binding for every agent)

- We cannot read the books' full texts here. Topics are taken from the books' tables of contents as known
  to the team, and the user may send exact chapters later.
- Never copy text, examples, code or exercises from a book. Write original questions on the same topic.
- Java interview topics come from general knowledge and the researcher's summary of public interview articles.
  No copied lists.
- Every question has an original explanation in English and Russian.

## Structure (new files, one per topic, so branches do not conflict)

Each area is one Java class in `backend/src/main/java/com/itlingo/content/`, exposing
`static final List<StarterContent.StarterTopic> TOPICS`. `StarterContent.TOPICS` concatenates them.
The first branch (P0, senior-dev) creates the empty classes and the registration, so the next branches only
edit their own file.

| Area class | Course | Topics (basic → hard) |
|------------|--------|-----------------------|
| `ContentEnglish` | `english-it` | E-basics (be, articles, plurals); E-tenses (present/past/future); E-modals (can, must, should, might); E-conditionals; E-work-talk (standups, PR reviews); E-interview (describing experience, STAR answers); E-listening-hard (long passages, business vocabulary) |
| `ContentPython` | `python` | Python basics; Python data structures; Python functions and files; Automation with Python |
| `ContentJavaScript` | `javascript` | JS basics; JS functions and scope; JS objects, arrays and async |
| `ContentJavaBooks` | `java` (clean code topic may use `SHARED`) | Java OOP basics; Java collections; Java concurrency basics; clean code (names, functions, comments) |
| `ContentJavaInterview` | `java` | Java interview: core basics → OOP and equality → collections and generics → concurrency → JVM and memory → Spring basics |

Topic slugs are lowercase and hyphenated. Every topic gets 10–20 questions. Mix the types where it fits:
CHOICE, TRANSLATE, WORD_BANK, TRANSCRIBE, MATCH, LISTEN (ADR 0007, ADR 0008). Do not add new types.

## Order of work (waves)

- **P0 (senior-dev):** create the five empty area classes and the registration in `StarterContent`. Build,
  tests, SMOKE OK. Merge first.
- **Wave 1 (parallel, after P0):** `ContentEnglish` first three topics (E-basics, E-tenses, E-modals) and
  `ContentPython` four topics. Each in its own branch, each owned by a junior-backend.
- **Wave 2:** remaining English topics; JavaScript; Java books; Java interview (after the researcher summary).
- **Review:** reviewer on each branch, including a content check of wording, answers and grading (accepted
  answers for TRANSLATE and WORD_BANK must match the text). Tech lead checks a few questions in the browser
  in RU and EN.

## Quality checks for every content branch

- `mvn -B clean verify` passes; `scripts/smoke-backend.sh` prints SMOKE OK.
- Seeder line shows the number of new topics and questions.
- No question with two correct options; no answer that the grader would reject for a typo-free reply.
- Wording reviewed by the reviewer; a sample of English answers checked by the tech lead.

## Not in this plan

- Picture questions and audio pairs (ADR 0008 round 2).
- Changing existing seeded text (never rewritten).
- Questions drawn from real interviews (a later round, as the user asked).
