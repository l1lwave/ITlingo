# ITlingo

A Duolingo-style web and iPhone app for IT interview preparation. Users register, pick a course and topic, answer
exercises (multiple choice, translation, listening, word bank, matching), and build a daily streak and XP.

Built as a modular Spring Boot monolith with a React + TypeScript frontend and a native SwiftUI app. Topics and
questions are original and available in English and Russian; the theory chapters are in English.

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
  flashcards with English IT terms, their meaning and an example.
- **Theory** — Java interview theory to read, in English: 36 chapters with code examples, tables and images. Any
  word outside the code can be tapped to see its Russian translation.
- **Glossary** — English words in the exercises can be tapped to see a short Russian translation.
- **Sign-in** — email and password, plus optional Google sign-in (server-side OAuth flow, enabled only when a
  client ID and secret are configured).
- **iPhone app** — a native SwiftUI client with the same path, exercises, practice and theory. It signs in with
  email and password; Google sign-in is available only on the web. See [ios/README.md](ios/README.md).
- **Installable web app (PWA)** — manifest, service worker and an offline page for the app shell.
- **Two languages** — English and Russian, switched in the interface.

## Architecture

```
frontend (React/Vite, :5173 in development)     ios (SwiftUI)
        │  /api/* (proxied by Vite)                 │  /api/*
        ▼                                           ▼
backend (Spring Boot, :8081) — one application, four modules:
        ├─ auth      — users, registration, login, JWT, Google sign-in, security configuration
        ├─ content   — courses, topics, questions and flashcards (ContentService is its only public API)
        ├─ progress  — answers, XP, streak, mistakes, statistics (uses ContentService, never content repositories)
        └─ theory    — theory chapters, their glossary and images, read from files at startup (no database tables)
        │
        ▼
MySQL 8 (database `itlingo`, schema created by Hibernate)
```

Modules talk to each other only through their `*Service` classes. On every start the seeder adds the starter
content that is missing from the database; it never deletes or overwrites text.

Content responses (topics, questions, flashcards, courses) are JSON. The backend can also return them as Protobuf
(`proto/itlingo.proto`), but the current clients do not use it. See
`docs/adr/0012-json-on-frontend-lazy-glossary.md`.

## Tech stack

- **Backend:** Java 17, Spring Boot 4.2, Spring Security with JWT (jjwt), Spring Data JPA, MySQL 8, Maven
- **Frontend:** React 19, TypeScript, Vite 8, React Router 7, plain `fetch`, plain CSS, oxlint
- **iOS:** SwiftUI, iOS 17 or newer, XcodeGen
- **Tests:** JUnit 5, Mockito, `@WebMvcTest` (backend). There is no frontend or iOS test runner yet.

## Repository layout

- `backend/` — the Spring Boot application.
- `frontend/` — the web interface.
- `ios/` — the native iPhone app.
- `proto/` — Protobuf schema for content responses (read by the backend build).
- `docs/adr/` — architecture decision records.
- `design/` — HTML mockups of the screens.
- `scripts/` — `init-dev-env.sh` (creates the local settings file), `smoke-backend.sh` (backend startup check),
  `visual-check.mjs` (headless browser walk-through) and `build-glossary-json.mjs` (rebuilds the glossary file).

## Getting started

### Prerequisites

- JDK 17 or newer, Maven 3.8+
- Node.js 22 (20.19 or newer works)
- MySQL 8 on `localhost:3306`, installed locally or run with Docker
- For the iPhone app: a Mac with Xcode 26 and XcodeGen

### 1. Create the local settings and start MySQL

The backend has no default passwords or secrets and does not start without its settings. Create them once:

```bash
scripts/init-dev-env.sh
```

The script asks for the MySQL user and password and writes them to `backend/.env` together with a random
`JWT_SECRET`. Git ignores this file; never commit it.

- **Local MySQL:** enter a user that already exists. The database `itlingo` is created automatically if the user is
  allowed to create databases.
