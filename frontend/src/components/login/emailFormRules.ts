import { ApiError } from '../../api';
import type { Message } from '../../i18n';

export type EmailMode = 'login' | 'register';
export type EmailField = 'name' | 'email' | 'password';
export type FormValues = { name: string; email: string; password: string };
// Messages are i18n keys (plus params), so a shown error follows a language switch.
export type ValidationError = { field: EmailField; message: Message };

// Same limits as the backend: name 2-100, valid email of at most 255. A new password needs 8 characters and at most
// 72 UTF-8 bytes (BCrypt ignores the rest); signing in accepts any password, because older accounts may have a
// shorter or longer one.
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const NAME_MIN = 2;
const NAME_MAX = 100;
const EMAIL_MAX = 255;
export const PASSWORD_MIN = 8;
const PASSWORD_MAX_BYTES = 72;

// Expects name and email already trimmed. Returns the first problem in field order, or null.
export function validate(mode: EmailMode, values: FormValues): ValidationError | null {
  if (mode === 'register' && (values.name.length < NAME_MIN || values.name.length > NAME_MAX)) {
    return { field: 'name', message: { key: 'login.errors.nameLength', params: { min: NAME_MIN, max: NAME_MAX } } };
  }
  if (!EMAIL_PATTERN.test(values.email)) {
    return { field: 'email', message: { key: 'login.errors.invalidEmail' } };
  }
  if (values.email.length > EMAIL_MAX) {
    return { field: 'email', message: { key: 'login.errors.emailTooLong', params: { max: EMAIL_MAX } } };
  }
  if (values.password.trim() === '') {
    return { field: 'password', message: { key: 'login.errors.passwordEmpty' } };
  }
  if (mode === 'login') return null;
  if (values.password.length < PASSWORD_MIN) {
    return { field: 'password', message: { key: 'login.errors.passwordTooShort', params: { min: PASSWORD_MIN } } };
  }
  if (new TextEncoder().encode(values.password).length > PASSWORD_MAX_BYTES) {
    return { field: 'password', message: { key: 'login.errors.passwordTooLong' } };
  }
  return null;
}

// Maps a failed sign-in or registration to a fixed message. Raw server text is never shown.
export function errorMessage(error: unknown): Message {
  if (error instanceof ApiError) {
    if (error.status === 401) return { key: 'login.errors.wrongCredentials' };
    if (error.status === 409) return { key: 'login.errors.emailTaken' };
    if (error.status === 429) return { key: 'login.errors.tooMany' };
    if (error.status === 400) return { key: 'login.errors.badInput' };
  }
  return { key: 'login.errors.network' };
}
