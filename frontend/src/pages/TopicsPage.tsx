import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, type Session, type Stats, type Topic } from '../api';

type Props = { session: Session };

export default function TopicsPage({ session }: Props) {
  const [topics, setTopics] = useState<Topic[]>([]);
  const [stats, setStats] = useState<Stats | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.topics().then(setTopics).catch((e: Error) => setError(e.message));
    api.stats(session.token).then(setStats).catch((e: Error) => setError(e.message));
  }, [session.token]);

  return (
    <section>
      <div className="stats">
        <div className="stat" role="group" aria-label={`Streak: ${stats?.streakDays ?? '–'} days`}>
          🔥 {stats?.streakDays ?? '–'}
        </div>
        <div className="stat" role="group" aria-label={`Experience: ${stats?.xp ?? '–'} XP`}>
          ⭐ {stats?.xp ?? '–'} XP
        </div>
      </div>
      <h1>Choose a topic</h1>
      {error && <p className="error">{error}</p>}
      <div className="grid">
        {topics.map((t) => (
          <Link key={t.slug} to={`/topics/${t.slug}`} className="card topic">
            <div className="topic-text">
              <h2>{t.title}</h2>
              <p>{t.description}</p>
            </div>
            <span className="chevron" aria-hidden="true">›</span>
          </Link>
        ))}
      </div>
    </section>
  );
}
