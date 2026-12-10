import type { MouseEvent, ReactNode, RefObject } from 'react';
import { GOOGLE_SIGN_IN_URL } from '../../api';
import { useI18n } from '../../i18n';
import { GoogleIcon, MailIcon } from './LoginIcons';
import type { LoginMethod } from './loginStorage';

type Props = {
  hidden: boolean;
  lastMethod: LoginMethod | null;
  googleBusy: boolean;
  emailButtonRef: RefObject<HTMLButtonElement | null>;
  // Called on a plain left click of the Google link; the handler decides whether to navigate.
  onGoogle: (event: MouseEvent<HTMLAnchorElement>) => void;
  onEmail: () => void;
};

// The sign-in choices. "Continue with Google" is a link to the backend, which redirects to Google
// (ADR 0010). The "Last used" badge marks the method used last time.
export default function LoginOptions({ hidden, lastMethod, googleBusy, emailButtonRef, onGoogle, onEmail }: Props) {
  const { t } = useI18n();
  const badge = (method: LoginMethod): ReactNode =>
    lastMethod === method ? <span className="login-badge">{t('login.lastUsed')}</span> : null;

  return (
    <div className="login-panel login-options" data-hidden={hidden ? 'true' : 'false'} aria-hidden={hidden}>
      <a
        className="login-btn login-btn-light"
        href={GOOGLE_SIGN_IN_URL}
        tabIndex={hidden ? -1 : 0}
        aria-disabled={googleBusy}
        aria-busy={googleBusy}
        onClick={onGoogle}
      >
        <GoogleIcon className="login-btn-icon" />
        {t('login.continueGoogle')}
        {badge('google')}
      </a>
      <button ref={emailButtonRef} className="login-btn login-btn-dark" type="button" onClick={onEmail}>
        <MailIcon className="login-btn-icon" />
        {t('login.continueEmail')}
        {badge('email')}
      </button>
    </div>
  );
}
