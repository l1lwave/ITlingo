# ITlingo — Functional Reference

What the app does today, as implemented in the code: every screen, every API endpoint, and the business rules.
For setup and architecture, see [README.md](README.md).

---

## 1. What the app is

ITlingo helps people prepare for IT interviews in a Duolingo-style flow. A user registers, chooses a course
and a topic, answers exercises, earns XP for correct answers and keeps a daily streak. Mistakes can be reviewed
later, and flashcards help memorise terms.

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
explanation in both languages. Content is seeded at startup only when the database is empty; new questions are
added on each start (matched by topic and English prompt). Restart the backend after content changes.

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

---

## 3. Screens (frontend, `frontend/src/`)

### 3.1 Sign-in and registration — `LoginPage.tsx`
- Email and password sign-in. Registration creates the account and signs in immediately.
- **Google sign-in** (optional): the page starts a server-side OAuth flow. The backend returns a one-time code
  that the page exchanges for a session. The button is shown only when Google sign-in is configured on the server.
- The session (JWT and basic user data) is stored in `localStorage` under `itlingo.session` and attached to API
  calls as `Authorization: Bearer <token>`.

### 3.2 Learning path and topic picker — `TopicsPage.tsx`, `path.css`
- The main screen shows the topics of the selected course as a zigzag path, with a banner at the top.
- **Course switcher** (`CourseSwitcher`): choose the course; the path, flashcards and mistakes follow the choice.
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
- Entry point to mistake review and flashcards for the selected course.

### 3.6 Mistakes — `MistakesPage.tsx`
- Up to 20 questions whose **latest** answer was wrong, for the selected course. Opening one starts a mini lesson
  of these questions. A question leaves the list once it is answered correctly.

### 3.7 Flashcards — `FlashcardsPage.tsx`
- Cards with a term, a meaning and an example for the selected course. The course is required.

### 3.8 Profile — `ProfilePage.tsx`
- The user's name, current **streak** (days), total **XP**, the interface language switch and a logout button.

### 3.9 Shared chrome
- **Top bar**: course switcher on the left; streak (flame) and XP (bolt) on the right.
- **Bottom navigation** between the main screens (`components/nav/BottomNav.tsx`).
- **Language switch**: English and Russian, saved in `localStorage` (`itlingo.lang`).
- **Legal pages**: Privacy and Terms (`PrivacyPage.tsx`, `TermsPage.tsx`).
- **Glossary**: words in the English course can be tapped for a short translation. The glossary data is loaded
  on demand from `frontend/public/glossary`.

### 3.10 Installable app — `manifest.webmanifest`, `sw.js`, `offline.html`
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

Base path `/api`. Public means no token is needed.

### 5.1 Authentication (`auth` module)

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | public | create an account and return a session |
| POST | `/api/auth/login` | public | sign in with email and password |
| GET | `/api/auth/me` | JWT | current user |
| GET | `/api/auth/oauth2/google` | public | start Google sign-in (redirects to Google) |
| POST | `/api/auth/google/exchange` | public | trade the one-time code from Google for a session |

Google endpoints answer `503` when Google sign-in is not configured.

### 5.2 Content (`content` module)

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/api/courses?lang=` | public | list of courses |
| GET | `/api/topics?lang=&course=` | public | topics of a course (unknown course gives `404`) |
| GET | `/api/topics/{slug}/questions?lang=` | public | questions of a topic, without the correct answers |
| GET | `/api/flashcards?lang=&course=` | public | flashcards of a course (course is required) |

Content responses can be Protobuf; the frontend requests them that way.

### 5.3 Progress (`progress` module)

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/answers` | JWT | submit an answer and get the result (XP, streak, correctness, explanation) |
| GET | `/api/me/stats` | JWT | XP and streak |
| GET | `/api/me/progress` | JWT | per-topic progress `{slug, total, correct}` |
| GET | `/api/me/mistakes?lang=&course=` | JWT | up to 20 mistakes for a course |

---

## 6. Accounts and security

- Passwords are stored hashed. Registration and login return a JWT valid for one day by default.
- Every request to a protected endpoint needs `Authorization: Bearer <token>`.
- Known limitations are listed in the README.
