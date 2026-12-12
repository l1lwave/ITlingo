import type { Lang } from './i18n';

export type Session = {
  token: string;
  userId: string;
  email: string;
  name: string;
};

export type Topic = { slug: string; title: string; description: string };
// PROGRAMMING courses are programming languages; LANGUAGE is English for IT (ADR 0005).
export type Course = { slug: string; title: string; kind: 'PROGRAMMING' | 'LANGUAGE' };
// Exercise types (ADR 0007, ADR 0008). A missing or null type means CHOICE (older backends, older rows).
export type QuestionType = 'CHOICE' | 'TRANSLATE' | 'LISTEN' | 'WORD_BANK' | 'TRANSCRIBE' | 'MATCH';
// Direction of a TRANSLATE or WORD_BANK question: RU_EN = translate Russian into English.
export type TranslationDirection = 'RU_EN' | 'EN_RU';
// TRANSLATE has no options and the prompt is the source sentence; LISTEN carries the English passage
// the client reads aloud (TRANSCRIBE too). WORD_BANK carries the shuffled tiles (correct words and
// decoys, not marked); MATCH carries the left and right items, each side shuffled, without the pairing.
// Never includes the correct answer or the accepted translations. Lists that do not apply are empty;
// older backends may omit them.
export type Question = {
  id: number;
  prompt: string;
  options: string[];
  type?: QuestionType | null;
  direction?: TranslationDirection | null;
  audioText?: string | null;
  bank?: string[] | null;
  left?: string[] | null;
  right?: string[] | null;
};
// One MATCH pair: [index into Question.left, index into Question.right] as received by the client.
export type IndexPair = [number, number];
// A question whose latest attempt by the user was wrong (ADR 0006); never includes the correct answer.
export type MistakeQuestion = Question & { topicSlug: string };
export type AnswerResult = {
  correct: boolean;
  correctIndex: number;
  explanation: string;
  xpGained: number;
  totalXp: number;
  streakDays: number;
  // Text types (TRANSLATE, WORD_BANK, TRANSCRIBE; correctIndex is then -1): match 0-100 and the closest
  // accepted answer. MATCH: score is the percent of right pairs, expected is null. Null for CHOICE, LISTEN.
  score?: number | null;
  expected?: string | null;
  // Text types only: passed, but differs from the closest accepted answer only by a/an/the.
  // Always set on the client: answer() and answerText() default it to false when missing.
  articleOnly: boolean;
};
// Wire shape of POST /api/answers: older backends do not send articleOnly.
type AnswerResponse = Omit<AnswerResult, 'articleOnly'> & { articleOnly?: boolean | null };
const toAnswerResult = (r: AnswerResponse): AnswerResult => ({ ...r, articleOnly: r.articleOnly === true });
// Longest text answer the backend accepts (Question.MAX_ANSWER_LENGTH).
export const MAX_ANSWER_LENGTH = 500;
export type Stats = { xp: number; streakDays: number };
// Per-topic progress, in the order of GET /api/topics: correct = questions answered correctly at least once.
export type TopicProgress = { slug: string; total: number; correct: number };
// IT English flashcard (ADR 0006 point 4); meaning follows the interface language, term and example stay English.
export type Flashcard = { slug: string; term: string; meaning: string; example: string };

const SESSION_KEY = 'itlingo.session';

// Start of Google sign-in (ADR 0010): a plain navigation, the backend redirects to Google and back.
// Same base as request() below (relative, through the Vite proxy in development).
export const GOOGLE_SIGN_IN_URL = '/api/auth/oauth2/google';

// Thrown by every API call that gets a non-2xx response; status lets callers map errors.
export class ApiError extends Error {
  status: number;

  constructor(message: string, status: number) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

export function loadSession(): Session | null {
  const raw = localStorage.getItem(SESSION_KEY);
  return raw ? (JSON.parse(raw) as Session) : null;
}

export function saveSession(session: Session | null): void {
  if (session) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  } else {
    localStorage.removeItem(SESSION_KEY);
  }
}

async function request<T>(path: string, options: RequestInit = {}, token?: string): Promise<T> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' };
  if (token) headers['Authorization'] = `Bearer ${token}`;
  const res = await fetch(path, { ...options, headers: { ...headers, ...(options.headers as Record<string, string>) } });
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    throw new ApiError(body?.error ?? `Request failed (${res.status})`, res.status);
  }
  return res.json() as Promise<T>;
}

// Media type of the Protobuf content responses (ADR 0011).
const PROTOBUF = 'application/x-protobuf';
type ProtoModule = typeof import('./proto');
let protoModule: Promise<ProtoModule> | null = null;

// The decoder (protobufjs and the schema) is a separate chunk, loaded once on the first content request.
export function loadProto(): Promise<ProtoModule> {
  if (!protoModule) {
    protoModule = import('./proto').catch((error: unknown) => {
      protoModule = null; // A failed chunk load may succeed later (flaky network).
      throw error;
    });
  }
  return protoModule;
}

