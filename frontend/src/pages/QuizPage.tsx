import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, type AnswerResult, type Question, type Session, type Topic } from '../api';
import { Byte, CheckIcon, FlameIcon, XIcon } from '../components/mascot';
import LessonComplete, { type LessonSummary } from '../components/lesson/LessonComplete';
import StreakScreen from '../components/lesson/StreakScreen';
import { useStats } from '../components/nav';
import { useI18n, type Lang } from '../i18n';
import './quiz.css';

type Props = { session: Session };

export default function QuizPage({ session }: Props) {
  const { slug = '' } = useParams();
  const navigate = useNavigate();
  const { lang, t } = useI18n();
  const { stats, refreshStats } = useStats();
  // The list is tagged with its topic so a different topic never shows the previous questions.
  const [loaded, setLoaded] = useState<{ slug: string; items: Question[] } | null>(null);
  const [topics, setTopics] = useState<{ lang: Lang; items: Topic[] } | null>(null);
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [result, setResult] = useState<AnswerResult | null>(null);
  const [run, setRun] = useState(0); // correct answers in a row in this lesson (combo)
  const [error, setError] = useState<string | null>(null);
  const [done, setDone] = useState(false);
  const [summary, setSummary] = useState<LessonSummary | null>(null);
  const [streakShown, setStreakShown] = useState<number | null>(null);
  // Topic and length of the list on screen; decides whether the position can be kept on reload.
  const shownRef = useRef<{ slug: string; count: number } | null>(null);
  // Lesson statistics (ADR 0004). Refs, not state: a mid-lesson language switch must not reset them.
  const startedAt = useRef<number | null>(null);
  const lastAnsweredAt = useRef<number | null>(null);
  const firstCheck = useRef(new Map<number, boolean>()); // question id -> correct on first check
  const xpTotal = useRef(0);
  // Streak before the first answer of this lesson, and the latest streak from refreshStats().
  const startStreak = useRef<number | null>(null);
  const afterStreak = useRef<number | null>(null);
  const panelButton = useRef<HTMLButtonElement>(null);
  const streakNow = stats?.streakDays ?? null;

  const questions = loaded && loaded.slug === slug ? loaded.items : [];
  const current = questions[index];
  // Until the topics of this language arrive, the completion screen shows the slug.
  const topicTitle = topics?.lang === lang ? (topics.items.find((x) => x.slug === slug)?.title ?? slug) : slug;

  // Streak at the start of the lesson: the first stats seen before any answer.
  useEffect(() => {
    if (startStreak.current === null && firstCheck.current.size === 0 && streakNow !== null) {
      startStreak.current = streakNow;
    }
  }, [streakNow]);

  // Topic titles for the completion screen; a stale response for the previous language is ignored.
  useEffect(() => {
    let cancelled = false;
    api.topics(lang)
      .then((items) => {
        if (!cancelled) setTopics({ lang, items });
      })
      .catch(() => {
        // The completion screen falls back to the topic slug.
      });
    return () => {
      cancelled = true;
    };
  }, [lang]);

  // Reloads on topic or language change. The old list stays visible until the new one arrives.
  useEffect(() => {
    let cancelled = false;
    api.questions(slug, lang)
      .then((next) => {
        if (cancelled) return;
        const shown = shownRef.current;
        const samePosition = shown !== null && shown.slug === slug && shown.count === next.length;
        shownRef.current = { slug, count: next.length };
        if (startedAt.current === null) startedAt.current = Date.now(); // the first question is shown now
        setLoaded({ slug, items: next });
        setError(null);
        // Clearing the result makes the user re-check the answer in the new language.
        setResult(null);
        if (!samePosition) {
          setIndex(0);
          setSelected(null);
          setDone(false);
        }
      })
      .catch((e: Error) => {
        if (!cancelled) setError(e.message);
      });
    return () => {
      cancelled = true;
    };
  }, [slug, lang]);

  // After checking, focus moves to the panel's button.
  useEffect(() => {
    if (result) panelButton.current?.focus();
  }, [result]);

  const submit = async () => {
    if (!current || selected === null) return;
    try {
      const answer = await api.answer(session.token, current.id, selected, lang);
      setResult(answer);
      setRun((r) => (answer.correct ? r + 1 : 0));
      if (!firstCheck.current.has(current.id)) firstCheck.current.set(current.id, answer.correct);
      xpTotal.current += answer.xpGained;
      lastAnsweredAt.current = Date.now();
      // refreshStats() resolves null on failure; the header then keeps its last numbers.
      const fresh = await refreshStats();
      if (fresh) afterStreak.current = fresh.streakDays;
    } catch (e) {
      setError(e instanceof Error ? e.message : t('quiz.submitError'));
    }
  };

  const next = () => {
    setResult(null);
    setSelected(null);
    if (index + 1 < questions.length) {
      setIndex(index + 1);
      return;
    }
    const correctFirst = questions.filter((q) => firstCheck.current.get(q.id) === true).length;
    const start = startedAt.current ?? Date.now();
    const end = lastAnsweredAt.current ?? start;
    setSummary({
      xp: xpTotal.current,
      accuracy: Math.round((correctFirst * 100) / questions.length),
      seconds: Math.round((end - start) / 1000),
    });
    setDone(true);
  };

  // The streak screen appears only when this lesson raised the streak; otherwise back to the path.
  const finish = () => {
    const before = startStreak.current;
    const after = afterStreak.current;
    if (before !== null && after !== null && after > before) setStreakShown(after);
    else navigate('/');
  };

  if (error) return <p className="error">{error}</p>;
  if (!questions.length) return <p>{t('quiz.loading')}</p>;

  if (done && summary) {
    return streakShown !== null ? (
      <StreakScreen streak={streakShown} onContinue={() => navigate('/')} />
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

      <ul className="quiz-options">
        {current.options.map((opt, i) => {
          const isCorrect = result !== null && i === result.correctIndex;
          const isWrong = result !== null && !result.correct && i === selected;
          const isSelected = result === null && i === selected;
          const classes = ['quiz-option', isSelected && 'is-selected', isCorrect && 'is-correct', isWrong && 'is-wrong']
            .filter(Boolean)
            .join(' ');
          // The mark repeats the colour state with a shape: check, cross or number.
          const mark = isCorrect ? <CheckIcon size={18} /> : isWrong ? <XIcon size={18} /> : i + 1;
          return (
            <li key={i}>
              <button
                type="button"
                className={classes}
                disabled={result !== null}
                aria-pressed={selected === i}
                onClick={() => setSelected(i)}
              >
                <span className="quiz-option-mark" aria-hidden="true">{mark}</span>
                <span className="quiz-option-text">{opt}</span>
              </button>
            </li>
          );
        })}
      </ul>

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
              {!result.correct && (
                <p className="quiz-correct-answer">
                  {t('quiz.correctAnswer', { answer: current.options[result.correctIndex] })}
                </p>
              )}
              {result.explanation && <p className="quiz-explanation">{result.explanation}</p>}
              <button ref={panelButton} type="button" className={result.correct ? 'btn btn-teal' : 'btn btn-red'} onClick={next}>
                {result.correct ? t('quiz.continue') : t('quiz.gotIt')}
              </button>
            </>
          )}
        </div>
        {!result && (
          <button type="button" className="btn btn-teal" disabled={selected === null} onClick={submit}>
            {t('quiz.check')}
          </button>
        )}
      </footer>
    </section>
  );
}
