#!/usr/bin/env node
// Converts proto/itlingo.proto into the protobufjs JSON descriptor the frontend decodes with
// (frontend/src/proto/itlingo.json, ADR 0011). The browser bundle then needs only protobufjs/light,
// without the .proto parser. Run after every change of proto/itlingo.proto and commit the output.
//
// Usage: node scripts/build-proto-json.mjs   (needs `npm ci` in frontend/)
import { createRequire } from 'node:module';
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
// protobufjs is a frontend dependency; resolve it from there.
const protobuf = createRequire(join(root, 'frontend', 'package.json'))('protobufjs');

const schema = protobuf.loadSync(join(root, 'proto', 'itlingo.proto'));
const out = join(root, 'frontend', 'src', 'proto', 'itlingo.json');
mkdirSync(dirname(out), { recursive: true });
// Comments are dropped: they are not needed to decode and would only grow the bundle.
writeFileSync(out, `${JSON.stringify(schema.toJSON({ keepComments: false }), null, 2)}\n`);
console.log(`wrote ${out}`);
