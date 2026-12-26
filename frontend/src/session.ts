// Who is signed in, as far as this tab knows. The session itself is an HttpOnly cookie that scripts cannot read
// (ADR 0014); only the profile is kept here and in localStorage, never a token.

export type Session = {
  userId: string;
  email: string;
  name: string;
};

export type AuthState = {
  session: Session | null;
  // Changes each time a session starts or ends in this tab. A request remembers the number it was sent with, so
  // a late answer for an old session cannot end a newer one.
  epoch: number;
  // The last session was ended by the backend, not by the user: the login screen says so.
  expired: boolean;
  // The user signed out, but the backend did not confirm that the cookie is gone: the login screen says so and the
  // sign-out is tried again (api.retrySignOut).
  signOutFailed: boolean;
  // Page to open after signing in: the one on which the session ended, else the path.
  returnTo: string;
};

const SESSION_KEY = 'itlingo.session';
// Set while a sign-out has not been confirmed by the backend, so it survives a reload. Holds no user data.
const SIGN_OUT_PENDING_KEY = 'itlingo.signOutPending';
const HOME = '/';
// Signing in never returns to these pages.
const PUBLIC_PAGES = ['/login', '/privacy', '/terms'];

// Picks the profile fields out of a response or a stored value, so nothing else is ever kept. Null if one is missing.
export function toSession(value: unknown): Session | null {
  if (typeof value !== 'object' || value === null) return null;
  const { userId, email, name } = value as Record<string, unknown>;
  if (typeof userId !== 'string' || typeof email !== 'string' || typeof name !== 'string') return null;
  return { userId, email, name };
}

function readStored(): Session | null {
  try {
    const parsed: unknown = JSON.parse(localStorage.getItem(SESSION_KEY) ?? 'null');
    if (parsed === null) return null;
    // Versions before the cookie stored the token here. Delete it; the user signs in again once.
    const hasToken = typeof parsed === 'object' && 'token' in parsed;
    const session = hasToken ? null : toSession(parsed);
    if (!session) writeStored(null);
    return session;
  } catch {
    // Not JSON, or storage is unavailable.
    writeStored(null);
    return null;
  }
}

function writeStored(session: Session | null): void {
  try {
    if (session) localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    else localStorage.removeItem(SESSION_KEY);
  } catch {
    // Storage unavailable: the session lasts until the page is reloaded.
  }
}

// Storage decides, not this tab's state: another tab may have signed in or finished the sign-out a moment ago.
export function isSignOutPending(): boolean {
  try {
    return localStorage.getItem(SIGN_OUT_PENDING_KEY) !== null;
  } catch {
    return state.signOutFailed;
  }
}

function writeSignOutPending(pending: boolean): void {
  try {
    if (pending) localStorage.setItem(SIGN_OUT_PENDING_KEY, '1');
    else localStorage.removeItem(SIGN_OUT_PENDING_KEY);
  } catch {
    // Storage unavailable: known only until the page is reloaded.
  }
}

let state: AuthState = { session: readStored(), epoch: 0, expired: false, signOutFailed: false, returnTo: HOME };
state = { ...state, signOutFailed: state.session === null && isSignOutPending() };
const listeners = new Set<() => void>();

function update(change: Partial<AuthState>): void {
  state = { ...state, ...change };
  listeners.forEach((listener) => listener());
}

// For useSyncExternalStore.
export const getAuth = (): AuthState => state;
export function subscribeAuth(listener: () => void): () => void {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

function currentPage(): string {
  const { pathname, search } = window.location;
  return PUBLIC_PAGES.includes(pathname) ? HOME : pathname + search;
}

export function startSession(session: Session): void {
  writeSignOutPending(false);
  writeStored(session);
  update({ session, epoch: state.epoch + 1, expired: false, signOutFailed: false });
}

// The backend no longer accepts the session.
export function expireSession(): void {
  writeStored(null);
  update({ session: null, epoch: state.epoch + 1, expired: true, signOutFailed: false, returnTo: currentPage() });
}

// The user signed out; confirmed is false when the backend could not remove the cookie.
export function endSession(confirmed: boolean): void {
  writeStored(null);
  writeSignOutPending(!confirmed);
  update({ session: null, epoch: state.epoch + 1, expired: false, signOutFailed: !confirmed, returnTo: HOME });
}

// The cookie is gone, or a new sign-in has replaced it: nothing is left to sign out.
export function clearSignOutPending(): void {
  writeSignOutPending(false);
  update({ signOutFailed: false });
}

// Call when returnTo has been used, so a later visit to /login does not open an old page.
export function clearReturnTo(): void {
  if (state.returnTo !== HOME) update({ returnTo: HOME });
}

// All tabs share one cookie, so a sign-in or sign-out in another tab holds for this one too.
function followOtherTabs(): void {
  const session = readStored();
  if (session) {
    update({ session, epoch: state.epoch + 1, expired: false, signOutFailed: false });
  } else if (state.session) {
    update({ session: null, epoch: state.epoch + 1, expired: false, returnTo: currentPage() });
  }
}

window.addEventListener('storage', (event) => {
  // The key is null when the whole storage was cleared.
  if (event.key === SESSION_KEY || event.key === null) followOtherTabs();
  if (event.key === SIGN_OUT_PENDING_KEY || event.key === null) {
    update({ signOutFailed: state.session === null && isSignOutPending() });
  }
});
// A page restored from the back/forward cache has missed the storage events.
window.addEventListener('pageshow', (event) => {
  if (event.persisted && readStored()?.userId !== state.session?.userId) followOtherTabs();
});
