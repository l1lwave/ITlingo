import {
  useEffect,
  useLayoutEffect,
  useRef,
  useState,
  type KeyboardEvent as ReactKeyboardEvent,
  type MouseEvent as ReactMouseEvent,
} from 'react';
import { lookupTranslation, useGlossary } from '../data/glossary';
import './tappable-text.css';

type Props = {
  // English text. Words with a glossary entry can be tapped to show the Russian translation.
  text: string;
  // True when the text sits inside another control (an option <button>). Interactive content
  // (role=button, tabindex) is not allowed inside a <button>, so the words are plain spans that
  // only react to pointer taps; keyboard users operate the enclosing control.
  nested?: boolean;
};

// A word is a run of letters or digits, with inner apostrophes or hyphens ("don't", "end-to-end").
// Splitting with a capture group puts the words at odd indexes; everything else is plain text.
const WORD = /([\p{L}\p{N}]+(?:['’-][\p{L}\p{N}]+)*)/u;

// Minimal gap between the bubble and the viewport edges, in px.
const EDGE = 8;

// Renders text with tappable English words. Only one translation bubble is open at a time.
// The words become tappable once the glossary has loaded (the first text that needs it starts the load).
// Inline only: no extra spacing, so the text keeps its layout. Safe inside a <button>: the word
// click stops propagation, so tapping a word never selects the enclosing option.
export default function TappableText({ text, nested = false }: Props) {
  const rootRef = useRef<HTMLSpanElement>(null);
  const bubbleRef = useRef<HTMLSpanElement>(null);
  // Index in the split parts of the word whose bubble is open, or null.
  const [open, setOpen] = useState<number | null>(null);
  // Loaded lazily (ADR 0011): until it arrives, the text renders as plain words, then the known ones
  // become tappable. No placeholder, so the layout does not change.
  const glossary = useGlossary();

  useEffect(() => {
    if (open === null) return;
    // A tap outside this text, or Escape, closes the bubble.
    const onPointerDown = (event: PointerEvent) => {
      if (!(event.target instanceof Node) || !rootRef.current?.contains(event.target)) setOpen(null);
    };
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setOpen(null);
    };
    document.addEventListener('pointerdown', onPointerDown);
    document.addEventListener('keydown', onKeyDown);
    return () => {
      document.removeEventListener('pointerdown', onPointerDown);
      document.removeEventListener('keydown', onKeyDown);
    };
  }, [open]);

  // Keep the bubble inside the viewport: the CSS centres it on the word, so a word near the left
  // or right edge would push it off screen. Measured before paint, so there is no visible jump.
  useLayoutEffect(() => {
    const bubble = bubbleRef.current;
    if (open === null || !bubble) return;
    bubble.style.setProperty('--tappable-shift', '0px');
    const rect = bubble.getBoundingClientRect();
    const viewport = document.documentElement.clientWidth;
    let shift = 0;
    if (rect.left < EDGE) shift = EDGE - rect.left;
    else if (rect.right > viewport - EDGE) shift = viewport - EDGE - rect.right;
    bubble.style.setProperty('--tappable-shift', `${Math.round(shift)}px`);
  }, [open]);

  const parts = text.split(WORD);

  return (
    // A tap on plain text (not a word) closes the bubble; word taps stop propagation below.
    <span ref={rootRef} className="tappable-text" onClick={() => setOpen(null)}>
      {parts.map((part, i) => {
        if (i % 2 === 0) return part;
        const translation = glossary ? lookupTranslation(glossary, part) : undefined;
        if (translation === undefined) return part;
        const isOpen = open === i;
        const onClick = (event: ReactMouseEvent<HTMLSpanElement>) => {
          // Never let the tap reach the enclosing option: it must not select or submit an answer.
          event.stopPropagation();
          setOpen(isOpen ? null : i);
        };
        const bubble = isOpen && (
          <span ref={bubbleRef} className="tappable-bubble" lang="ru">
            {translation}
          </span>
        );
        if (nested) {
          return (
            <span key={i} className="tappable-word" data-open={isOpen} onClick={onClick}>
              {part}
              {bubble}
            </span>
          );
        }
        return (
          <span
            key={i}
            role="button"
            tabIndex={0}
            className="tappable-word"
            aria-expanded={isOpen}
            data-open={isOpen}
            onClick={onClick}
            onKeyDown={(event: ReactKeyboardEvent<HTMLSpanElement>) => {
              if (event.key !== 'Enter' && event.key !== ' ') return;
              // Space would scroll the page, and the enclosing control must not get the key.
              event.preventDefault();
              event.stopPropagation();
              setOpen(isOpen ? null : i);
            }}
          >
            {part}
            {bubble}
          </span>
        );
      })}
    </span>
  );
}
