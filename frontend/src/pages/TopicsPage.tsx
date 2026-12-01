import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, type Session, type Stats, type Topic } from '../api';
import { useI18n } from '../i18n';

type Props = { session: Session };

export default function TopicsPage({ session }: Props) {
  const { lang, t } = useI18n();
  const [topics, setTopics] = useState<Topic[]>([]);
  const [stats, setStats] = useState<Stats | null>(null);
  const [error, setError] = useState<string | null>(null);

  // Topics depend on the language; a stale response for the previous language is ignored.
  useEffect(() => {
    let cancelled = false;
    api.topics(lang)
      .then((next) => {
        if (!cancelled) setTopics(next);
      })
      .catch((e: Error) => {
        if (!cancelled) setError(e.message);
      });
    return () => {
      cancelled = true;
    };
  }, [lang]);

  useEffect(() => {
    api.stats(session.token).then(setStats).catch((e: Error) => setError(e.message));
  }, [session.token]);

  return (
    <section>
      <div className="stats">
        <div
          className="stat"
          role="group"
          aria-label={t('topics.streakLabel', { days: stats?.streakDays ?? '–' })}
        >
          🔥 {stats?.streakDays ?? '–'}
        </div>
        <div
          className="stat"
          role="group"
          aria-label={t('topics.xpLabel', { xp: stats?.xp ?? '–' })}
        >
          ⭐ {stats?.xp ?? '–'} XP
        </div>
      </div>
      <h1>{t('topics.heading')}</h1>
      {error && <p className="error">{error}</p>}
      <div className="grid">
        {topics.map((topic) => (
          <Link key={topic.slug} to={`/topics/${encodeURIComponent(topic.slug)}`} className="card topic">
            <div className="topic-text">
              <h2>{topic.title}</h2>
              <p>{topic.description}</p>
            </div>
            <span className="chevron" aria-hidden="true">›</span>
          </Link>
        ))}
      </div>
    </section>
  );
}
