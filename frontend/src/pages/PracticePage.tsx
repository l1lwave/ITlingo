import { useEffect, useState } from 'react';
import { api } from '../api';
import { useCourse } from '../components/course';
import { CARDS_COURSE, PracticeCard, loadKnownCards } from '../components/practice';
import { Byte } from '../components/mascot';
import { messageText, useI18n, type Message } from '../i18n';
import { requestErrorMessage } from '../requestError';
import './practice.css';

// Counts for one language and course scope; key tells which request they belong to.
type Counts = { key: string; mistakes: number; cardSlugs: string[] };

// Practice tab (ADR 0006 point 1): the two activities with their counts. The mistakes count is for
// the current course; the known cards count is read from this device on each render.
export default function PracticePage() {
  const { lang, t } = useI18n();
  const { status, course } = useCourse();
  // Course mode when courses are ready; all topics when they are unavailable; nothing while loading.
  const scope = status === 'ready' ? course?.slug : undefined;
  const requestKey = status === 'loading' ? null : `${lang}:${scope ?? 'all'}`;
  const [loaded, setLoaded] = useState<Counts | null>(null);
  const [error, setError] = useState<Message | null>(null);

  // A stale response (another language or course) is ignored.
  useEffect(() => {
    if (requestKey === null) return;
    let cancelled = false;
    Promise.all([api.mistakes(lang, scope), api.flashcards(lang, CARDS_COURSE)])
      .then(([mistakes, cards]) => {
        if (cancelled) return;
        setLoaded({ key: requestKey, mistakes: mistakes.length, cardSlugs: cards.map((card) => card.slug) });
        setError(null);
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(requestErrorMessage(e));
      });
    return () => {
      cancelled = true;
    };
  }, [lang, scope, requestKey]);

  const counts = requestKey !== null && loaded?.key === requestKey ? loaded : null;
  const knownSlugs = new Set(loadKnownCards());
  const knownCount = counts ? counts.cardSlugs.filter((slug) => knownSlugs.has(slug)).length : 0;

  return (
    <section className="practice-page">
      <h1>{t('practice.title')}</h1>
      {error && <p className="error">{messageText(t, error)}</p>}
      <PracticeCard
        to="/practice/mistakes"
        tone="teal"
        title={t('practice.mistakesTitle')}
        subtitle={counts ? t('practice.mistakesCount', { n: counts.mistakes }) : ''}
        aside={<Byte mood="oops" size={64} className="practice-byte" />}
      />
      <PracticeCard
        to="/practice/cards"
        tone="blue"
        title={t('practice.cardsTitle')}
        subtitle={counts ? t('practice.cardsKnown', { known: knownCount, total: counts.cardSlugs.length }) : ''}
      />
    </section>
  );
}
