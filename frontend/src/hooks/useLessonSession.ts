import { useEffect, useRef, useState, type RefObject } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, type AnswerResult, type Question } from '../api';
import type { LessonSummary } from '../components/lesson/LessonComplete';
import { useStats } from '../components/nav';
import { useI18n } from '../i18n';
import { buildSummary, useTopicTitle } from './lessonHelpers';

export type LessonSession = {
  questions: Question[];
  current: Question;
  index: number;
  selected: number | null;
  setSelected: (index: number) => void;
  result: AnswerResult | null;
  run: number; // correct answers in a row in this lesson (combo)
  submitting: boolean;
  error: string | null;
  loading: boolean; // no questions of this topic yet
  topicTitle: string;
  summary: LessonSummary | null; // set only when the lesson is finished
  streakShown: number | null; // set when the streak screen should be shown
  panelButton: RefObject<HTMLButtonElement | null>;
  check: () => Promise<void>;
  next: () => void;
  finish: () => Promise<void>;
  closeStreak: () => void;
};

// All state and logic of one lesson on the quiz page (T15 behaviour, ADR 0004 point 5).
export function useLessonSession(slug: string, token: string): LessonSession {
  const navigate = useNavigate();
  const { lang, t } = useI18n();
  const { stats, refreshStats } = useStats();
  const topicTitle = useTopicTitle(slug);
  // The list is tagged with its topic so a different topic never shows the previous questions.
  const [loaded, setLoaded] = useState<{ slug: string; items: Question[] } | null>(null);
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [result, setResult] = useState<AnswerResult | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [run, setRun] = useState(0);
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
  const pendingRefresh = useRef<Promise<void>>(Promise.resolve());
  const submittingRef = useRef(false);
  const finishingRef = useRef(false);
  // Bumped on every topic change: answers and finishes from the old lesson are dropped.
  const lessonRef = useRef(0);
  const mountedRef = useRef(false);
  const panelButton = useRef<HTMLButtonElement>(null);
  const streakNow = stats?.streakDays ?? null;

  const questions = loaded && loaded.slug === slug ? loaded.items : [];
  const current = questions[index];

  // False after unmount or after the topic changed: late responses must not touch the screen.
  const isCurrent = (generation: number) => mountedRef.current && generation === lessonRef.current;

  useEffect(() => {
    mountedRef.current = true;
    return () => {
      mountedRef.current = false;
    };
  }, []);

  // A different topic is a new lesson: drop the statistics, streak values and in-flight answers
  // of the old one. Declared before the other effects so they see the reset.
  useEffect(() => {
    lessonRef.current += 1;
    submittingRef.current = false;
    finishingRef.current = false;
    startedAt.current = null;
    lastAnsweredAt.current = null;
    firstCheck.current = new Map();
    xpTotal.current = 0;
    startStreak.current = null;
    afterStreak.current = null;
    pendingRefresh.current = Promise.resolve();
  }, [slug]);

  // Streak at the start of the lesson: the first stats seen before any answer.
  useEffect(() => {
    if (startStreak.current === null && firstCheck.current.size === 0 && streakNow !== null) {
      startStreak.current = streakNow;
    }
  }, [streakNow, slug]);

  // Reloads on topic or language change. The old list stays visible until the new one arrives.
  useEffect(() => {
    let cancelled = false;
    api.questions(slug, lang)
      .then((next) => {
        if (cancelled) return;
        const shown = shownRef.current;
        const topicChanged = shown === null || shown.slug !== slug;
        const samePosition = !topicChanged && shown.count === next.length;
        shownRef.current = { slug, count: next.length };
        if (startedAt.current === null) startedAt.current = Date.now(); // the first question is shown now
        setLoaded({ slug, items: next });
        setError(null);
        // Clearing the result makes the user re-check the answer in the new language.
        setResult(null);
        // A new topic starts a new lesson. Only a topic change resets the combo and the completion
        // state; a language switch keeps them (the question list is hidden until it loads anyway).
        if (topicChanged) {
          setRun(0);
          setSummary(null);
          setStreakShown(null);
          setSubmitting(false);
        }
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

  const check = async () => {
    if (!current || selected === null || submittingRef.current) return;
    const generation = lessonRef.current;
    submittingRef.current = true;
    setSubmitting(true);
    try {
      const answer = await api.answer(token, current.id, selected, lang);
      if (!isCurrent(generation)) return;
      // Only the first check of a question counts for the combo and for accuracy; a re-check
      // after a language switch changes neither.
      if (!firstCheck.current.has(current.id)) {
        firstCheck.current.set(current.id, answer.correct);
        setRun((r) => (answer.correct ? r + 1 : 0));
      }
      setResult(answer);
      xpTotal.current += answer.xpGained;
      lastAnsweredAt.current = Date.now();
      // refreshStats() never rejects; finish() awaits this promise before it decides on the streak screen.
      pendingRefresh.current = refreshStats().then((fresh) => {
        if (fresh && isCurrent(generation)) afterStreak.current = fresh.streakDays;
      });
    } catch (e) {
      if (isCurrent(generation)) setError(e instanceof Error ? e.message : t('quiz.submitError'));
    } finally {
      if (isCurrent(generation)) {
        submittingRef.current = false;
        setSubmitting(false);
      }
    }
  };

  const next = () => {
    setResult(null);
    setSelected(null);
    if (index + 1 < questions.length) {
      setIndex(index + 1);
      return;
    }
    setSummary(buildSummary(questions, firstCheck.current, xpTotal.current, startedAt.current, lastAnsweredAt.current));
    setDone(true);
  };

  // The streak screen appears only when this lesson raised the streak; otherwise back to the path.
  // Waits for the last refresh; if it failed, the streak from the shared stats is used.
  const finish = async () => {
    if (finishingRef.current) return;
    const generation = lessonRef.current;
    finishingRef.current = true;
    await pendingRefresh.current;
    if (!isCurrent(generation)) return;
    finishingRef.current = false;
    const before = startStreak.current;
    const after = afterStreak.current ?? streakNow;
    if (before !== null && after !== null && after > before) setStreakShown(after);
    else navigate('/');
  };

  const closeStreak = () => navigate('/');

  return {
    questions, current, index, selected, setSelected, result, run, submitting, error,
    loading: !questions.length, topicTitle, summary: done ? summary : null, streakShown,
    panelButton, check, next, finish, closeStreak,
  };
}
