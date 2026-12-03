# ITlingo

ITlingo is a Duolingo-style web app for IT interview preparation: users register, pick a topic,
answer multiple-choice questions, and earn XP and a daily streak. Branding and question content are
original; never copy Duolingo's name, logo, mascot, or third-party question banks.

## Stack and layout

| Part | Path | Tech |
|------|------|------|
| Backend | `backend/` | Spring Boot 3.2.5, Java 17, Maven (system `mvn`, no wrapper), Spring Security + jjwt 0.12.3, Spring Data JPA, MySQL 8 |
| Frontend | `frontend/` | React 19, TypeScript, Vite 8, React Router 7, plain `fetch` in `src/api.ts`, plain CSS in `src/index.css`, oxlint |
| Database | local MySQL at `localhost:3306`, database `itlingo` (root/root, dev only) | Schema created by Hibernate `ddl-auto: update`; no Flyway |

Backend is a modular monolith. Main class `com.itlingo.AuthServiceApplication` (must stay in the
root package so all modules are scanned). Modules:

- `com.itlingo.auth` — users, register/login, JWT (`JwtUtil`, `JwtAuthFilter`, `SecurityConfig`). Security-sensitive.
- `com.itlingo.content` — topics, questions, `ContentSeeder` (seeds only when the DB is empty). Public API: `ContentService`.
- `com.itlingo.progress` — answers, XP, streak. Uses `ContentService`, never content repositories directly.

Modules talk to each other only through their `*Service` classes.

API (port 8081; the Vite dev server proxies `/api` to it):

