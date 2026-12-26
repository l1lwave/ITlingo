import { createContext, useEffect, useState } from 'react';
import { api, type TheoryGlossary } from '../../api';

// English word (lowercase key) to Russian translation, for one course.
export type Glossary = ReadonlyMap<string, string>;

// Read by every theory word; null until the glossary has loaded or when loading failed (words stay plain).
export const TheoryGlossaryContext = createContext<Glossary | null>(null);

// One request per course per page load (ADR 0013). Only a successful request stays cached; a failed one
// is dropped, so the next time the reader opens it asks again.
const cache = new Map<string, Promise<Glossary>>();

function toGlossary(raw: TheoryGlossary): Glossary {
  // A Map, not the parsed object: words such as "constructor" must not hit inherited keys.
  const glossary = new Map<string, string>();
  for (const [word, translation] of Object.entries(raw)) {
    if (typeof translation === 'string') glossary.set(word, translation);
  }
  return glossary;
}

export function loadTheoryGlossary(course: string): Promise<Glossary> {
  let pending = cache.get(course);
  if (!pending) {
    pending = api.theoryGlossary(course).then(toGlossary, (error: unknown) => {
      // Forget the failure so the next call retries; the rejection still reaches this caller.
      cache.delete(course);
      throw error;
    });
    cache.set(course, pending);
  }
  return pending;
}

// The glossary of the course, or null until it has loaded (or when it failed). chapter is only a trigger:
// when the reader opens another chapter, a failed load is tried again. A loaded glossary is cached, so
// it is never requested twice.
export function useTheoryGlossary(course: string, chapter: string): Glossary | null {
  const [loaded, setLoaded] = useState<{ course: string; glossary: Glossary } | null>(null);

  useEffect(() => {
    let active = true;
    loadTheoryGlossary(course).then(
      (glossary) => {
        if (active) setLoaded({ course, glossary });
      },
      () => {
        // Nothing to show the learner: the words simply stay plain.
      },
    );
    return () => {
      active = false;
    };
  }, [course, chapter]);

  return loaded?.course === course ? loaded.glossary : null;
}
