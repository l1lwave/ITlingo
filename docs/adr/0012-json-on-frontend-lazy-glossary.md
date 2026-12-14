# ADR 0012: JSON on the frontend, lazy glossary (supersedes ADR 0011 decisions 3 and 4)

Date: 2026-12-12. Status: accepted.

## Context

ADR 0011 added Protobuf decoding on the frontend (`protobufjs`) and a binary glossary `english-it.pb`.
Measured after the change (P1): the `protobufjs` chunk is 106 KB raw and 28.4 KB gzip; the Protobuf glossary is
67.9 KB raw and 26.9 KB gzip, while the JSON glossary is 20.8 KB gzip. For the topic list Protobuf is also larger
after gzip (7.4 KB against 6.9 KB). Decoding gives no memory saving, because the glossary is still fully loaded into a
map. The only real gain is that the glossary is loaded lazily, and that gain does not need Protobuf.

The owner asked for the fastest load and the lowest memory use.

## Decision

1. **Frontend reads JSON only.** `protobufjs` is removed from `frontend/package.json` and the `proto` chunk is removed
   from the frontend. Content requests use the default JSON path.
2. **Glossary as JSON, loaded lazily.** The glossary is served as a static JSON file generated from the JSON parts in
   `frontend/src/data/glossary/part-*.json` (the source of truth). It is fetched the first time a tappable word is
   needed and kept in memory for the session. The bundle does not contain the glossary.
3. **Backend Protobuf endpoints stay** (ADR 0011 decision 2). They are unused by the frontend, cost nothing on load,
   and keep the schema tested. Removing them is a separate decision.

## Consequences

- Smaller main chunk and no extra chunk for decoding; fewer dependencies on the frontend.
- Glossary transfer is the smallest on the wire (gzip JSON).
- The `.pb` glossary file and `scripts/build-glossary.mjs` are removed or no longer used by the app.
- Rollback: the Protobuf path stays on the backend, so the frontend can switch back by changing the request header.
