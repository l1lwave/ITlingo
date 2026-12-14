import { ApiError } from '../../api';
import type { Message } from '../../i18n';

export type EmailMode = 'login' | 'register';
export type EmailField = 'name' | 'email' | 'password';
export type FormValues = { name: string; email: string; password: string };
// Messages are i18n keys (plus params), so a shown error follows a language switch.
export type ValidationError = { field: EmailField; message: Message };

// Same limits as the backend: name 2-100, valid email, password at least 6.
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const NAME_MIN = 2;
const NAME_MAX = 100;
const PASSWORD_MIN = 6;

// Expects name and email already trimmed. Returns the first problem in field order, or null.
export function validate(mode: EmailMode, values: FormValues): ValidationError | null {
  if (mode === 'register' && (values.name.length < NAME_MIN || values.name.length > NAME_MAX)) {
    return { field: 'name', message: { key: 'login.errors.nameLength', params: { min: NAME_MIN, max: NAME_MAX } } };
  }
  if (!EMAIL_PATTERN.test(values.email)) {
    return { field: 'email', message: { key: 'login.errors.invalidEmail' } };
  }
  if (values.password.length < PASSWORD_MIN) {
    return { field: 'password', message: { key: 'login.errors.passwordTooShort', params: { min: PASSWORD_MIN } } };
  }
  return null;
}

// Maps a failed sign-in or registration to a fixed message. Raw server text is never shown.
export function errorMessage(error: unknown): Message {
  if (error instanceof ApiError) {
    if (error.status === 401) return { key: 'login.errors.wrongCredentials' };
    if (error.status === 409) return { key: 'login.errors.emailTaken' };
    if (error.status === 400) return { key: 'login.errors.badInput' };
  }
  return { key: 'login.errors.network' };
}
