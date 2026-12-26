import { useState } from 'react';
import type { AnswerResult, IndexPair } from '../../api';
import { useI18n } from '../../i18n';
import TappableText from '../TappableText';
import { Byte, type ByteMood } from '../mascot';
import './exercise.css';

type Side = 'left' | 'right';

type Props = {
  prompt: string;
  // Both sides as received (each shuffled by the backend, no pairing info).
  left: string[];
  right: string[];
  // Pairs made so far, in the order they were made; the pair number is the position + 1.
  pairs: IndexPair[];
  // True after checking (or while checking): pairs can no longer change.
  locked: boolean;
  // Null until the answer is checked; after a wrong check the paired items turn neutral.
  result: AnswerResult | null;
  plainText: boolean;
  mood: ByteMood;
  onChange: (pairs: IndexPair[]) => void;
};

// MATCH exercise (ADR 0008): tap an item on one side, then an item on the other side to pair them;
// tap a paired item to unpair it. The backend grades all pairs at once.
export default function MatchExercise({ prompt, left, right, pairs, locked, result, plainText, mood, onChange }: Props) {
  const { t } = useI18n();
  // The unpaired item picked first, waiting for its partner on the other side.
  const [active, setActive] = useState<{ side: Side; index: number } | null>(null);

  // Position of the pair that holds this item, or -1.
  const pairOf = (side: Side, index: number) => pairs.findIndex(([l, r]) => (side === 'left' ? l : r) === index);

  const tap = (side: Side, index: number) => {
    if (locked) return;
    const paired = pairOf(side, index);
    if (paired >= 0) {
      onChange(pairs.filter((_, i) => i !== paired));
      setActive(null);
      return;
    }
    if (active === null || active.side === side) {
      // First pick, or a different pick on the same side (tapping the same item again clears it).
      setActive(active !== null && active.index === index ? null : { side, index });
      return;
    }
    const pair: IndexPair = side === 'left' ? [index, active.index] : [active.index, index];
    onChange([...pairs, pair]);
    setActive(null);
  };

  // Both lists span the same rows of the parent grid (subgrid), so item i of each side lines up.
  const rows = Math.max(left.length, right.length, 1);
  // A wrong check does not say which pairs are wrong (ADR 0008), so all paired items go neutral.
  const unconfirmed = result !== null && !result.correct;

  const column = (side: Side, items: string[]) => (
    <ul className="exercise-match-col" style={{ gridRow: `span ${rows}` }}>
      {items.map((item, i) => {
        const paired = pairOf(side, i);
        const isActive = !locked && active !== null && active.side === side && active.index === i;
        const classes = [
          'exercise-match-item',
          plainText && 'is-text',
          paired >= 0 && 'is-paired',
          paired >= 0 && unconfirmed && 'is-unconfirmed',
          isActive && 'is-active',
        ]
          .filter(Boolean)
          .join(' ');
        return (
          <li key={i}>
            <button
              type="button"
              className={classes}
              disabled={locked}
              aria-pressed={isActive}
              onClick={() => tap(side, i)}
            >
              <span className="exercise-match-text">{item}</span>
              {paired >= 0 && (
                <>
                  <span className="exercise-match-num" aria-hidden="true">{paired + 1}</span>
                  <span className="sr-only">, {t('exercise.pairNumber', { n: paired + 1 })}</span>
                </>
              )}
            </button>
          </li>
        );
      })}
    </ul>
  );

  return (
    <>
      <p className="quiz-label">{t('quiz.question')}</p>
      <div className="quiz-prompt-row">
        <Byte mood={mood} size={70} className="quiz-byte" />
        <h1 className="quiz-prompt">
          <TappableText text={prompt} />
        </h1>
      </div>
      <p className="exercise-hint exercise-match-hint">{t('exercise.matchHint')}</p>

      <div className="exercise-match">
        {column('left', left)}
        {column('right', right)}
      </div>
    </>
  );
}
