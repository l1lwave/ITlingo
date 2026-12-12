#!/usr/bin/env node
// Builds the binary glossary asset frontend/public/glossary/english-it.pb (ADR 0011) from the editable
// JSON parts frontend/src/data/glossary/part-*.json. The output is the Glossary message of
// proto/itlingo.proto. Run after every change of a part and commit the .pb file.
//
// Usage: node scripts/build-glossary.mjs   (needs `npm ci` in frontend/)
import { createRequire } from 'node:module';
import { mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
// protobufjs is a frontend dependency; resolve it from there.
const protobuf = createRequire(join(root, 'frontend', 'package.json'))('protobufjs');

const partsDir = join(root, 'frontend', 'src', 'data', 'glossary');
const parts = readdirSync(partsDir)
  .filter((name) => /^part-\d+\.json$/.test(name))
  .sort();
if (parts.length === 0) throw new Error(`no part-*.json files in ${partsDir}`);

// Later parts win on duplicate keys, as Object.assign did in the old bundled loader.
const merged = new Map();
let jsonBytes = 0;
for (const name of parts) {
  const raw = readFileSync(join(partsDir, name));
  jsonBytes += raw.length;
  const part = JSON.parse(raw.toString('utf8'));
  for (const [word, translation] of Object.entries(part)) {
    if (typeof translation !== 'string') throw new Error(`${name}: "${word}" is not a string`);
    merged.set(word, translation);
  }
}

// Sorted keys keep the output byte-identical for the same input, so git shows real changes only.
const entries = Object.fromEntries([...merged.entries()].sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0)));

const Glossary = protobuf.loadSync(join(root, 'proto', 'itlingo.proto')).lookupType('itlingo.Glossary');
const bytes = Glossary.encode(Glossary.create({ entries })).finish();

// Self-check: the file must decode back to exactly the merged entries.
const decoded = Glossary.decode(bytes).entries;
if (Object.keys(decoded).length !== merged.size || [...merged].some(([k, v]) => decoded[k] !== v)) {
  throw new Error('glossary round trip mismatch');
}

const out = join(root, 'frontend', 'public', 'glossary', 'english-it.pb');
mkdirSync(dirname(out), { recursive: true });
writeFileSync(out, bytes);
console.log(`wrote ${out}: ${merged.size} words from ${parts.length} parts, ${jsonBytes} bytes JSON -> ${bytes.length} bytes`);
