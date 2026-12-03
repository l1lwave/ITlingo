import { useState } from 'react';
import { Link } from 'react-router-dom';
import type { Flashcard } from '../../api';
import { useI18n } from '../../i18n';
import { Byte, XIcon } from '../mascot';
import FlashcardView from './FlashcardView';
import { loadKnownCards, saveKnownCards } from './cardProgress';

type Props = { cards: Flashcard[] };

// The queue holds the cards still to study, in learning order. "Know it" removes the head and
// records it as known; "Again" moves the head to the end. size is the session size for the progress bar.
type Deck = { queue: Flashcard[]; size: number; done: number };

function unknownDeck(cards: Flashcard[]): Deck {
  const known = new Set(loadKnownCards());
  const queue = cards.filter((card) => !known.has(card.slug));
  return { queue, size: queue.length, done: 0 };
}

// One study session over the loaded cards (ADR 0006 point 5). FlashcardsPage remounts it per language.
export default function CardsSession({ cards }: Props) {
  const { t } = useI18n();
  const [deck, setDeck] = useState<Deck>(() => unknownDeck(cards));
  // flipped: the back shows. revealed: the card was flipped at least once, which enables the answer buttons.
  const [flipped, setFlipped] = useState(false);
  const [revealed, setRevealed] = useState(false);
  const current = deck.queue[0];

  const resetCard = () => {
    setFlipped(false);
    setRevealed(false);
  };
  const flip = () => {
    setFlipped((value) => !value);
    setRevealed(true);
  };
  const know = () => {
    if (!current) return;
    saveKnownCards([...loadKnownCards().filter((slug) => slug !== current.slug), current.slug]);
    setDeck((d) => ({ ...d, queue: d.queue.slice(1), done: d.done + 1 }));
    resetCard();
  };
  const again = () => {
    setDeck((d) => ({ ...d, queue: [...d.queue.slice(1), ...d.queue.slice(0, 1)] }));
    resetCard();
  };
  const restart = () => {
    saveKnownCards([]);
    setDeck({ queue: cards.slice(), size: cards.length, done: 0 });
    resetCard();
  };

  return (
    <section className="cards-screen">
      <header className="cards-top">
        <Link to="/practice" className="cards-close" aria-label={t('cards.close')}>
          <XIcon size={22} />
        </Link>
        <progress className="cards-bar" max={deck.size} value={deck.done} aria-hidden="true" />
      </header>

      {current ? (
        <div className="cards-body">
          <h1 className="sr-only">{t('practice.cardsTitle')}</h1>
          <FlashcardView key={current.slug} card={current} flipped={flipped} onFlip={flip} />
          <div className="cards-actions">
            <button type="button" className="btn btn-ghost" disabled={!revealed} onClick={again}>
              {t('cards.again')}
            </button>
            <button type="button" className="btn btn-teal" disabled={!revealed} onClick={know}>
              {t('cards.know')}
            </button>
          </div>
        </div>
      ) : (
        <div className="cards-done">
          <Byte mood="joy" size={140} animated />
          <h1 className="cards-done-title">{t('cards.doneTitle')}</h1>
          <div className="cards-done-actions">
            <button type="button" className="btn btn-teal" onClick={restart}>
              {t('cards.restart')}
            </button>
            <Link to="/practice" className="btn btn-ghost">
              {t('cards.back')}
            </Link>
          </div>
        </div>
      )}
    </section>
  );
}
