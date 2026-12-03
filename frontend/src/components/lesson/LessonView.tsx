import { Link } from 'react-router-dom';
import { questionType } from '../../hooks/lessonHelpers';
import type { LessonSession } from '../../hooks/useLessonSession';
import { useI18n } from '../../i18n';
import ListenExercise from '../exercise/ListenExercise';
import TranslateExercise from '../exercise/TranslateExercise';
import { Byte, FlameIcon, XIcon } from '../mascot';
import LessonComplete from './LessonComplete';
import QuizOptions from './QuizOptions';
import QuizResultPanel from './QuizResultPanel';
import StreakScreen from './StreakScreen';
import '../../pages/quiz.css';

type Props = {
  lesson: LessonSession;
  // Target of the close ✕ link.
  closeTo: string;
  // English-for-IT options read as plain text; programming options keep the monospace font.
  plainText: boolean;
  // Overrides for the lesson complete screen (e.g. a mistakes session).
  completeTitle?: string;
  completeSubtitle?: string;
};

// Quiz screen of one lesson, whatever its question source (rendering only; the state and logic
// live in useLessonSession).
export default function LessonView({ lesson, closeTo, plainText, completeTitle, completeSubtitle }: Props) {
  const { t } = useI18n();
  const {
    questions, current, index, selected, setSelected, text, setText, canCheck, result, run, submitting, error,
    loading, topicTitle, summary, streakShown, panelButton, check, next, finish, closeStreak,
  } = lesson;

  if (error) return <p className="error">{error}</p>;
  if (loading) return <p>{t('quiz.loading')}</p>;

  if (summary) {
    return streakShown !== null ? (
      <StreakScreen streak={streakShown} onContinue={closeStreak} />
    ) : (
      <LessonComplete
        topic={topicTitle}
        summary={summary}
        onContinue={finish}
        title={completeTitle}
        subtitle={completeSubtitle}
      />
    );
  }

  const mood = result === null ? 'happy' : result.correct ? 'joy' : 'oops';
  const type = questionType(current);

  return (
    <section className="quiz-screen">
      <header className="quiz-top">
        <Link to={closeTo} className="quiz-close" aria-label={t('quiz.closeLesson')}>
          <XIcon size={22} />
        </Link>
        <progress
          className="quiz-bar"
          max={questions.length}
          value={index + (result ? 1 : 0)}
          aria-label={t('quiz.progressLabel', { current: index + 1, total: questions.length })}
        />
        {run >= 2 && (
          <span className="quiz-combo">
            <FlameIcon size={18} />
            <span aria-hidden="true">{run}</span>
            <span className="sr-only">{t('quiz.combo', { n: run })}</span>
          </span>
        )}
      </header>

      {type === 'TRANSLATE' ? (
        <TranslateExercise
          key={current.id}
          prompt={current.prompt}
          direction={current.direction ?? 'RU_EN'}
          text={text}
          readOnly={result !== null || submitting}
          mood={mood}
          onChange={setText}
          onSubmit={check}
        />
      ) : type === 'LISTEN' ? (
        // Keyed by question: moving on unmounts the player, which stops the speech.
        <ListenExercise
          key={current.id}
          prompt={current.prompt}
          audioText={current.audioText ?? ''}
          options={current.options}
          selected={selected}
          result={result}
          plainText={plainText}
          mood={mood}
          onSelect={setSelected}
        />
      ) : (
        <>
          <p className="quiz-label">{t('quiz.question')}</p>
          <div className="quiz-prompt-row">
            <Byte mood={mood} size={70} className="quiz-byte" />
            <h1 className="quiz-prompt">{current.prompt}</h1>
          </div>

          <QuizOptions
            options={current.options}
            selected={selected}
            result={result}
            plainText={plainText}
            onSelect={setSelected}
          />
        </>
      )}

      <QuizResultPanel
        result={result}
        correctText={result ? (current.options[result.correctIndex] ?? '') : ''}
        answerText={text.trim()}
        canCheck={canCheck}
        submitting={submitting}
        onCheck={check}
        onContinue={next}
        buttonRef={panelButton}
      />
    </section>
  );
}
