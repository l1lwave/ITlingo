# ADR 0011: Protobuf for content responses and a lazy binary glossary

Date: 2026-12-12. Status: accepted.

## Context

The owner asked to reduce memory use and to move the content data from JSON to Protobuf.
Measured on 2026-12-12: the English glossary is 80 KB of JSON (2414 words) and is bundled into the main JavaScript
file, which is about 330 KB. Lesson content is small (one lesson of questions is a few KB). Most of the memory
cost on the client is the glossary loaded eagerly at start, not the content responses.

## Decision

1. **Shared schema.** One file `proto/itlingo.proto` at the repository root defines the messages for the
   content API: `Course`, `Topic`, `Question`, `Option`, `Flashcard`, and the list wrappers. It is the only
   source of truth for the binary format.
2. **Backend: content negotiation, JSON stays the default.** The endpoints `GET /api/courses`,
   `GET /api/topics`, `GET /api/topics/{slug}/questions` and `GET /api/flashcards` return Protobuf when the request
   has `Accept: application/x-protobuf`, and JSON otherwise. Responses have the same fields in both formats.
   Auth, progress and answer endpoints are not changed.
   Dependency: `com.google.protobuf:protobuf-java` with a pinned version in `pom.xml`; code generation with
   `protoc` through a pinned Maven plugin. This is the one approved new backend dependency family.
3. **Frontend: decode Protobuf for content.** The frontend uses `protobufjs` (pinned in `package.json`, the one
   approved new frontend dependency) to decode the content responses. The JSON path stays as a fallback.
4. **Glossary as a binary asset, loaded lazily.** The glossary JSON parts are converted once by a script
   (`scripts/build-glossary.mjs`, committed) into `frontend/public/glossary/english-it.pb`, a Protobuf
   message `Glossary { map<string, string> entries = 1; }`. The bundle no longer imports the glossary; the
   file is fetched the first time a tappable word is needed, and cached in memory for the session.
   The JSON parts stay in the repository as the editable source; the `.pb` file is generated from them and
   committed.
5. **Tests.** Backend: a round-trip test (encode with the generated class, decode, compare with the JSON view)
   for each message, and a controller test that the Accept header switches the format. Frontend: lint and build;
   the visual check must still pass on the quiz screens.

## Consequences

- Backend: one new dependency family and a generated code step; `proto/` is read by the build. Senior-dev work.
- Frontend: one new dependency (`protobufjs`); the glossary moves from the bundle to a lazy fetch.
- Rollback: JSON stays the default and the glossary JSON parts stay in the repository, so both can be switched back
  by changing the Accept header and the loader.
- Not in scope: storing content in Protobuf in the database; changing the seeder; changing answer or progress APIs.
