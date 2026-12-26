import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, type Flashcard } from '../api';
import { CARDS_COURSE, CardsSession } from '../components/practice';
import { XIcon } from '../components/mascot';
import { messageText, useI18n, type Lang, type Message } from '../i18n';
import { requestErrorMessage } from '../requestError';
import './flashcards.css';

// IT English flashcards (ADR 0006 point 5, /practice/cards). Full screen, no stats row or tab bar.
// The deck is loaded for the current language; the session remounts when the language changes.
export default function FlashcardsPage() {
  const { lang, t } = useI18n();
  const [loaded, setLoaded] = useState<{ lang: Lang; cards: Flashcard[] } | null>(null);
  const [error, setError] = useState<Message | null>(null);

  useEffect(() => {
    let cancelled = false;
    api
      .flashcards(lang, CARDS_COURSE)
      .then((cards) => {
        if (cancelled) return;
        setLoaded({ lang, cards });
        setError(null);
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(requestErrorMessage(e));
      });
    return () => {
      cancelled = true;
    };
  }, [lang]);

  const cards = loaded?.lang === lang ? loaded.cards : null;
  if (cards === null || error) {
    return (
      <section className="cards-screen">
        <header className="cards-top">
          <Link to="/practice" className="cards-close" aria-label={t('cards.close')}>
            <XIcon size={22} />
          </Link>
        </header>
        {error ? <p className="error">{messageText(t, error)}</p> : <p>{t('quiz.loading')}</p>}
      </section>
    );
  }

  return <CardsSession key={lang} cards={cards} />;
}
