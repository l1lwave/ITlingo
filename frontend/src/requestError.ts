import { ApiError, NO_RESPONSE } from './api';
import type { Message } from './i18n';

function isNetworkError(error: unknown): boolean {
  return error instanceof ApiError && error.status === NO_RESPONSE;
}

// Maps a failed request to a fixed message. Raw server or browser text is never shown.
export function requestErrorMessage(error: unknown): Message {
  if (isNetworkError(error)) return { key: 'errors.network' };
  if (error instanceof ApiError && error.status === 404) return { key: 'errors.notFound' };
  return { key: 'errors.generic' };
}

// The same for an answer that could not be sent.
export function submitErrorMessage(error: unknown): Message {
  if (isNetworkError(error)) return { key: 'errors.network' };
  if (error instanceof ApiError && error.status === 429) return { key: 'quiz.tooManyAnswers' };
  return { key: 'quiz.submitError' };
}
