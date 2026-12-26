import { createContext } from 'react';

// Where the link around a word goes. Set by TheoryInlines for the content of a link, read by TheoryWord
// so its translation bubble can offer "Open link" (a button or anchor, never an <a> inside an <a>).
export type TheoryLinkTarget = { kind: 'chapter'; to: string } | { kind: 'external'; href: string };

export const TheoryLinkContext = createContext<TheoryLinkTarget | null>(null);
