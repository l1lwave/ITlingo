// English -> Russian glossary for the tappable words of the quiz (F3, ADR 0012).
// The editable source is part-*.json in this folder; scripts/build-glossary-json.mjs merges it into the
// static asset public/glossary/english-it.json. The JSON parts are NOT imported here, so they stay out of
// the bundle: the asset is fetched the first time a tappable text needs it and kept in memory for the page.
import { useEffect, useState } from 'react';

export type Glossary = ReadonlyMap<string, string>;

const GLOSSARY_URL = `${import.meta.env.BASE_URL}glossary/english-it.json`;

// One initial request plus at most one retry per page load; after that the text stays plain.
const MAX_ATTEMPTS = 2;

let loaded: Glossary | null = null;
let pending: Promise<Glossary> | null = null;
let attempts = 0;

async function fetchGlossary(): Promise<Glossary> {
  const res = await fetch(GLOSSARY_URL);
  if (!res.ok) throw new Error(`Glossary request failed (${res.status})`);
  const data: unknown = await res.json();
  if (typeof data !== 'object' || data === null || Array.isArray(data)) throw new Error('Glossary is not an object');
  // A Map, not the parsed object: words such as "constructor" must not hit inherited keys.
  const glossary = new Map<string, string>();
  for (const [word, translation] of Object.entries(data)) {
    if (typeof translation === 'string') glossary.set(word, translation);
  }
  return glossary;
}

// Fetches the glossary once; concurrent callers share one request. A failed load is forgotten, so the
// next tappable text tries again, but only once per page load (MAX_ATTEMPTS); later calls reject at once.
export function loadGlossary(): Promise<Glossary> {
  if (loaded) return Promise.resolve(loaded);
  if (!pending) {
    if (attempts >= MAX_ATTEMPTS) return Promise.reject(new Error('Glossary unavailable'));
    attempts += 1;
    pending = fetchGlossary()
      .then((glossary) => {
        loaded = glossary;
        return glossary;
      })
      .finally(() => {
        pending = null;
      });
  }
  return pending;
}

// The glossary, or null until it has loaded (or when loading failed). Starts loading on first use.
export function useGlossary(): Glossary | null {
  const [glossary, setGlossary] = useState<Glossary | null>(loaded);
  useEffect(() => {
    if (glossary) return;
    let active = true;
    loadGlossary().then(
      (value) => {
        if (active) setGlossary(value);
      },
      () => {
        // Without the glossary the text stays plain; nothing to show to the learner.
      },
    );
    return () => {
      active = false;
    };
  }, [glossary]);
  return glossary;
}

// Any non-letter, non-digit character at the start or end (punctuation, quotes, apostrophes).
const SURROUNDING = /^[^\p{L}\p{N}]+|[^\p{L}\p{N}]+$/gu;

// Returns the Russian translation of an English word, or undefined when the word is unknown.
export function lookupTranslation(glossary: Glossary, word: string): string | undefined {
  const key = word.toLowerCase().replace(SURROUNDING, '');
  if (key === '') return undefined;
  return glossary.get(key);
}
