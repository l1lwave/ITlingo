import { Fragment, useEffect, useState, type CSSProperties } from 'react';
import { Link } from 'react-router-dom';
import { api, type Session, type Topic, type TopicProgress } from '../api';
import { useI18n, type Translate } from '../i18n';
import { useCourse } from '../components/course';
import { Byte, CheckIcon, CodeIcon } from '../components/mascot';
import './path.css';

type Props = { session: Session };

type NodeState = 'done' | 'started' | 'new';

// The ten English themes; their lesson slugs look like en-<theme>-NN (NN = 01..10).
const THEMES = [
  'memory',
  'hardware',
  'software',
  'network',
  'dev',
  'cloud',
  'security',
  'database',
  'mobile',
  'support',
] as const;
type Theme = (typeof THEMES)[number];

type PathNode = {
  slug: string;
  title: string;
  state: NodeState;
  correct: number;
  total: number;
  theme: Theme | null;
};

// Horizontal offsets (px) from the centre line, cycled along the path; all fit a 360 px screen.
// Offsets are indexed by lesson only: theme dividers are not nodes and do not move the zigzag.
const OFFSETS = [0, 56, 80, 40, -40, -72, -40];

// Theme of an English lesson slug, or null for other topics (e.g. en-basics) and other courses.
function themeOf(slug: string): Theme | null {
  const code = /^en-([a-z]+)-\d{2}$/.exec(slug)?.[1];
  return THEMES.find((theme) => theme === code) ?? null;
}

// done: every question answered correctly at least once; started: some but not all; new otherwise.
function nodeState(correct: number, total: number): NodeState {
  if (total > 0 && correct === total) return 'done';
  if (correct > 0 && correct < total) return 'started';
  return 'new';
}

// Joins topics (kept in API order) with progress by slug. A topic without progress counts as new.
function buildPath(topics: Topic[], progress: TopicProgress[]): PathNode[] {
  const bySlug = new Map(progress.map((item) => [item.slug, item]));
  return topics.map((topic) => {
    const item = bySlug.get(topic.slug);
    const correct = item?.correct ?? 0;
    const total = item?.total ?? 0;
    return {
      slug: topic.slug,
      title: topic.title,
      state: nodeState(correct, total),
      correct,
      total,
      theme: themeOf(topic.slug),
    };
  });
}

function nodeLabel(t: Translate, node: PathNode): string {
  if (node.state === 'done') return t('path.nodeDone', { title: node.title });
  if (node.state === 'started') {
    return t('path.nodeStarted', { title: node.title, correct: node.correct, total: node.total });
  }
  return t('path.nodeNew', { title: node.title });
}

// Topic path (mock screen 1): a banner for the current topic, then one round node per topic.
export default function TopicsPage({ session }: Props) {
  const { lang, t } = useI18n();
  const { status, course } = useCourse();
  // Course mode when courses are ready; all topics when they are unavailable (no course param);
  // nothing while the courses are still loading.
  const scope = status === 'ready' ? course?.slug : undefined;
  const requestKey = status === 'loading' ? null : `${lang}:${scope ?? 'all'}`;
  // Nodes are tagged with the language and scope they were loaded for, so a previous
  // course's path is never shown while the new one loads.
  const [loaded, setLoaded] = useState<{ key: string; nodes: PathNode[] } | null>(null);
  const nodes = requestKey !== null && loaded?.key === requestKey ? loaded.nodes : [];
  const [error, setError] = useState<string | null>(null);

  // Topics depend on the language and the chosen course, progress on the session; a stale response
  // is ignored. Progress is joined only with the listed topics (buildPath), so other topics are hidden.
  useEffect(() => {
    if (requestKey === null) return;
    let cancelled = false;
    Promise.all([api.topics(lang, scope), api.progress(session.token)])
      .then(([topics, progress]) => {
        if (cancelled) return;
        setLoaded({ key: requestKey, nodes: buildPath(topics, progress) });
        setError(null);
      })
      .catch((e: Error) => {
        if (!cancelled) setError(e.message);
      });
    return () => {
      cancelled = true;
    };
  }, [lang, scope, requestKey, session.token]);

  const currentIndex = nodes.findIndex((node) => node.state !== 'done');
  const current = currentIndex >= 0 ? nodes[currentIndex] : null;

  return (
    <section className="path-page">
      <h1 className="sr-only">{t('topics.heading')}</h1>
      {error && <p className="error">{error}</p>}
      {nodes.length > 0 && (
        <>
          {current ? (
            <Link className="path-banner" to={`/topics/${encodeURIComponent(current.slug)}`}>
              <span className="path-banner-kicker">
                {t('path.kicker', { n: currentIndex + 1, correct: current.correct, total: current.total })}
              </span>
              <span className="path-banner-title">{current.title}</span>
            </Link>
          ) : (
            <div className="path-banner">
              <span className="path-banner-kicker">{t('path.allDoneHint')}</span>
              <span className="path-banner-title">{t('path.allDone')}</span>
            </div>
          )}
          <ol className="path-list">
            {nodes.map((node, index) => (
              <Fragment key={node.slug}>
                {node.theme && node.theme !== nodes[index - 1]?.theme && <PathDivider theme={node.theme} />}
                <PathRow
                  node={node}
                  offset={OFFSETS[index % OFFSETS.length]}
                  isCurrent={index === currentIndex}
                />
              </Fragment>
            ))}
          </ol>
        </>
      )}
    </section>
  );
}

// Section label between groups of lessons: a rule on both sides of the theme name. It is a list
// item without a node index, so it does not change the zigzag.
function PathDivider({ theme }: { theme: Theme }) {
  const { t } = useI18n();
  return (
    <li className="path-divider" role="presentation">
      <span className="path-divider-label">{t(`path.theme.${theme}` as const)}</span>
    </li>
  );
}

type RowProps = { node: PathNode; offset: number; isCurrent: boolean };

// One row of the zigzag. The node sits in the middle column and is shifted by `left`
// (relative positioning, no transform); Byte takes the side opposite to the shift.
function PathRow({ node, offset, isCurrent }: RowProps) {
  const { t } = useI18n();
  const byteSide = offset > 0 ? 'left' : 'right';
  const percent = node.total > 0 ? Math.round((node.correct / node.total) * 100) : 0;
  const byte = isCurrent && (
    <Byte mood="wave" size={110} animated className={`path-byte path-byte-${byteSide}`} />
  );

  return (
    <li className="path-row">
      {byteSide === 'left' && byte}
      <div className="path-cell" style={{ '--offset': `${offset}px` } as CSSProperties}>
        {isCurrent && <span className="path-bubble" aria-hidden="true">{t('path.start')}</span>}
        <Link
          className={`path-node path-node-${node.state}${isCurrent ? ' path-node--current' : ''}`}
          to={`/topics/${encodeURIComponent(node.slug)}`}
          aria-label={nodeLabel(t, node)}
        >
          {isCurrent && (
            <span className="path-ring" style={{ '--pct': `${percent}%` } as CSSProperties} aria-hidden="true" />
          )}
          {node.state === 'done' ? <CheckIcon size={34} /> : <CodeIcon size={34} />}
        </Link>
      </div>
      {byteSide === 'right' && byte}
    </li>
  );
}
