// Google Identity Services (GIS) bridge for "Continue with Google" (ADR 0009).
// The GIS script is loaded by index.html; this module only talks to window.google.accounts.id.
// The ID token is passed straight to the backend and is never stored or logged here.

type CredentialResponse = { credential?: string };

type PromptMomentNotification = {
  isSkippedMoment: () => boolean;
  isDismissedMoment: () => boolean;
  getDismissedReason: () => string;
};

type GoogleAccountsId = {
  initialize: (config: {
    client_id: string;
    callback: (response: CredentialResponse) => void;
    auto_select?: boolean;
    cancel_on_tap_outside?: boolean;
    use_fedcm_for_prompt?: boolean;
  }) => void;
  prompt: (listener?: (notification: PromptMomentNotification) => void) => void;
};

declare global {
  interface Window {
    google?: { accounts?: { id?: GoogleAccountsId } };
  }
}

const CLIENT_ID = String(import.meta.env.VITE_GOOGLE_CLIENT_ID ?? '').trim();
const SCRIPT_WAIT_MS = 5000;
const SCRIPT_POLL_MS = 100;

// Without a client ID the Google button is hidden (the backend answers 503 in that case anyway).
export const googleSignInEnabled = CLIENT_ID !== '';

// The user closed the Google dialog: not an error worth a message.
export class GoogleSignInCancelled extends Error {
  constructor() {
    super('Google sign-in cancelled');
    this.name = 'GoogleSignInCancelled';
  }
}

type Pending = { resolve: (idToken: string) => void; reject: (error: Error) => void };

let initialized = false;
let pending: Pending | null = null;

function settle(action: (p: Pending) => void): void {
  const current = pending;
  pending = null;
  if (current) action(current);
}

// The script tag is async, so a very early click may come before it has loaded.
function waitForGis(): Promise<GoogleAccountsId> {
  return new Promise((resolve, reject) => {
    const started = Date.now();
    const check = () => {
      const id = window.google?.accounts?.id;
      if (id) resolve(id);
      else if (Date.now() - started >= SCRIPT_WAIT_MS) reject(new Error('Google Identity Services did not load'));
      else window.setTimeout(check, SCRIPT_POLL_MS);
    };
    check();
  });
}

// Opens the Google account chooser and resolves with the ID token (a signed JWT).
// Rejects with GoogleSignInCancelled when the user closes the dialog, and with Error when Google
// cannot show it (script blocked, origin not allowed, prompt cooldown after repeated dismissals).
export async function requestGoogleIdToken(): Promise<string> {
  if (!googleSignInEnabled) throw new Error('Google sign-in is not configured');
  const id = await waitForGis();
  if (!initialized) {
    id.initialize({
      client_id: CLIENT_ID,
      callback: (response) =>
        settle((p) =>
          response.credential ? p.resolve(response.credential) : p.reject(new Error('No Google credential')),
        ),
      auto_select: false,
      cancel_on_tap_outside: true,
      use_fedcm_for_prompt: true,
    });
    initialized = true;
  }
  // A newer click replaces an unanswered older one.
  settle((p) => p.reject(new GoogleSignInCancelled()));

  return new Promise<string>((resolve, reject) => {
    const mine: Pending = { resolve, reject };
    pending = mine;
    id.prompt((notification) => {
      // A late notification from an older prompt must not settle a newer request.
      if (pending !== mine) return;
      if (notification.isDismissedMoment() && notification.getDismissedReason() !== 'credential_returned') {
        settle((p) => p.reject(new GoogleSignInCancelled()));
      } else if (notification.isSkippedMoment()) {
        settle((p) => p.reject(new Error('Google sign-in prompt was skipped')));
      }
    });
  });
}
