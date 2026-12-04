import { useCallback, useEffect, useRef, useState } from 'react';
import '@fontsource-variable/inter';
import '../components/login/login.css';
import type { Session } from '../api';
import { LanguageSwitch, useI18n, type MessageKey } from '../i18n';
import AuroraBackground from '../components/login/AuroraBackground';
import EmailForm from '../components/login/EmailForm';
import LoginOptions from '../components/login/LoginOptions';
import { ItlingoLogo } from '../components/login/LoginIcons';
import { readLastLoginMethod } from '../components/login/loginStorage';
import LoginHero from '../components/login/LoginHero';
import type { EmailMode } from '../components/login/emailFormRules';
import { useThemeColor } from '../components/login/useThemeColor';

type Props = { onLogin: (session: Session) => void };

const TOAST_MS = 2200;
// Matches the panel slide-in in login.css, so focus lands after the email panel is in place.
const SLIDE_IN_MS = 320;
const PROVIDER_TOASTS = {
  apple: 'login.comingSoonApple',
  google: 'login.comingSoonGoogle',
} as const satisfies Record<'apple' | 'google', MessageKey>;

export default function LoginPage({ onLogin }: Props) {
  const { t } = useI18n();
  const [emailOpen, setEmailOpen] = useState(false);
  const [emailMode, setEmailMode] = useState<EmailMode>('login');
  // The toast keeps a key, not text, so it follows a language switch while visible.
  const [toast, setToast] = useState<{ key: MessageKey | null; visible: boolean }>({ key: null, visible: false });
  const [lastMethod] = useState(readLastLoginMethod);
  const emailButtonRef = useRef<HTMLButtonElement>(null);
  const emailInputRef = useRef<HTMLInputElement>(null);
  // Where focus goes after the next panel switch has been rendered.
  const pendingFocus = useRef<'email-input' | 'email-button' | null>(null);
  const toastTimer = useRef<number | undefined>(undefined);
  const focusTimer = useRef<number | undefined>(undefined);

  useThemeColor('#05070d');

  const showToast = (key: MessageKey) => {
    setToast({ key, visible: true });
    window.clearTimeout(toastTimer.current);
    toastTimer.current = window.setTimeout(() => setToast({ key, visible: false }), TOAST_MS);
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
              emailButtonRef={emailButtonRef}
              onProvider={(provider) => showToast(PROVIDER_TOASTS[provider])}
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
