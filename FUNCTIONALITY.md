# ITlingo — Functional Reference

What the app does today, as implemented in the code: every screen, every API endpoint, and the business rules.
For setup and architecture, see [README.md](README.md).

---

## 1. What the app is

ITlingo helps people prepare for IT interviews in a Duolingo-style flow. A user registers, chooses a course
and a topic, answers exercises, earns XP for correct answers and keeps a daily streak. Mistakes can be reviewed
later, and flashcards help memorise terms. A separate Theory section has chapters to read. The app runs in the browser
and as a native iPhone app (section 7).

---

## 2. Courses and content

Courses are defined in `backend/src/main/java/com/itlingo/content/StarterContent.java`:

| Course | Kind | Content |
|---|---|---|
| Java | programming | the largest course: basics, OOP, collections, concurrency, JVM, exceptions, Spring, databases, and interview-preparation topics |
| English for IT | language | 100-lesson English course with a glossary and flashcards |
| Python | programming | starter topics |
| JavaScript | programming | starter topics |

Each topic has a title and description (EN and RU) and a list of questions. Every question has a prompt and an
explanation in both languages. On every start the backend adds missing starter content (questions are
matched by topic and English prompt); it never deletes or overwrites text. Restart the backend after content changes.

### 2.1 Question types

| Type | What the user does |
|---|---|
| Choice | picks one of several options |
| Listen | listens to a passage (browser speech synthesis) and answers it as a multiple-choice question |
| Translate | types a translation |
| Transcribe | types what was said |
| Word bank | assembles the answer by tapping word tiles in order |
| Match | pairs items on the left with items on the right |

After each answer the user sees whether it was correct and the explanation.

### 2.2 Theory

Java interview theory in English: 36 markdown chapters with images and a word glossary in
`backend/src/main/resources/theory/java/`. The backend reads them at startup and does not start if a file is missing or
invalid. Nothing is stored in the database.

---

## 3. Screens (frontend, `frontend/src/`)

### 3.1 Sign-in and registration — `LoginPage.tsx`
- Email and password sign-in. Registration creates the account and signs in immediately.
- **Google sign-in** (optional): the page starts a server-side OAuth flow. The backend returns a one-time code
  that the page exchanges for a session.
  If Google sign-in is not configured on the server, the start address answers `503`.
- The session token is kept in the `HttpOnly` cookie `itlingo_session`, which page scripts cannot read. `localStorage`
  holds only the profile (id, name, email) under `itlingo.session`.
- After too many attempts the page asks the user to wait. A sign-in without an answer stops after 15 seconds.
- If the server does not confirm a sign-out, the sign-in page says so and offers to finish it.

### 3.2 Learning path and topic picker — `TopicsPage.tsx`, `path.css`
- The main screen shows the topics of the selected course as a zigzag path, with a banner at the top.
- **Course switcher** (`CourseSwitcher`): choose the course; the path and mistakes follow the choice.
- **Topic picker**: the banner opens a list of all topics of the course; choosing one opens its topic screen.
- Each path node leads to the topic screen. The node shows the topic's progress.

### 3.3 Topic snake — `TopicSnakePage.tsx`
- Opened from a topic node. Lists every question of the topic as a numbered zigzag, with the number of questions
  in the header and a back link to the path.
- Tapping a question starts the lesson from that question and continues to the end of the topic.
- Loading, error, empty-topic and unknown-topic states are shown as text.

### 3.4 Lesson — `QuizPage.tsx`, `useLessonSession.ts`
- Runs one topic (or one practice session). The progress bar shows the position in the lesson.
- **Check** sends the answer to the backend, shows correctness and the explanation, then **Next** goes on.
- Answers are recorded per question; the first correct answer gives XP. The header shows a flame counter when
  the user answers two or more questions correctly in a row.
- At the end the **lesson summary** is shown. If the lesson raised the **daily streak**, the streak screen
  appears with the new streak and the week view. Otherwise the user returns to the path (or to Practice for a
  mistakes session).

### 3.5 Practice — `PracticePage.tsx`
- Entry point to mistake review (for the selected course) and to the flashcards.

### 3.6 Mistakes — `MistakesPage.tsx`
- Up to 20 questions whose **latest** answer was wrong, for the selected course. Opening one starts a mini lesson
  of these questions. A question leaves the list once it is answered correctly.

### 3.7 Flashcards — `FlashcardsPage.tsx`
- English IT terms with a meaning and an example, the same for every selected course. The known cards are remembered
  on the device.

### 3.8 Theory — `TheoryCoursesPage.tsx`, `TheoryChaptersPage.tsx`, `TheoryReaderPage.tsx`
- Course list (only Java for now), then the chapters of the course, then the reader.
- Any word outside the code can be tapped to see its Russian translation. For a word inside a link, the bubble also has
  a button that follows the link.

### 3.9 Profile — `ProfilePage.tsx`
- The user's name, current **streak** (days), total **XP**, the interface language switch and a logout button.

