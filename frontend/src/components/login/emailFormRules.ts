import { ApiError } from '../../api';

export type EmailMode = 'login' | 'register';
export type EmailField = 'name' | 'email' | 'password';
export type FormValues = { name: string; email: string; password: string };
export type ValidationError = { field: EmailField; message: string };

// Same limits as the backend: name 2-100, valid email, password at least 6.
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const NAME_MIN = 2;
const NAME_MAX = 100;
const PASSWORD_MIN = 6;

// Expects name and email already trimmed. Returns the first problem in field order, or null.
export function validate(mode: EmailMode, values: FormValues): ValidationError | null {
  if (mode === 'register' && (values.name.length < NAME_MIN || values.name.length > NAME_MAX)) {
    return { field: 'name', message: 'Имя — от 2 до 100 символов' };
  }
  if (!EMAIL_PATTERN.test(values.email)) {
    return { field: 'email', message: 'Введите корректную почту' };
  }
  if (values.password.length < PASSWORD_MIN) {
    return { field: 'password', message: 'Пароль — минимум 6 символов' };
  }
  return null;
}

// Maps a failed sign-in or registration to a fixed message. Raw server text is never shown.
export function errorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.status === 401) return 'Неверная почта или пароль';
    if (error.status === 409) return 'Эта почта уже зарегистрирована';
    if (error.status === 400) return 'Проверьте введённые данные';
  }
  return 'Не удалось подключиться. Попробуйте ещё раз';
}
