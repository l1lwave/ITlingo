import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { api, type AnswerResult, type Question, type Session } from '../api';

type Props = { session: Session };

export default function QuizPage({ session }: Props) {
  const { slug = '' } = useParams();
  const [questions, setQuestions] = useState<Question[]>([]);
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [result, setResult] = useState<AnswerResult | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [done, setDone] = useState(false);

  useEffect(() => {
    api.questions(slug).then(setQuestions).catch((e: Error) => setError(e.message));
  }, [slug]);

  const current = questions[index];

  const submit = async () => {
    if (!current || selected === null) return;
    try {
      setResult(await api.answer(session.token, current.id, selected));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Could not submit answer');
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
  if (!questions.length) return <p>Loading…</p>;

  if (done) {
    return (
      <section className="card narrow lesson-done">
        <div className="lesson-done-icon" aria-hidden="true">🎉</div>
        <h1>Lesson complete</h1>
        <Link to="/" className="btn-link">Back to topics</Link>
      </section>
    );
  }

  return (
    <section className="quiz">
      <div className="quiz-header">
        <Link to="/" className="quiz-close" aria-label="Close lesson">✕</Link>
        <progress
          className="quiz-progress"
          max={questions.length}
          value={index + (result ? 1 : 0)}
          aria-label={`Question ${index + 1} of ${questions.length}`}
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
                {result.correct ? 'Correct!' : 'Not quite.'}
                {result.xpGained > 0 && ` +${result.xpGained} XP`}
              </p>
              <p className="feedback-text">{result.explanation}</p>
              <button className={result.correct ? '' : 'btn-danger'} onClick={next}>Continue</button>
            </>
          ) : (
            <button onClick={submit} disabled={selected === null}>Check answer</button>
          )}
        </div>
      </div>
    </section>
  );
}
