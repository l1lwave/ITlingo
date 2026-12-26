import type { RefObject } from 'react';
import type { AnswerResult } from '../../api';
import { useI18n } from '../../i18n';
import { CheckIcon, XIcon } from '../mascot';

type Props = {
  result: AnswerResult | null;
  // Text of the correct option, shown in the wrong-answer panel.
  correctText: string;
  // The answer as text of a TRANSLATE, TRANSCRIBE or WORD_BANK question (its result has a score);
  // ignored otherwise.
  answerText?: string;
  // MATCH: the score is the percent of right pairs; there is no text answer and no expected text.
  pairsAnswer?: boolean;
  canCheck: boolean;
  // True while the answer request is in flight: the check button is locked.
  submitting: boolean;
  // Why the last answer was not sent, shown above the check button; null when there is nothing to show.
  submitError: string | null;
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
  pairsAnswer = false,
  canCheck,
  submitting,
  submitError,
  onCheck,
  onContinue,
  buttonRef,
}: Props) {
  const { t } = useI18n();
  // Text results (TRANSLATE, TRANSCRIBE, WORD_BANK) carry a score (ADR 0007, ADR 0008); CHOICE and LISTEN
  // results do not. MATCH results carry a score too but are shown separately.
  const pairsGraded = pairsAnswer && result !== null && result.score != null;
  const graded = !pairsGraded && result !== null && result.score != null;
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
            {pairsGraded ? (
              <p className="exercise-score">{t('exercise.matchPercent', { score: result.score ?? 0 })}</p>
            ) : graded ? (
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
              !result.correct && !pairsAnswer && <p className="quiz-correct-answer">{t('quiz.correctAnswer', { answer: correctText })}</p>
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
      {!result && submitError && (
        <p className="error quiz-submit-error" role="alert">
          {submitError}
        </p>
      )}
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
