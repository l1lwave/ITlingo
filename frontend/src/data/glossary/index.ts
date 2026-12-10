// English -> Russian glossary for the tappable words of the quiz (F3).
// Each part-*.json file is one JSON object: lowercase English word -> Russian translation.
// The glob is eager, so the build does not fail while some parts are still missing.
const parts = import.meta.glob<Record<string, string>>('./part-*.json', { eager: true, import: 'default' });

const glossary: Record<string, string> = {};
for (const part of Object.values(parts)) {
  Object.assign(glossary, part);
}

// Any non-letter, non-digit character at the start or end (punctuation, quotes, apostrophes).
const SURROUNDING = /^[^\p{L}\p{N}]+|[^\p{L}\p{N}]+$/gu;

// Returns the Russian translation of an English word, or undefined when the word is unknown.
export function lookupTranslation(word: string): string | undefined {
  const key = word.toLowerCase().replace(SURROUNDING, '');
  // hasOwn: plain object keys such as "constructor" must not match inherited properties.
  if (key === '' || !Object.hasOwn(glossary, key)) return undefined;
  return glossary[key];
}
