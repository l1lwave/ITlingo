# ITlingo

A Duolingo-style web app for IT interview preparation. Users register, pick a course and topic, answer
exercises (multiple choice, translation, listening, word bank, matching), and build a daily streak and XP.

Built as a modular Spring Boot monolith with a React + TypeScript frontend. All content (topics and
questions) is original and available in English and Russian.

## Features

- **Courses and topics** — a learning path of topics per course: Java (the largest, including interview
  preparation), English for IT, and starter Python and JavaScript topics. The path has a topic picker, and
  each topic opens a snake of its questions; tapping a question starts the lesson from it.
- **Exercises** — multiple choice, translation, listening (browser speech synthesis), typed transcription,
  word bank (assemble the answer from tiles), and matching pairs. Each answer gets an immediate explanation.
- **Progress** — XP for the first correct answer to each question, and per-topic progress: how many of its
  questions have been answered correctly at least once.
- **Daily streak** — one streak day per calendar day. Several lessons on the same day count once. The streak
  grows only when the previous day was also active; otherwise it starts again from 1.
- **Practice** — a list of your recent mistakes (the latest answer to a question is wrong, up to 20) and
  flashcards with a term, a meaning and an example for each course.
- **Glossary** — words in the English course can be tapped to see a short translation.
- **Sign-in** — email and password, plus optional Google sign-in (server-side OAuth flow, enabled only when a
  client ID and secret are configured).
- **Installable web app (PWA)** — manifest, service worker and an offline page for the app shell.
- **Two languages** — English and Russian, switched in the interface.

## Architecture

```
itlingo-frontend (React/Vite, :5173 in development)
        │  /api/* (proxied by Vite in development)
        ▼
backend (Spring Boot, :8081) — one application, three modules:
        ├─ auth      — users, registration, login, JWT, Google sign-in, security configuration
        ├─ content   — courses, topics, questions and flashcards (ContentService is its only public API)
        └─ progress  — answers, XP, streak, mistakes, statistics (uses ContentService, never content repositories)
        │
        ▼
MySQL 8 (database `itlingo`, schema created by Hibernate)
```

Modules talk to each other only through their `*Service` classes. Content is seeded at startup only when the
database is empty and new questions are added on each start.

Content responses (topics, questions, flashcards, courses) can be returned as Protobuf
(`proto/itlingo.proto`); the frontend decodes them with `protobufjs`. See `docs/adr/0011-protobuf-content-and-lazy-glossary.md`.

## Tech stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Security with JWT (jjwt), Spring Data JPA, MySQL 8, Maven
- **Frontend:** React 19, TypeScript, Vite 8, React Router 7, plain `fetch`, plain CSS, oxlint
- **Tests:** JUnit 5, Mockito, `@WebMvcTest` (backend). There is no frontend test runner yet.

## Repository layout

- `backend/` — the Spring Boot application.
- `frontend/` — the web interface.
- `proto/` — Protobuf schema for content responses (read by the backend build).
- `docs/adr/` — architecture decision records.
- `design/` — HTML mockups of the screens.
- `scripts/` — `smoke-backend.sh` (backend startup check) and `visual-check.mjs` (headless browser walk-through).

## Getting started

### Prerequisites

- JDK 17 or newer, Maven 3.8+
- Node.js 22 (20.19 or newer works)
- MySQL 8 on `localhost:3306` with user `root`, password `root` (development only). The database `itlingo`
  is created automatically.

### 1. Start MySQL

Either run MySQL 8 locally, or with Docker:

```bash
docker compose up -d db
```

The compose file creates the MySQL 8 container on port 3306 with root password `root`. The application creates
its own database.

### 2. Start the backend (port 8081)

```bash
cd backend && mvn spring-boot:run
```

### 3. Start the frontend (port 5173)

```bash
cd frontend && npm ci && npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to the backend.

### Checks

```bash
cd backend && mvn -B clean verify                 # unit and slice tests, no database needed
cd frontend && npm run lint && npm run build      # oxlint and production build
bash scripts/smoke-backend.sh <path-to-checkout>   # starts the backend on port 8090 with database itlingo_smoke, prints SMOKE OK
node scripts/visual-check.mjs <path-to-checkout>   # builds the frontend, walks the main screens in RU and EN, prints VISUAL OK
```

`visual-check.mjs` needs headless Chrome (set `CHROME=/path/to/chrome` if it is not found) and `npm ci` in
`frontend/`.

## Configuration

Values are read from environment variables with defaults in `backend/src/main/resources/application.yml`.
The defaults are for local development only.

| Variable | Default | Purpose |
|---|---|---|
| `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | `localhost:3306/itlingo`, `root` / `root` | database connection |
| `JWT_SECRET` | a development placeholder | signs JWTs. Set a real secret before any deployment |
| `JWT_EXPIRATION_MS` | 86400000 (one day) | lifetime of a JWT |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | empty (Google sign-in disabled) | Google sign-in. The secret is read only from the environment and is never stored in the repository |
| `GOOGLE_REDIRECT_URI` | `http://localhost:5173/api/auth/oauth2/callback/google` | must be listed in the Google OAuth client |
| `APP_FRONTEND_URL` | `http://localhost:5173` | public address of the frontend |
| `CORS_ALLOWED_ORIGIN` | `http://localhost:5173` | the one origin allowed to call the API directly |

Never commit real secrets. Put them in your shell environment or a local run configuration.

## Known limitations

- The JWT is stored in `localStorage` on the frontend.
- Unauthenticated requests get `403` instead of `401`.
- `hibernate.dialect` is set explicitly; Hibernate warns that it is not needed.
- Google sign-in needs an authorised redirect URI in the Google Cloud Console for every address the app is opened from.

## Documentation

- [FUNCTIONALITY.md](FUNCTIONALITY.md) — what each screen and endpoint does, and the rules behind them.
- [docs/adr/](docs/adr/) — architecture decisions (protobuf, Google sign-in, PWA, glossary).
