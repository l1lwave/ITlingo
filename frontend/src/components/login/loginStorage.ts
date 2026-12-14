export type LoginMethod = 'apple' | 'google' | 'email';

const LAST_METHOD_KEY = 'itlingo.lastLoginMethod';
const KNOWN_METHODS: readonly LoginMethod[] = ['apple', 'google', 'email'];

function isLoginMethod(value: string | null): value is LoginMethod {
  return KNOWN_METHODS.some((method) => method === value);
}

// Returns the method used for the last successful sign-in, or null when unknown.
// Storage can throw (private mode, disabled storage), so failures simply mean "no badge".
export function readLastLoginMethod(): LoginMethod | null {
  try {
    const value = localStorage.getItem(LAST_METHOD_KEY);
    return isLoginMethod(value) ? value : null;
  } catch {
    return null;
  }
}

export function saveLastLoginMethod(method: LoginMethod): void {
  try {
    localStorage.setItem(LAST_METHOD_KEY, method);
  } catch {
    // Storage unavailable: the badge is a convenience, sign-in still works.
  }
}
