import type { RefObject } from 'react';
import type { AnswerResult } from '../../api';
import { useI18n } from '../../i18n';
import { CheckIcon, XIcon } from '../mascot';

type Props = {
  result: AnswerResult | null;
  // Text of the correct option, shown in the wrong-answer panel.
  correctText: string;
  // The typed answer of a TRANSLATE question (its result has a score); ignored otherwise.
  answerText?: string;
  canCheck: boolean;
  // True while the answer request is in flight: the check button is locked.
  submitting: boolean;
  onCheck: () => void;
  onContinue: () => void;
  // Focus moves here after checking (set by QuizPage).
  buttonRef: RefObject<HTMLButtonElement | null>;
};

// Bottom area of the quiz: the check button, then the green or red result panel.
// The panel is always rendered and announced politely when its content changes.
export default function QuizResultPanel({
  result,
  correctText,
  answerText = '',
  canCheck,
  submitting,
  onCheck,
  onContinue,
  buttonRef,
}: Props) {
  const { t } = useI18n();
  // TRANSLATE results carry a score (ADR 0007); CHOICE and LISTEN results do not.
  const graded = result !== null && result.score != null;
  const expected = result?.expected ?? '';
  // A passing answer that is not an exact match still shows the reference translation.
  // Article-only slip (E4): shown for passed TRANSLATE answers only.
  const showArticleHint = graded && result.correct && result.articleOnly;
  const showExpected = graded && expected !== '' && (!result.correct || (result.score ?? 0) < 100);

  return (
    <footer className="quiz-footer">
      <div
        className={result ? `quiz-panel ${result.correct ? 'is-correct' : 'is-wrong'}` : 'quiz-panel'}
        aria-live="polite"
      >
        {result && (
          <>
            <p className="quiz-verdict">
              {result.correct ? <CheckIcon size={24} /> : <XIcon size={24} />}
              <span>{result.correct ? t('quiz.correct') : t('quiz.wrong')}</span>
              {result.correct && result.xpGained > 0 && (
                <span className="quiz-xp">{t('quiz.xpGained', { xp: result.xpGained })}</span>
              )}
            </p>
            {graded ? (
              <>
                <p className="exercise-score">{t('exercise.score', { score: result.score ?? 0 })}</p>
                {showArticleHint && <p className="exercise-article-hint">{t('exercise.articleHint')}</p>}
                <dl className="exercise-answers">
                  {!result.correct && (
                    <>
                      <dt>{t('exercise.yourAnswer')}</dt>
                      <dd>{answerText}</dd>
                    </>
                  )}
                  {showExpected && (
                    <>
                      <dt>{t('exercise.expected')}</dt>
                      <dd>{expected}</dd>
                    </>
                  )}
                </dl>
              </>
            ) : (
              !result.correct && <p className="quiz-correct-answer">{t('quiz.correctAnswer', { answer: correctText })}</p>
            )}
            {result.explanation && <p className="quiz-explanation">{result.explanation}</p>}
            <button
              ref={buttonRef}
              type="button"
              className={result.correct ? 'btn btn-teal' : 'btn btn-red'}
              onClick={onContinue}
            >
              {result.correct ? t('quiz.continue') : t('quiz.gotIt')}
            </button>
          </>
        )}
      </div>
      {!result && (
        <button
          type="button"
          className="btn btn-teal"
          disabled={!canCheck || submitting}
          aria-busy={submitting}
          onClick={onCheck}
        >
          {t('quiz.check')}
        </button>
      )}
    </footer>
  );
}
