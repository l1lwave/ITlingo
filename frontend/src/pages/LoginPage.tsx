import { useCallback, useEffect, useRef, useState, type MouseEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import '@fontsource-variable/inter';
import '../components/login/login.css';
import { api, ApiError, GOOGLE_SIGN_IN_URL } from '../api';
import type { Session } from '../session';
import { LanguageSwitch, useI18n, type MessageKey } from '../i18n';
import AuroraBackground from '../components/login/AuroraBackground';
import EmailForm from '../components/login/EmailForm';
import LoginOptions from '../components/login/LoginOptions';
import { ItlingoLogo } from '../components/login/LoginIcons';
import { readLastLoginMethod, saveLastLoginMethod } from '../components/login/loginStorage';
import LoginHero from '../components/login/LoginHero';
import type { EmailMode } from '../components/login/emailFormRules';
import { useThemeColor } from '../components/login/useThemeColor';

type Props = {
  onLogin: (session: Session) => void;
  // The previous session ended because the backend no longer accepts it.
  sessionExpired?: boolean;
  // The user signed out, but the session cookie may still be in the browser.
  signOutFailed?: boolean;
  onRetrySignOut: () => Promise<void>;
};

const TOAST_MS = 2200;
// Matches the panel slide-in in login.css, so focus lands after the email panel is in place.
const SLIDE_IN_MS = 320;

// One-time code already sent to the backend. Module level, so StrictMode's second effect run (and any
// re-render before the URL is cleaned) does not redeem it twice; a second redeem would fail with 401.
let exchangedCode: string | null = null;

type GoogleReturn = { code: string | null; failed: boolean };

// Back from Google (ADR 0010): /login?code=... carries a one-time code that the backend trades for the
// same session as email login; /login?error=google means the sign-in failed or was cancelled.
function readGoogleReturn(): GoogleReturn {
  const params = new URLSearchParams(window.location.search);
  return { code: params.get('code'), failed: params.get('error') === 'google' };
}

export default function LoginPage({ onLogin, sessionExpired = false, signOutFailed = false, onRetrySignOut }: Props) {
  const { t } = useI18n();
  const [emailOpen, setEmailOpen] = useState(false);
  const [emailMode, setEmailMode] = useState<EmailMode>('login');
  // Read once on mount, before the URL is cleaned up.
  const [googleReturn] = useState(readGoogleReturn);
  // The toast keeps a key, not text, so it follows a language switch while visible.
  const [toast, setToast] = useState<{ key: MessageKey | null; visible: boolean }>(() =>
    googleReturn.failed ? { key: 'login.googleFailed', visible: true } : { key: null, visible: false },
  );
  const [lastMethod] = useState(readLastLoginMethod);
  // Busy from the start when a code is being exchanged.
  const [googleBusy, setGoogleBusy] = useState(googleReturn.code !== null);
  const [signOutBusy, setSignOutBusy] = useState(false);
  const navigate = useNavigate();
  const emailButtonRef = useRef<HTMLButtonElement>(null);
  const emailInputRef = useRef<HTMLInputElement>(null);
  // Where focus goes after the next panel switch has been rendered.
  const pendingFocus = useRef<'email-input' | 'email-button' | null>(null);
  const toastTimer = useRef<number | undefined>(undefined);
  const focusTimer = useRef<number | undefined>(undefined);

  useThemeColor('#05070d');

  const showToast = useCallback((key: MessageKey) => {
    setToast({ key, visible: true });
    window.clearTimeout(toastTimer.current);
    toastTimer.current = window.setTimeout(() => setToast({ key, visible: false }), TOAST_MS);
  }, []);

  // Handle the Google return once. Without this guard, navigate() re-renders App, which passes a new
  // onLogin, which would re-run this effect and navigate again in a loop.
  const googleReturnHandled = useRef(false);
  useEffect(() => {
    const { code, failed } = googleReturn;
    if ((!code && !failed) || googleReturnHandled.current) return;
    googleReturnHandled.current = true;
    // Drop the code (or the error marker) from the address bar and history straight away.
    navigate('/login', { replace: true });
    if (!code) {
      // The failure toast is already visible from the initial state; only schedule its hiding.
      window.clearTimeout(toastTimer.current);
      toastTimer.current = window.setTimeout(() => setToast((t) => ({ ...t, visible: false })), TOAST_MS);
      return;
    }
    if (code === exchangedCode) return;
    exchangedCode = code;
    api
      .googleExchange(code)
      .then((session) => {
        saveLastLoginMethod('google');
        onLogin(session);
      })
      .catch((error: unknown) => {
        setGoogleBusy(false);
        const tooMany = error instanceof ApiError && error.status === 429;
        showToast(tooMany ? 'login.errors.tooMany' : 'login.googleFailed');
      });
  }, [googleReturn, navigate, onLogin, showToast]);

  // Coming back with the browser's Back button from Google restores this page from the back/forward
  // cache with the link still busy; make it usable again.
  useEffect(() => {
    const onPageShow = (event: PageTransitionEvent) => {
      if (event.persisted) setGoogleBusy(false);
    };
    window.addEventListener('pageshow', onPageShow);
    return () => window.removeEventListener('pageshow', onPageShow);
  }, []);

  // The link works on its own (new tab, no JS). A plain click first checks that the backend has Google
  // configured, so a 503 shows the usual toast instead of an error page.
  const startGoogle = async (event: MouseEvent<HTMLAnchorElement>) => {
    if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
    event.preventDefault();
    if (googleBusy) return;
    setGoogleBusy(true);
    if (await api.googleAvailable()) {
      // Stays busy: the page is about to leave for Google.
      window.location.assign(GOOGLE_SIGN_IN_URL);
    } else {
      setGoogleBusy(false);
      showToast('login.googleFailed');
    }
  };

  const retrySignOut = async () => {
    setSignOutBusy(true);
    await onRetrySignOut();
    setSignOutBusy(false);
  };

  const openEmail = () => {
    pendingFocus.current = 'email-input';
    setEmailOpen(true);
  };

  const closeEmail = useCallback(() => {
    pendingFocus.current = 'email-button';
    setEmailOpen(false);
  }, []);

  // Focus moves only after the panel visibility has been committed to the DOM;
  // a hidden (visibility: hidden) element cannot take focus.
  useEffect(() => {
    const target = pendingFocus.current;
    pendingFocus.current = null;
    window.clearTimeout(focusTimer.current);
    if (target === 'email-button') {
      emailButtonRef.current?.focus({ preventScroll: true });
    } else if (target === 'email-input') {
      const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      focusTimer.current = window.setTimeout(
        () => emailInputRef.current?.focus({ preventScroll: true }),
        reduceMotion ? 0 : SLIDE_IN_MS,
      );
    }
  }, [emailOpen]);

  useEffect(() => {
    if (!emailOpen) return;
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') closeEmail();
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [emailOpen, closeEmail]);

  useEffect(
    () => () => {
      window.clearTimeout(toastTimer.current);
      window.clearTimeout(focusTimer.current);
    },
    [],
  );

  return (
    <div className="login-screen">
      <div className={emailOpen ? 'login-frame login-email-mode' : 'login-frame'}>
        <AuroraBackground />

        <LanguageSwitch variant="dark" className="login-lang" />

        <div className={toast.visible ? 'login-toast login-show' : 'login-toast'} role="status" aria-live="polite">
          {toast.key ? t(toast.key) : null}
        </div>

        <section className="login-bottom">
          {sessionExpired && (
            <p className="login-notice" role="alert">
              {t('login.sessionExpired')}
            </p>
          )}
          {signOutFailed && (
            <div className="login-notice" role="alert">
              <p className="login-notice-text">{t('login.signOutFailed')}</p>
              <button
                className="login-text-btn login-notice-btn"
                type="button"
                disabled={signOutBusy}
                aria-busy={signOutBusy}
                onClick={() => void retrySignOut()}
              >
                {t('login.signOutRetry')}
              </button>
            </div>
          )}
          {/* Register shows its own Byte greeting inside the form, so the hero steps aside there. */}
          {!(emailOpen && emailMode === 'register') && (
            emailOpen ? (
              <LoginHero mood="happy" line="login.heroSignIn" />
            ) : (
              <LoginHero mood="wave" line="login.heroLanding" />
            )
          )}
          <div className="login-brand">
            <ItlingoLogo />
            <h1 className="login-app-name">ITlingo</h1>
            <button
              className="login-back login-text-btn"
              type="button"
              tabIndex={emailOpen ? 0 : -1}
              aria-hidden={!emailOpen}
              onClick={closeEmail}
            >
              {t('login.back')}
            </button>
          </div>

          <div className="login-panels">
            <LoginOptions
              hidden={emailOpen}
              lastMethod={lastMethod}
              googleBusy={googleBusy}
              emailButtonRef={emailButtonRef}
              onGoogle={(event) => void startGoogle(event)}
              onEmail={openEmail}
            />
            <EmailForm
              hidden={!emailOpen}
              mode={emailMode}
              onModeChange={setEmailMode}
              emailRef={emailInputRef}
              onLogin={onLogin}
            />
          </div>

          <p className="login-legal">
            <a href="/privacy">{t('login.privacyPolicy')}</a> · <a href="/terms">{t('login.termsOfUse')}</a>
          </p>
        </section>
      </div>
    </div>
  );
}
