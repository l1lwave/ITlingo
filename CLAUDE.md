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

## Commands

- Backend build and tests: `cd backend && mvn -B clean verify`
- Backend run: `cd backend && mvn spring-boot:run` (needs local MySQL)
- Backend start check: `scripts/smoke-backend.sh <checkout-path>` — starts the backend of that checkout on
  port 8090 with its own database `itlingo_smoke`, checks `GET /api/topics?lang=ru`, stops it. Prints
  `SMOKE OK` or `SMOKE FAIL` with the key error lines. Never touches port 8081 or the `itlingo` database.
- Frontend: `cd frontend && npm ci`, `npm run lint`, `npm run build`, `npm run dev`
- There is no frontend test runner yet, and the backend has no tests yet. Adding a test framework or
  any dependency is a tech-lead decision.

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
  developer's) and `itlingo_smoke` (only through `scripts/smoke-backend.sh`).
- Do not start the backend on port 8081 from a worktree; it collides with the developer's running app.
  Tests must not need a running server. The only allowed way to start the backend from a worktree is
  `scripts/smoke-backend.sh`.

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
- Never print or log passwords, JWTs, or the JWT secret.
- Code comments in English. Reports to the user are written in Russian.
- Retry limit: 3 attempts (one attempt = one change + one re-run). After that, return an ESCALATION report.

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
