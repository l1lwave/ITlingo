import { useEffect, useRef, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { api, type AnswerResult, type Question, type Session } from '../api';
import { useI18n } from '../i18n';

type Props = { session: Session };

export default function QuizPage({ session }: Props) {
  const { slug = '' } = useParams();
  const { lang, t } = useI18n();
  // The list is tagged with its topic so a different topic never shows the previous questions.
  const [loaded, setLoaded] = useState<{ slug: string; items: Question[] } | null>(null);
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [result, setResult] = useState<AnswerResult | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [done, setDone] = useState(false);
  // Topic and length of the list on screen; decides whether the position can be kept on reload.
  const shownRef = useRef<{ slug: string; count: number } | null>(null);

  const questions = loaded && loaded.slug === slug ? loaded.items : [];

  // Reloads on topic or language change. The old list stays visible until the new one arrives.
  useEffect(() => {
    let cancelled = false;
    api.questions(slug, lang)
      .then((next) => {
        if (cancelled) return;
        const shown = shownRef.current;
        const samePosition = shown !== null && shown.slug === slug && shown.count === next.length;
        shownRef.current = { slug, count: next.length };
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

  const current = questions[index];

  const submit = async () => {
    if (!current || selected === null) return;
    try {
      setResult(await api.answer(session.token, current.id, selected, lang));
    } catch (e) {
      setError(e instanceof Error ? e.message : t('quiz.submitError'));
    }
  };

  const next = () => {
    setResult(null);
    setSelected(null);
    if (index + 1 >= questions.length) {
      setDone(true);
    } else {
      setIndex(index + 1);
    }
  };

  if (error) return <p className="error">{error}</p>;
  if (!questions.length) return <p>{t('quiz.loading')}</p>;

  if (done) {
    return (
      <section className="card narrow lesson-done">
        <div className="lesson-done-icon" aria-hidden="true">🎉</div>
        <h1>{t('quiz.lessonComplete')}</h1>
        <Link to="/" className="btn-link">{t('quiz.backToTopics')}</Link>
      </section>
    );
  }

  return (
    <section className="quiz">
      <div className="quiz-header">
        <Link to="/" className="quiz-close" aria-label={t('quiz.closeLesson')}>✕</Link>
        <progress
          className="quiz-progress"
          max={questions.length}
          value={index + (result ? 1 : 0)}
          aria-label={t('quiz.progressLabel', { current: index + 1, total: questions.length })}
        />
      </div>
      <h2 className="quiz-prompt">{current.prompt}</h2>
      <ul className="options">
        {current.options.map((opt, i) => {
          const cls = [
            selected === i ? 'selected' : '',
            result && i === result.correctIndex ? 'correct' : '',
            result && selected === i && !result.correct ? 'wrong' : '',
          ].filter(Boolean).join(' ');
          return (
            <li key={i}>
              <button
                className={cls}
                disabled={!!result}
                aria-pressed={selected === i}
                onClick={() => setSelected(i)}
              >
                {opt}
              </button>
            </li>
          );
        })}
      </ul>

      <div className={`action-bar${result ? (result.correct ? ' is-correct' : ' is-wrong') : ''}`}>
        <div className="action-bar-inner">
          {result ? (
            <>
              <p className="feedback-title">
                {result.correct ? t('quiz.correct') : t('quiz.wrong')}
                {result.xpGained > 0 && ` ${t('quiz.xpGained', { xp: result.xpGained })}`}
              </p>
              <p className="feedback-text">{result.explanation}</p>
              <button className={result.correct ? '' : 'btn-danger'} onClick={next}>{t('quiz.continue')}</button>
            </>
          ) : (
            <button onClick={submit} disabled={selected === null}>{t('quiz.check')}</button>
          )}
        </div>
      </div>
    </section>
  );
}