| Method | Path | Auth |
|--------|------|------|
| POST | `/api/auth/register`, `/api/auth/login` | public |
| GET | `/api/auth/me` | JWT |
| GET | `/api/topics`, `/api/topics/{slug}/questions` | public (never return the correct answer) |
| POST | `/api/answers` | JWT |
| GET | `/api/me/stats` | JWT |
| GET | `/api/me/progress` | JWT (per-topic `{slug,total,correct}`) |
| GET | `/api/courses?lang=` | public (`[{slug,title,kind}]`, ADR 0005) |
| GET | `/api/topics?lang=&course=` | public (course's topics + shared for programming; unknown course → 404) |
| GET | `/api/me/mistakes?lang=&course=` | JWT (questions whose latest answer is wrong, max 20, ADR 0006) |
| GET | `/api/flashcards?lang=&course=` | public (`[{slug,term,meaning,example}]`, course required, ADR 0006) |

## Commands

- Backend build and tests: `cd backend && mvn -B clean verify`
- Backend run: `cd backend && mvn spring-boot:run` (needs local MySQL)
- Backend start check: `scripts/smoke-backend.sh <checkout-path>` — starts the backend of that checkout on
  port 8090 with its own database `itlingo_smoke`, checks `GET /api/topics?lang=ru`, stops it. Prints
  `SMOKE OK` or `SMOKE FAIL` with the key error lines. Never touches port 8081 or the `itlingo` database.
- Frontend: `cd frontend && npm ci`, `npm run lint`, `npm run build`, `npm run dev`
- Frontend visual check: `node scripts/visual-check.mjs <checkout-path> [output-dir]` — builds that
  checkout's frontend, starts its backend on port 8091 with the `itlingo_smoke` database, serves the
  build on port 5175, registers a throwaway user and walks the main screens in RU and EN in headless
  Chrome at 390×844 (login, path, profile, quiz, correct and wrong answer, lesson complete, streak, path
  after the lesson, Practice, review of mistakes, flashcards). Saves 24 numbered PNG screenshots and prints their paths; prints `VISUAL OK` or
  `VISUAL FAIL` (console errors, uncaught exceptions, 5xx API calls, horizontal overflow, or a broken
  flow). Needs `npm ci` done in the checkout. Run one visual check at a time (fixed ports).
- Backend tests: JUnit 5 + Mockito + `@WebMvcTest`, no database needed. There is no frontend test
  runner yet. Adding a test framework or any dependency is a tech-lead decision.

## Known technical debt (do not "fix" without a task)

- JWT is stored in `localStorage` on the frontend.
- Unauthenticated requests get 403 instead of 401.
- `hibernate.dialect` is set explicitly in `application.yml` (Hibernate warns it is not needed).

## Team workflow

Work is done by a team of agents defined in `.claude/agents/`. The user gives every task to the
**tech lead**. The tech lead plans, splits the task, and delegates. Cheap, fast juniors do the bulk of
the work; higher-rank agents review and fix hard problems.

```
user ──► techlead ──► junior-backend / junior-frontend   (fast, model: haiku)
             │              │ ESCALATION after 3 failed attempts
             │              ▼
             ├──────► senior-dev                          (hard problems, model: opus)
             │              │ ESCALATION after 3 failed attempts ──► techlead reports to user
             ├──────► junior-tester                       (tests after code is committed)
             ├──────► reviewer                            (review of every branch + final build)
             └──────► researcher                          (library and API questions)
```

If this session is the main conversation and the user addresses the tech lead (for example
"техлид: ..." or "tech lead: ..."), act as the tech lead yourself: follow `.claude/agents/techlead.md`
and dispatch the other agents with the Agent tool. Do not run the tech lead as a subagent from the
main session, because subagents cannot start other subagents.

### Ranks and permissions

| Agent | Rank | Model | May edit | May not |
|-------|------|-------|----------|---------|
| techlead | lead | opus | `docs/plan/`, `docs/adr/` only | write production code or tests |
| senior-dev | senior | opus | any file in its worktree | push, merge, rebase, reset |
| reviewer | senior | sonnet | nothing (read-only) | edit, commit, merge |
| researcher | — | sonnet | nothing (read-only) | write project code |
| junior-backend | junior | haiku | only files listed in FILES under `backend/` | `com.itlingo.auth`, `SecurityConfig`, `pom.xml`, `application.yml`, XP/streak rules |
| junior-frontend | junior | haiku | only files listed in FILES under `frontend/` | auth/token handling, `vite.config.ts`, `package.json` |
| junior-tester | junior | haiku | test files only (`src/test/**`, `*.test.ts(x)`) | production code, dependencies |

### Routing rules

| Task | Owner |
|------|-------|
| New topics or questions in `ContentSeeder`, simple read endpoints, DTO records, repository query methods, simple service methods | junior-backend |
| New page or component, styling in `index.css`, calling an existing endpoint from `api.ts` | junior-frontend |
| Tests for a committed branch | junior-tester |
| Anything in `com.itlingo.auth`, `SecurityConfig`, JWT, CORS, passwords, token storage | senior-dev |
| XP, streak, hearts or other progress rules; `@Transactional` logic; concurrency | senior-dev |
| Data model changes (new question types, new entities with relations), adding dependencies, migrating to Flyway | senior-dev (after a tech-lead ADR) |
| Any ESCALATION from a junior; merge conflicts; blocker findings from the reviewer | senior-dev |
| Choosing a library or checking an unfamiliar API | researcher |

### Rules for everyone

- Work only inside the worktree given in the task message; never touch files outside it.
- Never push, rebase, reset, or switch branches. Only the tech lead merges, using `scripts/merge-feature.sh`.
- Never run `DROP`, `TRUNCATE` or `DELETE` on the database by hand. Never touch other databases on the
  local MySQL server (for example `eco_*`). The only databases the team uses are `itlingo` (the
  developer's) and `itlingo_smoke` (only through `scripts/smoke-backend.sh` and
  `scripts/visual-check.mjs`).
- Do not start the backend on port 8081 from a worktree; it collides with the developer's running app.
  Tests must not need a running server. The only allowed ways to start the backend from a worktree are
  `scripts/smoke-backend.sh` and `scripts/visual-check.mjs`.
- Never print or log passwords, JWTs, or the JWT secret.
- Code comments in English. Reports to the user are written in Russian.
- Retry limit: 3 attempts (one attempt = one change + one re-run). After that, return an ESCALATION report.

### Backend start check (mandatory)

Unit and slice tests do not prove the application starts: bean wiring, configuration, the Hibernate
schema update and the seeder only run on a real start. (On 2026-12-01 a reviewed branch with 99 green
tests was merged and the backend failed to start — see T11.) Therefore:

- Any branch that changes `backend/` must print `SMOKE OK` from `scripts/smoke-backend.sh <worktree>`:
  - the developer (senior-dev or junior-backend) runs it before reporting DONE;
  - the reviewer runs it in REVIEW mode; `SMOKE FAIL` is a blocker, so no APPROVE;
  - the tech lead does not merge a backend branch without the reviewer's `SMOKE OK`.
- FINAL_BUILD also runs it on the integration checkout.
- After merging backend changes, the tech lead restarts the developer's backend (or tells the user to)
  and confirms it starts.

### Frontend visual check (mandatory)

Reading CSS and building is not enough to know what users see. (On 2026-12-02 a progress-ring mask that
covered the current lesson node passed two code reviews and was only found in a browser — see P4.)
Therefore:

- Any branch that changes how the app looks or behaves in the browser (`frontend/src/**/*.tsx`,
  `*.css`, `frontend/index.html`, dictionaries) must pass `node scripts/visual-check.mjs <worktree>`:
  - the developer (junior-frontend or senior-dev) runs it before reporting DONE and looks at the
    screenshots of the screens they changed;
  - the reviewer runs it in REVIEW mode, opens every screenshot of the screens the branch touches with
    the Read tool, and compares them with the approved mock (`design/*.html`) and the plan. `VISUAL FAIL`
    is a blocker; something visibly wrong in a screenshot (overlap, clipping, wrong colour/state, missing
    or untranslated text, broken layout) is at least a major finding;
  - the tech lead does not merge such a branch unless the reviewer quotes `VISUAL OK` and states which
    screenshots were inspected.
- If the change affects a screen the script does not reach, the reviewer says so explicitly, and the
  tech lead checks that screen in the browser before merging.
- FINAL_BUILD also runs it on the integration checkout.

### Git setup (one time)

The workflow needs git. If `git rev-parse --is-inside-work-tree` fails, the tech lead stops and asks
the user to set it up:

```bash
git init -b main && git add -A && git commit -m "Initial ITlingo project" && git branch develop
```

- `develop` is the integration branch. Every subtask gets its own branch and worktree:
  `scripts/new-task.sh <id> <role> <slug>` prints the worktree path.
- Approved branches are merged into `develop` with `scripts/merge-feature.sh <branch>`.
- Worktrees live in `../ITlingo-worktrees/`.
