import type { ReactNode, RefObject } from 'react';
import { useI18n } from '../../i18n';
import { GoogleIcon, MailIcon } from './LoginIcons';
import type { LoginMethod } from './loginStorage';

type Props = {
  hidden: boolean;
  lastMethod: LoginMethod | null;
  googleEnabled: boolean;
  googleBusy: boolean;
  emailButtonRef: RefObject<HTMLButtonElement | null>;
  onProvider: (provider: 'google') => void;
  onEmail: () => void;
};

// The sign-in choices. Google is shown only when a Google client ID is configured.
// The "Last used" badge marks the method used last time.
export default function LoginOptions({
  hidden,
  lastMethod,
  googleEnabled,
  googleBusy,
  emailButtonRef,
  onProvider,
  onEmail,
}: Props) {
  const { t } = useI18n();
  const badge = (method: LoginMethod): ReactNode =>
    lastMethod === method ? <span className="login-badge">{t('login.lastUsed')}</span> : null;

  return (
    <div className="login-panel login-options" data-hidden={hidden ? 'true' : 'false'} aria-hidden={hidden}>
      {googleEnabled && (
        <button
          className="login-btn login-btn-light"
          type="button"
          disabled={googleBusy}
          aria-busy={googleBusy}
          onClick={() => onProvider('google')}
        >
          <GoogleIcon className="login-btn-icon" />
          {t('login.continueGoogle')}
          {badge('google')}
        </button>
      )}
      <button ref={emailButtonRef} className="login-btn login-btn-dark" type="button" onClick={onEmail}>
        <MailIcon className="login-btn-icon" />
        {t('login.continueEmail')}
        {badge('email')}
      </button>
    </div>
  );
}
