import { Link, useParams } from 'react-router-dom';
import type { Session } from '../api';
import { Byte, FlameIcon, XIcon } from '../components/mascot';
import LessonComplete from '../components/lesson/LessonComplete';
import QuizOptions from '../components/lesson/QuizOptions';
import QuizResultPanel from '../components/lesson/QuizResultPanel';
import StreakScreen from '../components/lesson/StreakScreen';
import { useCourse } from '../components/course';
import { useLessonSession } from '../hooks/useLessonSession';
import { useI18n } from '../i18n';
import './quiz.css';

type Props = { session: Session };

// Rendering only; the lesson state and logic live in useLessonSession.
export default function QuizPage({ session }: Props) {
  const { slug = '' } = useParams();
  const { t } = useI18n();
  const { course } = useCourse();
  // English-for-IT options read as plain text; programming options keep the monospace font.
  const plainText = course?.kind === 'LANGUAGE';
  const {
    questions, current, index, selected, setSelected, result, run, submitting, error,
    loading, topicTitle, summary, streakShown, panelButton, check, next, finish, closeStreak,
  } = useLessonSession(slug, session.token);

  if (error) return <p className="error">{error}</p>;
  if (loading) return <p>{t('quiz.loading')}</p>;

  if (summary) {
    return streakShown !== null ? (
      <StreakScreen streak={streakShown} onContinue={closeStreak} />
    ) : (
      <LessonComplete topic={topicTitle} summary={summary} onContinue={finish} />
    );
  }

  const mood = result === null ? 'happy' : result.correct ? 'joy' : 'oops';

  return (
    <section className="quiz-screen">
      <header className="quiz-top">
        <Link to="/" className="quiz-close" aria-label={t('quiz.closeLesson')}>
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

      <QuizResultPanel
        result={result}
        correctText={result ? current.options[result.correctIndex] : ''}
        canCheck={selected !== null}
        submitting={submitting}
        onCheck={check}
        onContinue={next}
        buttonRef={panelButton}
      />
    </section>
  );
}
