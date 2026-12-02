import { useI18n } from '../../i18n';
import { Byte, BoltIcon, ClockIcon, TargetIcon } from '../mascot';
import './lesson.css';

// Client-side lesson statistics (ADR 0004). accuracy is a whole percent; seconds is the time
// from the first question shown to the last answer.
export type LessonSummary = { xp: number; accuracy: number; seconds: number };

type Props = {
  topic: string;
  summary: LessonSummary;
  onContinue: () => void;
};

// Confetti pieces are static; the CSS places and colours them by position (see lesson.css).
const CONFETTI = [0, 1, 2, 3, 4, 5, 6];

// m:ss, e.g. 134 seconds -> "2:14".
function formatTime(totalSeconds: number): string {
  const minutes = Math.floor(totalSeconds / 60);
  return `${minutes}:${String(totalSeconds % 60).padStart(2, '0')}`;
}

// Mock screen 4: the lesson is finished.
export default function LessonComplete({ topic, summary, onContinue }: Props) {
  const { t } = useI18n();

  return (
    <section className="lesson-complete">
      <div className="lesson-hero">
        <div className="lesson-confetti" aria-hidden="true">
          {CONFETTI.map((piece) => (
            <span key={piece} />
          ))}
        </div>
        <Byte mood="joy" size={200} animated className="lesson-byte" />
      </div>
      <h1 className="lesson-title">{t('complete.title')}</h1>
      <p className="lesson-subtitle">{t('complete.subtitle', { topic })}</p>

      <dl className="lesson-stats">
        <div className="lesson-stat is-gold">
          <dt>{t('complete.xp')}</dt>
          <dd>
            <BoltIcon size={18} />
            {summary.xp}
          </dd>
        </div>
        <div className="lesson-stat is-teal">
          <dt>{t('complete.accuracy')}</dt>
          <dd>
            <TargetIcon size={18} />
            {summary.accuracy}%
          </dd>
        </div>
        <div className="lesson-stat is-blue">
          <dt>{t('complete.time')}</dt>
          <dd>
            <ClockIcon size={18} />
            {formatTime(summary.seconds)}
          </dd>
        </div>
      </dl>

      <div className="lesson-footer">
        <button type="button" className="btn btn-teal" onClick={onContinue}>
          {t('complete.continue')}
        </button>
      </div>
    </section>
  );
}
