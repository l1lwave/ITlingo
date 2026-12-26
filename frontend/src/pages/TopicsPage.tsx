import { Fragment, useCallback, useEffect, useRef, useState, type CSSProperties } from 'react';
import { Link } from 'react-router-dom';
import { api, type Topic, type TopicProgress } from '../api';
import { messageText, useI18n, type Message, type Translate } from '../i18n';
import { requestErrorMessage } from '../requestError';
import { useCourse } from '../components/course';
import { Byte, CheckIcon, CodeIcon } from '../components/mascot';
import './path.css';

// id of the topic picker panel; the banner button points to it with aria-controls.
const PICKER_ID = 'path-picker';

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
export default function TopicsPage() {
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
  const [error, setError] = useState<Message | null>(null);

  // Topics depend on the language and the chosen course, progress on the signed-in user; a stale response
  // is ignored. Progress is joined only with the listed topics (buildPath), so other topics are hidden.
  useEffect(() => {
    if (requestKey === null) return;
    let cancelled = false;
    Promise.all([api.topics(lang, scope), api.progress()])
      .then(([topics, progress]) => {
        if (cancelled) return;
        setLoaded({ key: requestKey, nodes: buildPath(topics, progress) });
        setError(null);
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(requestErrorMessage(e));
      });
    return () => {
      cancelled = true;
    };
  }, [lang, scope, requestKey]);

  const currentIndex = nodes.findIndex((node) => node.state !== 'done');
  const current = currentIndex >= 0 ? nodes[currentIndex] : null;

  // The banner opens the topic picker; focus goes back to the banner when the picker closes.
  const [pickerOpen, setPickerOpen] = useState(false);
  const bannerRef = useRef<HTMLButtonElement>(null);
  const closePicker = useCallback(() => {
    setPickerOpen(false);
    bannerRef.current?.focus();
  }, []);

  return (
    <section className="path-page">
      <h1 className="sr-only">{t('topics.heading')}</h1>
      {error && <p className="error">{messageText(t, error)}</p>}
      {nodes.length > 0 && (
        <>
          {current ? (
            <>
              <button
                ref={bannerRef}
                type="button"
                className="path-banner"
                aria-expanded={pickerOpen}
                aria-controls={PICKER_ID}
                onClick={() => setPickerOpen((open) => !open)}
              >
                <span className="path-banner-kicker">
                  {t('path.kicker', { n: currentIndex + 1, correct: current.correct, total: current.total })}
                </span>
                <span className="path-banner-title">{current.title}</span>
              </button>
              <PathPicker
                nodes={nodes}
                currentIndex={currentIndex}
                open={pickerOpen}
                onClose={closePicker}
              />
            </>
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

type PickerProps = {
  nodes: PathNode[];
  currentIndex: number;
  open: boolean;
  onClose: () => void;
};

// Panel with every topic of the course in path order. Rows are plain links; the panel stays in the
// DOM when closed (hidden) so the banner's aria-controls always points to it.
function PathPicker({ nodes, currentIndex, open, onClose }: PickerProps) {
  const { t } = useI18n();

  // Escape closes the panel while it is open.
  useEffect(() => {
    if (!open) return;
    function onKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') onClose();
    }
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [open, onClose]);

  return (
    <div id={PICKER_ID} className="path-picker" hidden={!open}>
      <div className="path-picker-head">
        <h2 className="path-picker-heading">{t('path.pickerTitle')}</h2>
        <button type="button" className="path-picker-close" onClick={onClose}>
          {t('path.pickerClose')}
        </button>
      </div>
      <ol className="path-picker-list">
        {nodes.map((node, index) => {
          const isCurrent = index === currentIndex;
          return (
            <li key={node.slug}>
              <Link
                className={`path-picker-item${isCurrent ? ' path-picker-item--current' : ''}`}
                to={`/topics/${encodeURIComponent(node.slug)}`}
                aria-label={nodeLabel(t, node)}
                aria-current={isCurrent ? 'true' : undefined}
              >
                <span className="path-picker-title-text">{node.title}</span>
                {node.total > 0 && (
                  <span className={`path-picker-progress path-picker-progress-${node.state}`}>
                    {node.correct}/{node.total}
                  </span>
                )}
              </Link>
            </li>
          );
        })}
      </ol>
    </div>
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
