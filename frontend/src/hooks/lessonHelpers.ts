import { useEffect, useState } from 'react';
import { api, type Question, type QuestionType, type Topic } from '../api';
import type { LessonSummary } from '../components/lesson/LessonComplete';
import { useI18n, type Lang } from '../i18n';

// Exercise type of a question; null or missing means CHOICE (ADR 0007).
export function questionType(question: Question): QuestionType {
  return question.type ?? 'CHOICE';
}

// Lesson summary (ADR 0004): XP sum, share of questions right on the first check, and the time
// from the first question shown to the last answer.
export function buildSummary(
  questions: Question[],
  firstCheck: Map<number, boolean>,
  xp: number,
  startedAt: number | null,
  lastAnsweredAt: number | null,
): LessonSummary {
  const correctFirst = questions.filter((q) => firstCheck.get(q.id) === true).length;
  const start = startedAt ?? Date.now();
  const end = lastAnsweredAt ?? start;
  return {
    xp,
    correctFirst,
    total: questions.length,
    accuracy: Math.round((correctFirst * 100) / questions.length),
    seconds: Math.round((end - start) / 1000),
  };
}

// Title of the topic for the completion screen. Until the topics of this language arrive, the
// slug is shown; a stale response for the previous language is ignored. A session without a topic
// (slug null, e.g. mistakes) fetches nothing and gets ''.
export function useTopicTitle(slug: string | null): string {
  const { lang } = useI18n();
  const [topics, setTopics] = useState<{ lang: Lang; items: Topic[] } | null>(null);

  const hasTopic = slug !== null;

  useEffect(() => {
    if (!hasTopic) return;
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
  }, [lang, hasTopic]);

  if (slug === null) return '';
  return topics?.lang === lang ? (topics.items.find((x) => x.slug === slug)?.title ?? slug) : slug;
}
