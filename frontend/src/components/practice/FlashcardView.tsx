import type { Flashcard } from '../../api';
import { useI18n } from '../../i18n';

type Props = {
  card: Flashcard;
  // True while the back side shows.
  flipped: boolean;
  onFlip: () => void;
};

// The flashcard is a toggle button (aria-pressed); Enter and Space flip it natively.
// The hidden side is removed with display in flashcards.css, so it is not read by screen readers.
// The live region announces the back side after a flip.
export default function FlashcardView({ card, flipped, onFlip }: Props) {
  const { t } = useI18n();

  return (
    <div className="flashcard-wrap">
      <button
        type="button"
        className={flipped ? 'flashcard is-flipped' : 'flashcard'}
        aria-pressed={flipped}
        onClick={onFlip}
      >
        <span className="flashcard-face flashcard-front">
          <span className="flashcard-term">{card.term}</span>
          <span className="flashcard-hint">{t('cards.flipHint')}</span>
        </span>
        <span className="flashcard-face flashcard-back">
          <span className="flashcard-meaning">{card.meaning}</span>
          <span className="flashcard-example">“{card.example}”</span>
        </span>
      </button>
      <p className="sr-only" aria-live="polite">
        {flipped ? `${card.meaning}. “${card.example}”` : ''}
      </p>
    </div>
  );
}
