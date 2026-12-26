import { useEffect, useRef, useState, type RefObject } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, type AnswerResult, type IndexPair, type Question } from '../api';
import type { LessonSummary } from '../components/lesson/LessonComplete';
import { useStats } from '../components/nav';
import { useI18n, type Message } from '../i18n';
import { requestErrorMessage, submitErrorMessage } from '../requestError';
import { buildSummary, questionType, useTopicTitle } from './lessonHelpers';

// Where the questions of a session come from (ADR 0006 point 3): one topic, or the user's
// mistakes (in one course, or in all topics when course is not given).
export type LessonSource = { kind: 'topic'; slug: string } | { kind: 'mistakes'; course?: string };

export type LessonSession = {
  questions: Question[];
  current: Question;
  index: number;
  selected: number | null;
  setSelected: (index: number) => void;
  text: string; // typed answer of a TRANSLATE or TRANSCRIBE question
  setText: (text: string) => void;
  placed: number[]; // WORD_BANK: indexes into current.bank of the placed tiles, in answer order
  setPlaced: (placed: number[]) => void;
  pairs: IndexPair[]; // MATCH: [left, right] index pairs in the order they were made
  setPairs: (pairs: IndexPair[]) => void;
  // An option is picked (CHOICE, LISTEN), the text is not blank (TRANSLATE, TRANSCRIBE), at least one
  // tile is placed (WORD_BANK), or every left item is paired (MATCH).
  canCheck: boolean;
  // The answer as text for the result panel: the typed text, or the joined tiles of a WORD_BANK question.
  answerText: string;
  result: AnswerResult | null;
  run: number; // correct answers in a row in this lesson (combo)
  submitting: boolean;
  error: Message | null; // the questions could not be loaded
  submitError: Message | null; // the last answer was not sent; the question and the answer stay for another try
  loading: boolean; // no questions of this source yet
  empty: boolean; // mistakes source only: the fetched list is empty (a topic session never sets it)
  topicTitle: string;
  summary: LessonSummary | null; // set only when the lesson is finished
  streakShown: number | null; // set when the streak screen should be shown
  panelButton: RefObject<HTMLButtonElement | null>;
  check: () => Promise<void>;
  next: () => void;
  finish: () => Promise<void>;
  closeStreak: () => void;
};

// Identity of a source: a different key is a new lesson. Topic and mistakes keys never collide.
function sourceKey(source: LessonSource): string {
  return source.kind === 'topic' ? `topic:${source.slug}` : `mistakes:${source.course ?? ''}`;
}

// Same ids in the same order: a language switch may then swap in the new texts.
function sameIds(a: number[], b: Question[]): boolean {
  return a.length === b.length && a.every((id, i) => id === b[i].id);
}