// Public content GET (ADR 0011): asks for Protobuf and decodes it. Falls back to the JSON request when
// the decoder cannot be loaded, the response is JSON (an older backend) or the body cannot be decoded.
// Errors keep the same ApiError as request().
async function requestContent<T>(path: string, decode: (proto: ProtoModule, bytes: Uint8Array) => T): Promise<T> {
  let proto: ProtoModule;
  try {
    proto = await loadProto();
  } catch {
    return request<T>(path);
  }
  const res = await fetch(path, { headers: { Accept: `${PROTOBUF}, application/json;q=0.5` } });
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    throw new ApiError(body?.error ?? `Request failed (${res.status})`, res.status);
  }
  if (!(res.headers.get('Content-Type') ?? '').startsWith(PROTOBUF)) {
    return res.json() as Promise<T>;
  }
  try {
    return decode(proto, new Uint8Array(await res.arrayBuffer()));
  } catch {
    return request<T>(path);
  }
}

function langQuery(lang: Lang): string {
  return new URLSearchParams({ lang }).toString();
}

export const api = {
  register: (email: string, displayName: string, password: string) =>
    request<Session>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name: displayName, email, password }),
    }),
  login: (email: string, password: string) =>
    request<Session>('/api/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  // Trades the one-time code from /login?code=... after Google sign-in for the session (ADR 0010);
  // same response as login. A code works once and for at most 60 seconds.
  googleExchange: (code: string) =>
    request<Session>('/api/auth/google/exchange', { method: 'POST', body: JSON.stringify({ code }) }),
  // True unless the backend says Google sign-in is not configured (503). HEAD with manual redirects:
  // when configured, the answer is a redirect to Google that the browser does not follow.
  googleAvailable: async (): Promise<boolean> => {
    try {
      const res = await fetch(GOOGLE_SIGN_IN_URL, { method: 'HEAD', redirect: 'manual' });
      return res.status !== 503;
    } catch {
      return false;
    }
  },
  // Content endpoints take the interface language; the backend falls back to English.
  // Courses, topics, questions and flashcards are fetched as Protobuf with a JSON fallback (ADR 0011).
  courses: (lang: Lang = 'en') =>
    requestContent(`/api/courses?${langQuery(lang)}`, (proto, bytes) => proto.decodeCourses(bytes)),
  // Without a course the backend returns all topics; with one, only that course's topics.
  topics: (lang: Lang = 'en', course?: string) =>
    requestContent(
      `/api/topics?${langQuery(lang)}${course ? `&course=${encodeURIComponent(course)}` : ''}`,
      (proto, bytes) => proto.decodeTopics(bytes),
    ),
  questions: (slug: string, lang: Lang = 'en') =>
    requestContent(`/api/topics/${encodeURIComponent(slug)}/questions?${langQuery(lang)}`, (proto, bytes) =>
      proto.decodeQuestions(bytes),
    ),
  answer: (token: string, questionId: number, selectedIndex: number, lang: Lang = 'en') =>
    request<AnswerResponse>(
      `/api/answers?${langQuery(lang)}`,
      { method: 'POST', body: JSON.stringify({ questionId, selectedIndex }) },
      token,
    ).then(toAnswerResult),
  // TRANSLATE, WORD_BANK and TRANSCRIBE answer: non-blank text, at most MAX_ANSWER_LENGTH characters (400 otherwise).
  answerText: (token: string, questionId: number, text: string, lang: Lang = 'en') =>
    request<AnswerResponse>(
      `/api/answers?${langQuery(lang)}`,
      { method: 'POST', body: JSON.stringify({ questionId, text }) },
      token,
    ).then(toAnswerResult),
  // MATCH answer: one pair per left item, each right item used once (400 otherwise).
  answerPairs: (token: string, questionId: number, pairs: IndexPair[], lang: Lang = 'en') =>
    request<AnswerResponse>(
      `/api/answers?${langQuery(lang)}`,
      { method: 'POST', body: JSON.stringify({ questionId, pairs }) },
      token,
    ).then(toAnswerResult),
  // Oldest mistake first, at most 20. Without a course, mistakes from all topics.
  mistakes: (token: string, lang: Lang = 'en', course?: string) =>
    request<MistakeQuestion[]>(
      `/api/me/mistakes?${langQuery(lang)}${course ? `&course=${encodeURIComponent(course)}` : ''}`,
      {},
      token,
    ),
  stats: (token: string) => request<Stats>('/api/me/stats', {}, token),
  progress: (token: string) => request<TopicProgress[]>('/api/me/progress', {}, token),
  // Public. The course is required by the backend (400 without it); flashcards are in learning order.
  flashcards: (lang: Lang = 'en', course: string) =>
    requestContent(`/api/flashcards?${langQuery(lang)}&course=${encodeURIComponent(course)}`, (proto, bytes) =>
      proto.decodeFlashcards(bytes),
    ),
};
