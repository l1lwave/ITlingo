import { useContext, useEffect, useLayoutEffect, useRef, useState } from 'react';
import { createPortal } from 'react-dom';
import { useNavigate } from 'react-router-dom';
import { useI18n } from '../../i18n';
import '../tappable-text.css';
import { TheoryGlossaryContext } from './theoryGlossary';
import { TheoryLinkContext, type TheoryLinkTarget } from './theoryLinkContext';

// Minimal gap between the bubble and the viewport edges, in px (same as TappableText).
const EDGE = 8;

// Places the bubble above its word (below it when there is no room above), centred on the word and
// inside the viewport. The bubble is fixed to the viewport, so it is measured from the word every time.
function placeBubble(word: HTMLElement, bubble: HTMLElement) {
  const rect = word.getBoundingClientRect();
  bubble.dataset.placement = 'above';
  bubble.style.setProperty('--bubble-x', `${rect.left + rect.width / 2}px`);
  bubble.style.setProperty('--bubble-y', `${rect.top}px`);
  bubble.style.setProperty('--tappable-shift', '0px');
  let box = bubble.getBoundingClientRect();
  if (box.top < EDGE) {
    bubble.dataset.placement = 'below';
    bubble.style.setProperty('--bubble-y', `${rect.bottom}px`);
    box = bubble.getBoundingClientRect();
  }
  const viewport = document.documentElement.clientWidth;
  let shift = 0;
  if (box.left < EDGE) shift = EDGE - box.left;
  else if (box.right > viewport - EDGE) shift = viewport - EDGE - box.right;
  bubble.style.setProperty('--tappable-shift', `${Math.round(shift)}px`);
}

// The bubble's action when the word is inside a link. Internal links navigate in the app; external
// links open in a new tab. Rendered as a button or an anchor inside the bubble, never inside the link.
function BubbleAction({ link, onDone }: { link: TheoryLinkTarget; onDone: () => void }) {
  const { t } = useI18n();
  const navigate = useNavigate();
  if (link.kind === 'external') {
    return (
      <a
        className="theory-bubble-action"
        href={link.href}
        target="_blank"
        rel="noopener"
        onClick={() => {
          // Closing now would remove the anchor before the browser follows it, so close a moment later.
          window.setTimeout(onDone, 0);
        }}
        onKeyDown={(event) => {
          // Browsers follow a link only on Enter; Space activates a button. Make Space do the same as Enter.
          if (event.key !== ' ') return;
          event.preventDefault();
          event.currentTarget.click();
        }}
      >
        {t('theory.openLink')}
      </a>
    );
  }
  return (
    <button
      type="button"
      className="theory-bubble-action"
      onClick={() => {
        onDone();
        navigate(link.to);
      }}
    >
      {t('theory.openLink')}
    </button>
  );
}

type Props = { text: string; glossaryKey: string };

// One English word of the theory text. Variant of TappableText for the theory glossary: the glossary
// comes from context, and only one word's bubble is open at a time (a tap elsewhere closes it).
// It reuses the tappable-word and tappable-bubble classes, so it looks the same as the quiz words.
// A tap never follows a link around the word; if the word is inside a link, the bubble offers "Open link".
// The bubble is rendered into document.body, so a table's horizontal scroll box never clips it.
// Without a translation the word is plain text.
export default function TheoryWord({ text, glossaryKey }: Props) {
  const glossary = useContext(TheoryGlossaryContext);
  const link = useContext(TheoryLinkContext);
  const translation = glossary?.get(glossaryKey);
  const [open, setOpen] = useState(false);
  const rootRef = useRef<HTMLSpanElement>(null);
  const bubbleRef = useRef<HTMLSpanElement>(null);
  // Set when a key press opens the bubble, so keyboard users can move on to its action.
  const focusAction = useRef(false);

  useEffect(() => {
    if (!open) return;
    const isInside = (target: EventTarget | null) =>
      target instanceof Node &&
      ((rootRef.current?.contains(target) ?? false) || (bubbleRef.current?.contains(target) ?? false));
    const onPointerDown = (event: PointerEvent) => {
      if (!isInside(event.target)) setOpen(false);
    };
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key !== 'Escape') return;
      setOpen(false);
      rootRef.current?.focus({ preventScroll: true });
    };
    document.addEventListener('pointerdown', onPointerDown);
    document.addEventListener('keydown', onKeyDown);
    return () => {
      document.removeEventListener('pointerdown', onPointerDown);
      document.removeEventListener('keydown', onKeyDown);
    };
  }, [open]);

  // Places the bubble before paint, and again whenever the page or a scroll box moves under it.
  useLayoutEffect(() => {
    const word = rootRef.current;
    const bubble = bubbleRef.current;
    if (!open || !word || !bubble) return;
    const update = () => placeBubble(word, bubble);
    update();
    if (focusAction.current) {
      focusAction.current = false;
      bubble.querySelector<HTMLElement>('.theory-bubble-action')?.focus();
    }
    window.addEventListener('scroll', update, { capture: true, passive: true });
    window.addEventListener('resize', update);
    return () => {
      window.removeEventListener('scroll', update, { capture: true });
      window.removeEventListener('resize', update);
    };
  }, [open]);

  // Closes the bubble and gives the focus back to the word, so keyboard users stay in the text.
  const closeBubble = () => {
    setOpen(false);
    rootRef.current?.focus({ preventScroll: true });
  };

  if (translation === undefined) return <>{text}</>;

  return (
    <span
      ref={rootRef}
      role="button"
      tabIndex={0}
      className="tappable-word"
      aria-expanded={open}
      data-open={open}
      onClick={(event) => {
        // Inside a link the tap must not follow it: the bubble (and its "Open link") is the action.
        event.preventDefault();
        event.stopPropagation();
        setOpen((value) => !value);
      }}
      onKeyDown={(event) => {
        // Keys from the bubble's action (portal, so they bubble through React) belong to the action.
        if (event.target !== event.currentTarget) return;
        if (event.key !== 'Enter' && event.key !== ' ') return;
        // Same as a click, and the surrounding link must not get the key. Space would scroll the page.
        event.preventDefault();
        event.stopPropagation();
        if (!open) focusAction.current = true;
        setOpen((value) => !value);
      }}
    >
      {text}
      {open &&
        createPortal(
          // Clicks inside the bubble stop here: they are not word clicks and must not reach the link.
          <span
            ref={bubbleRef}
            className="tappable-bubble theory-bubble"
            onClick={(event) => event.stopPropagation()}
          >
            <span lang="ru">{translation}</span>
            {link && <BubbleAction link={link} onDone={closeBubble} />}
          </span>,
          document.body,
        )}
    </span>
  );
}