// All state and logic of one lesson on the quiz page (T15 behaviour, ADR 0004 point 5), for a
// topic or for the mistakes list (ADR 0006 point 3). startIndex (0-based) is the question a topic
// lesson opens on; it is clamped to the list and only used when the questions first load.
export function useLessonSession(source: LessonSource, startIndex = 0): LessonSession {
  const navigate = useNavigate();
  const { lang } = useI18n();
  const { stats, refreshStats } = useStats();
  // Primitives, so effects depend on the source identity, not on the object passed by the caller.
  const kind = source.kind;
  const slug = source.kind === 'topic' ? source.slug : null;
  const course = source.kind === 'mistakes' ? source.course : undefined;
  const key = sourceKey(source);
  const exitTo = kind === 'topic' ? '/' : '/practice';
  const topicTitle = useTopicTitle(slug);
  // The list is tagged with its source so a different source never shows the previous questions.
  const [loaded, setLoaded] = useState<{ key: string; items: Question[] } | null>(null);
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [text, setText] = useState('');
  const [placed, setPlaced] = useState<number[]>([]);
  const [pairs, setPairs] = useState<IndexPair[]>([]);
  const [result, setResult] = useState<AnswerResult | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [run, setRun] = useState(0);
  const [error, setError] = useState<Message | null>(null);
  const [submitError, setSubmitError] = useState<Message | null>(null);
  const [done, setDone] = useState(false);
  const [summary, setSummary] = useState<LessonSummary | null>(null);
  const [streakShown, setStreakShown] = useState<number | null>(null);
  // Source, length and ids of the list on screen; decides whether the position can be kept on reload.
  const shownRef = useRef<{ key: string; count: number; ids: number[] } | null>(null);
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
  // Bumped on every source change: answers and finishes from the old lesson are dropped.
  const lessonRef = useRef(0);
  const mountedRef = useRef(false);
  const panelButton = useRef<HTMLButtonElement>(null);
  // Read when the topic questions load (async), so the latest startIndex is kept in a ref.
  const startRef = useRef(startIndex);
  const streakNow = stats?.streakDays ?? null;

  const questions = loaded && loaded.key === key ? loaded.items : [];
  const current = questions[index];
  const type = current !== undefined ? questionType(current) : 'CHOICE';
  const bank = current?.bank ?? [];
  const leftCount = current?.left?.length ?? 0;
  // Tiles joined with single spaces, as the backend expects (ADR 0008); out-of-range indexes are dropped.
  const bankText = placed.filter((i) => i >= 0 && i < bank.length).map((i) => bank[i]).join(' ');
  const canCheck =
    type === 'TRANSLATE' || type === 'TRANSCRIBE'
      ? text.trim() !== ''
      : type === 'WORD_BANK'
        ? bankText.trim() !== ''
        : type === 'MATCH'
          ? leftCount > 0 && pairs.length === leftCount
          : selected !== null;

  // False after unmount or after the source changed: late responses must not touch the screen.
  const isCurrent = (generation: number) => mountedRef.current && generation === lessonRef.current;

  useEffect(() => {
    mountedRef.current = true;
    return () => {
      mountedRef.current = false;
    };
  }, []);

  // A different source is a new lesson: drop the statistics, streak values and in-flight answers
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
  }, [key]);

  // Streak at the start of the lesson: the first stats seen before any answer.
  useEffect(() => {
    if (startStreak.current === null && firstCheck.current.size === 0 && streakNow !== null) {
      startStreak.current = streakNow;
    }
  }, [streakNow, key]);

  useEffect(() => {
    startRef.current = startIndex;
  }, [startIndex]);

  // Topic source: reloads on topic or language change. The old list stays visible until the new one arrives.
  useEffect(() => {
    if (slug === null) return;
    let cancelled = false;
    const effectKey = sourceKey({ kind: 'topic', slug });
    api.questions(slug, lang)
      .then((next) => {
        if (cancelled) return;
        const shown = shownRef.current;
        const topicChanged = shown === null || shown.key !== effectKey;
        const samePosition = !topicChanged && shown.count === next.length;
        shownRef.current = { key: effectKey, count: next.length, ids: next.map((q) => q.id) };
        if (startedAt.current === null) startedAt.current = Date.now(); // the first question is shown now
        setLoaded({ key: effectKey, items: next });
        setError(null);
        setSubmitError(null);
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
          // Opens on the requested question, never past the last one (an empty list gives 0).
          setIndex(Math.max(0, Math.min(startRef.current, next.length - 1)));
          setSelected(null);
          setText('');
          setPlaced([]);
          setPairs([]);
          setDone(false);
        }
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(requestErrorMessage(e));
      });
    return () => {
      cancelled = true;
    };
  }, [slug, lang]);

  // Mistakes source (ADR 0006 point 3): the list is fetched when the session starts and stays fixed,
  // so a question answered correctly is not removed mid-session. A language switch re-fetches; the
  // new texts are used only if the same ids come back in the same order, otherwise the current list
  // stays as it is (e.g. after some mistakes were fixed in this session).
  useEffect(() => {
    if (kind !== 'mistakes') return;
    let cancelled = false;
    const effectKey = sourceKey({ kind: 'mistakes', course });
    api.mistakes(lang, course)
      .then((next) => {
        if (cancelled) return;
        const shown = shownRef.current;
        setError(null);
        setSubmitError(null);
        if (shown !== null && shown.key === effectKey) {
          // Language switch: like a topic with the same position, swap texts and clear the result.
          if (sameIds(shown.ids, next)) {
            setLoaded({ key: effectKey, items: next });
            setResult(null);
          }
          return;
        }
        // A new session: same resets as a topic change.
        shownRef.current = { key: effectKey, count: next.length, ids: next.map((q) => q.id) };
        if (startedAt.current === null) startedAt.current = Date.now(); // the first question is shown now
        setLoaded({ key: effectKey, items: next });
        setResult(null);
        setRun(0);
        setSummary(null);
        setStreakShown(null);
        setSubmitting(false);
        setIndex(0);
        setSelected(null);
        setText('');
        setPlaced([]);
        setPairs([]);
        setDone(false);
      })
      .catch((e: unknown) => {
        if (!cancelled) setError(requestErrorMessage(e));
      });
    return () => {
      cancelled = true;
    };
  }, [kind, course, lang]);

  // After checking, focus moves to the panel's button.
  useEffect(() => {
    if (result) panelButton.current?.focus();
  }, [result]);

  const check = async () => {
    if (!current || !canCheck || submittingRef.current) return;
    const generation = lessonRef.current;
    submittingRef.current = true;
    setSubmitting(true);
    setSubmitError(null);
    try {
      // canCheck guarantees a non-blank text (TRANSLATE, TRANSCRIBE), placed tiles (WORD_BANK), a pair
      // for every left item (MATCH) or a picked option (CHOICE, LISTEN).
      const answer =
        type === 'MATCH'
          ? await api.answerPairs(current.id, pairs, lang)
          : type === 'WORD_BANK'
            ? await api.answerText(current.id, bankText, lang)
            : type === 'TRANSLATE' || type === 'TRANSCRIBE' || selected === null
              ? await api.answerText(current.id, text.trim(), lang)
              : await api.answer(current.id, selected, lang);
      if (!isCurrent(generation)) return;
      // Only the first check of a question counts for the combo and for accuracy; a re-check
      // after a language switch changes neither.
      if (!firstCheck.current.has(current.id)) {
        firstCheck.current.set(current.id, answer.correct);
        setRun((r) => (answer.correct ? r + 1 : 0));
      }
      // The result keeps articleOnly (normalized to a boolean by the API layer) for the result panel.
      setResult(answer);
      xpTotal.current += answer.xpGained;
      lastAnsweredAt.current = Date.now();
      // refreshStats() never rejects; finish() awaits this promise before it decides on the streak screen.
      pendingRefresh.current = refreshStats().then((fresh) => {
        if (fresh && isCurrent(generation)) afterStreak.current = fresh.streakDays;
      });
    } catch (e) {
      if (isCurrent(generation)) setSubmitError(submitErrorMessage(e));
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
    setText('');
    setPlaced([]);
    setPairs([]);
    if (index + 1 < questions.length) {
      setIndex(index + 1);
      return;
    }
    setSummary(buildSummary(questions, firstCheck.current, xpTotal.current, startedAt.current, lastAnsweredAt.current));
    setDone(true);
  };

  // The streak screen appears only when this lesson raised the streak; otherwise back to the path
  // (to Practice for a mistakes session).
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
    else navigate(exitTo);
  };

  const closeStreak = () => navigate(exitTo);

  return {
    questions, current, index, selected, setSelected, text, setText, placed, setPlaced, pairs, setPairs, canCheck,
    answerText: type === 'WORD_BANK' ? bankText : text.trim(), result, run, submitting, error, submitError,
    loading: !questions.length,
    empty: kind === 'mistakes' && loaded !== null && loaded.key === key && loaded.items.length === 0,
    topicTitle, summary: done ? summary : null, streakShown,
    panelButton, check, next, finish, closeStreak,
  };
}