- **Docker:** choose a new user name (not `root`) and a password. Then add a line
  `MYSQL_ROOT_PASSWORD=<another password>` to `backend/.env` and start the container:

```bash
docker compose --env-file backend/.env up -d
```

The container creates the user and the database `itlingo`. Its port is open only on your own computer.

### 2. Start the backend (port 8081)

```bash
cd backend && mvn spring-boot:run
```

### 3. Start the frontend (port 5173)

```bash
cd frontend && npm ci && npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to the backend.

### 4. Run the iPhone app (optional)

```bash
cd ios && xcodegen generate && open ITlingo.xcodeproj
```

Pick a simulator and press Run. The app uses `http://localhost:8081`; the address can be changed on its sign-in screen.

### Checks

```bash
cd backend && mvn -B clean verify                 # unit and slice tests, no database needed
cd frontend && npm run lint && npm run build      # oxlint and production build
bash scripts/smoke-backend.sh <path-to-checkout>   # starts the backend on port 8090 with database itlingo_smoke, prints SMOKE OK
node scripts/visual-check.mjs <path-to-checkout>   # builds the frontend, walks the main screens in RU and EN, prints VISUAL OK
```

`visual-check.mjs` needs headless Chrome (set `CHROME=/path/to/chrome` if it is not found) and `npm ci` in
`frontend/`. Both scripts read the database user and password from `backend/.env` and use the separate database
`itlingo_smoke`, so the MySQL user needs rights on it (`.env.example` shows the command for the Docker user).

## Configuration

Values are read from `backend/.env` and from environment variables; a variable wins over the file. The full list with
comments is in [.env.example](.env.example).

| Variable | Default | Purpose |
|---|---|---|
| `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | none, **required** | database user and password |
| `JWT_SECRET` | none, **required** | signs JWTs; random, at least 32 bytes. Changing it signs everyone out |
| `SPRING_DATASOURCE_URL` | database `itlingo` on `localhost:3306` | database address |
| `SESSION_COOKIE_SECURE` | `true` | the web session cookie is sent over https only. `init-dev-env.sh` sets `false` for local http |
| `JWT_EXPIRATION_MS` | 86400000 (one day) | lifetime of a JWT |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | empty (Google sign-in disabled) | Google sign-in. The secret is read only from the environment and is never stored in the repository |
| `GOOGLE_REDIRECT_URI` | `http://localhost:5173/api/auth/oauth2/callback/google` | must be listed in the Google OAuth client |
| `APP_FRONTEND_URL` | `http://localhost:5173` | public address of the frontend |
| `CORS_ALLOWED_ORIGIN` | `http://localhost:5173` | the one origin allowed to call the API directly |
| `RATE_LIMIT_*` | see `.env.example` | request limits for sign-in, registration and answers |
| `RATE_LIMIT_TRUSTED_PROXIES` | `0` | number of your own reverse proxies in front of the backend |

### Before a public deployment

- Serve the site over https and keep `SESSION_COOKIE_SECURE` at `true`; over plain http the web sign-in does not last.
- Set `RATE_LIMIT_TRUSTED_PROXIES` to the real number of proxies. Otherwise all visitors share one limit, or clients can
  fake their address.
- Send the security headers (Content-Security-Policy and others) from the server that hosts the built frontend. In this
  repository only `npm run preview` sends the full set; the values are in `frontend/security-headers.js`.

## Known limitations

- Registration tells whether an email is already taken; hiding that needs email confirmation.
- Repeated wrong passwords, even from someone else, can block password sign-in to an account for up to 15 minutes.
- The request limits are counted in memory, separately in each backend instance.
- Unauthenticated requests get `403` instead of `401`.
- Google sign-in needs an authorised redirect URI in the Google Cloud Console for every address the app is opened from.

## Documentation

- [FUNCTIONALITY.md](FUNCTIONALITY.md) — what each screen and endpoint does, and the rules behind them.
- [docs/adr/](docs/adr/) — architecture decisions (sessions, Google sign-in, theory, PWA, glossary).