### 3.10 Shared chrome
- **Top bar**: course switcher on the left; streak (flame) and XP (bolt) on the right.
- **Bottom navigation**: Path, Practice, Theory and Profile (`components/nav/BottomNav.tsx`).
- **Language switch**: English and Russian, saved in `localStorage` (`itlingo.lang`).
- **Legal pages**: Privacy and Terms (`PrivacyPage.tsx`, `TermsPage.tsx`).
- **Glossary**: English words in the exercises can be tapped for a short Russian translation. The glossary data is loaded
  on demand from `frontend/public/glossary`.

### 3.11 Installable app — `manifest.webmanifest`, `sw.js`, `offline.html`
- The service worker is registered in production builds. It caches only the offline page: when the network is
  down, that page is shown. JavaScript, CSS and API responses always come from the network.

---

## 4. Business rules

### 4.1 XP
- **10 XP** for the first correct answer to each question (`XP_PER_CORRECT_ANSWER` in `ProgressService`).
- Answering a question again does not give XP again, and wrong answers give no XP.

### 4.2 Daily streak (огонёк)
- A streak day is a **calendar day** on which the user answered at least one question (on the server's date).
- Several answers on one day count once: the streak changes only on the first answer of a new day.
- If the previous active day was yesterday, the streak grows by 1; if not, it starts again from 1.
- The streak screen appears at the end of a lesson only when that lesson raised the streak.

### 4.3 Topic progress
- For each topic: the number of its questions the user has answered correctly at least once, out of the total.

### 4.4 Mistakes
- A question is a mistake while the **latest** answer to it is wrong. Answering it correctly removes it from the
  list. The list shows up to 20 questions.

### 4.5 Answer checking
- The server checks every answer and never sends the correct answer in the question list. The result includes the
  correct option (or the expected text) and the explanation after the check.

---

## 5. API endpoints

Base path `/api`. Public means no session is needed; "session" means the cookie or the token described in section 6.

### 5.1 Authentication (`auth` module)

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | public | create an account and return a session |
| POST | `/api/auth/login` | public | sign in with email and password |
| POST | `/api/auth/logout` | public | remove the web session cookie; needs the header `X-ITlingo-Client: web` |
| GET | `/api/auth/me` | session | current user |
| GET | `/api/auth/oauth2/google` | public | start Google sign-in (redirects to Google) |
| POST | `/api/auth/google/exchange` | public | trade the one-time code from Google for a session |

The start address answers `503` when Google sign-in is not configured. Over a request limit the answer is `429` with
`Retry-After`.

### 5.2 Content (`content` module)

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/api/courses?lang=` | public | list of courses |
| GET | `/api/topics?lang=&course=` | public | topics of a course (unknown course gives `404`) |
| GET | `/api/topics/{slug}/questions?lang=` | public | questions of a topic, without the correct answers |
| GET | `/api/flashcards?lang=&course=` | public | flashcards of a course (course is required) |

Responses are JSON. Protobuf is available on request; the current clients do not use it.

### 5.3 Theory (`theory` module)

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/api/theory/courses` | public | courses that have theory |
| GET | `/api/theory/{course}/chapters` | public | list of chapters |
| GET | `/api/theory/{course}/chapters/{chapter}` | public | one chapter as a list of blocks |
| GET | `/api/theory/{course}/glossary` | public | English words with Russian translations |
| GET | `/api/theory/{course}/images/**` | public | images of the chapters |

An unknown course, chapter or image gives `404`.

### 5.4 Progress (`progress` module)

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/answers` | session | submit an answer and get the result (XP, streak, correctness, explanation) |
| GET | `/api/me/stats` | session | XP and streak |
| GET | `/api/me/progress` | session | per-topic progress `{slug, total, correct}` |
| GET | `/api/me/mistakes?lang=&course=` | session | up to 20 mistakes for a course |

---

## 6. Accounts and security

- Passwords are stored hashed. A new password needs at least 8 characters and at most 72 bytes.
- **Web:** the page sends `X-ITlingo-Client: web`, and the backend puts the JWT into a cookie (`HttpOnly`,
  `SameSite=Strict`, https only by default) and leaves it out of the response body. A request that changes data with
  this cookie must also carry the header; this protects against cross-site requests.
- **iPhone app and other clients:** without that header the JWT comes in the response body and is sent as
  `Authorization: Bearer <token>`. The iPhone app keeps it in the Keychain.
- A session lasts one day by default.
- **Request limits** (defaults): 10 sign-ins per minute from one address, 20 attempts per account in 15 minutes,
  5 registrations per minute from one address, 120 answers per minute from one user.
- The sign-in answer does not reveal whether an email is registered; registration does.
- Known limitations are listed in the README.

---

## 7. iPhone app (`ios/`)

- The same four tabs as the web: Path, Practice, Theory and Profile, in English and Russian.
- All question types, mistake review, flashcards, tappable words and the theory reader.
- Email and password sign-in only. The server address can be changed on the sign-in screen.
