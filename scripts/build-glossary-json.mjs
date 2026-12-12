#!/usr/bin/env node
// Builds the lazily loaded glossary asset frontend/public/glossary/english-it.json (ADR 0012) from the
// editable JSON parts frontend/src/data/glossary/part-*.json (the source of truth). Output: one compact
// JSON object, keys sorted, UTF-8. Run after every change of a part and commit the generated file.
//
// Usage: node scripts/build-glossary-json.mjs   (no dependencies)
import { mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const partsDir = join(root, 'frontend', 'src', 'data', 'glossary');
const parts = readdirSync(partsDir)
  .filter((name) => /^part-\d+\.json$/.test(name))
  .sort();
if (parts.length === 0) throw new Error(`no part-*.json files in ${partsDir}`);

// Later parts win on duplicate keys, as in the previous builds.
const merged = new Map();
for (const name of parts) {
  const part = JSON.parse(readFileSync(join(partsDir, name), 'utf8'));
  for (const [word, translation] of Object.entries(part)) {
    if (typeof translation !== 'string') throw new Error(`${name}: "${word}" is not a string`);
    merged.set(word, translation);
  }
}

// Sorted keys (code-unit order) keep the output byte-identical for the same input, so git shows real
// changes only.
const sorted = [...merged.entries()].sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0));
const json = JSON.stringify(Object.fromEntries(sorted));

// Self-check: the file must parse back to exactly the merged entries.
const check = JSON.parse(json);
if (Object.keys(check).length !== merged.size || [...merged].some(([k, v]) => check[k] !== v)) {
  throw new Error('glossary round trip mismatch');
}

const out = join(root, 'frontend', 'public', 'glossary', 'english-it.json');
mkdirSync(dirname(out), { recursive: true });
writeFileSync(out, json, 'utf8');
console.log(`wrote ${out}: ${merged.size} words from ${parts.length} parts, ${Buffer.byteLength(json)} bytes`);
