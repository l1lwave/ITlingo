// Flashcard progress lives on this device (ADR 0006 point 5): a JSON array of card slugs.

// Flashcards always come from the English-for-IT course (ADR 0006 point 4).
export const CARDS_COURSE = 'english-it';

const KNOWN_KEY = 'itlingo.cards.known';

// Known card slugs. A missing, corrupt or unavailable store counts as nothing known.
export function loadKnownCards(): string[] {
  try {
    const parsed: unknown = JSON.parse(localStorage.getItem(KNOWN_KEY) ?? '[]');
    return Array.isArray(parsed) ? parsed.filter((item): item is string => typeof item === 'string') : [];
  } catch {
    return [];
  }
}

export function saveKnownCards(slugs: string[]): void {
  try {
    localStorage.setItem(KNOWN_KEY, JSON.stringify(slugs));
  } catch {
    // Storage unavailable: the progress lasts for this visit only.
  }
}
