// English -> Russian glossary for the tappable words of the quiz (F3, ADR 0011).
// The editable source is part-*.json in this folder; scripts/build-glossary.mjs turns it into the binary
// asset public/glossary/english-it.pb. The JSON parts are NOT imported here, so they stay out of the
// bundle: the asset is fetched the first time a tappable text needs it and kept in memory for the session.
import { useEffect, useState } from 'react';
import { loadProto } from '../../api';

export type Glossary = ReadonlyMap<string, string>;

const GLOSSARY_URL = `${import.meta.env.BASE_URL}glossary/english-it.pb`;

let loaded: Glossary | null = null;
let pending: Promise<Glossary> | null = null;

// Fetches and decodes the glossary once; concurrent callers share one request. A failed load is
// forgotten, so the next tappable text tries again.
export function loadGlossary(): Promise<Glossary> {
  if (loaded) return Promise.resolve(loaded);
  if (!pending) {
    pending = (async () => {
      const [proto, res] = await Promise.all([loadProto(), fetch(GLOSSARY_URL)]);
      if (!res.ok) throw new Error(`Glossary request failed (${res.status})`);
      loaded = proto.decodeGlossary(new Uint8Array(await res.arrayBuffer()));
      return loaded;
    })().finally(() => {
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
