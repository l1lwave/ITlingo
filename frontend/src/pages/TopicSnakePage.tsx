import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, type Question } from '../api';
import { messageText, useI18n, type Message } from '../i18n';
import { requestErrorMessage } from '../requestError';
import { useCourse } from '../components/course';
import './path.css';

// Loaded questions and title of one request. title is null when the topic is not in the list.
type Loaded =
  | { key: string; ok: true; title: string | null; questions: Question[] }
  | { key: string; ok: false; message: Message };

// Number of zigzag positions; the offsets of each position are the path-cell--shift-N classes in
// path.css (same offsets as the topic path in TopicsPage, no inline styles).
const SHIFT_COUNT = 7;

// Topic screen before the lesson (F5): one node per question, in a zigzag. Each node opens the
// lesson from that question. No progress per question is known yet, so every node is neutral.
export default function TopicSnakePage() {
  const { slug = '' } = useParams();
  const { lang, t } = useI18n();
  const { status, course } = useCourse();
  // Same course scope as the topic path: the course's topics when courses are ready, all otherwise.
  // Nothing is requested while the courses are still loading.
  const scope = status === 'ready' ? course?.slug : undefined;
  const requestKey = status === 'loading' ? null : `${lang}:${scope ?? 'all'}:${slug}`;
  const [loaded, setLoaded] = useState<Loaded | null>(null);

  // A response for another language, course or topic is ignored (the key is compared on render).
  useEffect(() => {
    if (requestKey === null) return;
    let cancelled = false;
    Promise.all([api.topics(lang, scope), api.questions(slug, lang)])
      .then(([topics, questions]) => {
        if (cancelled) return;
        const topic = topics.find((item) => item.slug === slug);
        setLoaded({ key: requestKey, ok: true, title: topic?.title ?? null, questions });
      })
      .catch((e: unknown) => {
        if (!cancelled) setLoaded({ key: requestKey, ok: false, message: requestErrorMessage(e) });
      });
    return () => {
      cancelled = true;
    };
  }, [lang, scope, requestKey, slug]);

  const view = requestKey !== null && loaded?.key === requestKey ? loaded : null;
  const title = view?.ok && view.title ? view.title : null;

  return (
    <section className="path-page">
      <header className="snake-head">
        <Link className="snake-back" to="/">
          {t('topicSnake.back')}
        </Link>
        {title && <h1 className="snake-title">{title}</h1>}
        {view?.ok && view.title && (
          <p className="snake-count">{t('topicSnake.questions', { count: view.questions.length })}</p>
        )}
      </header>
      <SnakeBody view={view} slug={slug} />
    </section>
  );
}

type BodyProps = { view: Loaded | null; slug: string };

// Loading, error, empty and the zigzag itself.
function SnakeBody({ view, slug }: BodyProps) {
  const { t } = useI18n();

  if (view === null) return <p>{t('topicSnake.loading')}</p>;
  if (!view.ok) return <p className="error">{messageText(t, view.message)}</p>;
  if (view.title === null) return <p className="error">{t('topicSnake.notFound')}</p>;
  if (view.questions.length === 0) return <p>{t('topicSnake.empty')}</p>;

  return (
    <ol className="path-list">
      {view.questions.map((question, index) => (
        <li key={question.id} className="path-row">
          <div className={`path-cell path-cell--shift-${index % SHIFT_COUNT}`}>
            <Link
              className="path-node path-node-new"
              to={`/topics/${encodeURIComponent(slug)}/lesson?from=${index}`}
              aria-label={t('topicSnake.node', { n: index + 1 })}
            >
              <span className="snake-node-number" aria-hidden="true">
                {index + 1}
              </span>
            </Link>
          </div>
        </li>
      ))}
    </ol>
  );
}
