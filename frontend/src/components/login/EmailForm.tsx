import { useRef, useState, type FormEvent, type RefObject } from 'react';
import { api } from '../../api';
import type { Session } from '../../session';
import { messageText, useI18n, type Message } from '../../i18n';
import { Byte } from '../mascot';
import { errorMessage, PASSWORD_MIN, validate, type EmailField, type EmailMode } from './emailFormRules';
import { saveLastLoginMethod } from './loginStorage';

type Props = {
  hidden: boolean;
  // Sign-in or register; the parent owns it so it can pick the Byte line above the brand row.
  mode: EmailMode;
  onModeChange: (mode: EmailMode) => void;
  emailRef: RefObject<HTMLInputElement | null>;
  onLogin: (session: Session) => void;
};

const ALERT_ID = 'login-email-alert';
const PASSWORD_HINT_ID = 'login-password-hint';

// Email sign-in panel; the "No account? Create one" link switches it to registration in place.
export default function EmailForm({ hidden, mode, onModeChange, emailRef, onLogin }: Props) {
  const { t } = useI18n();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<{ field: EmailField | null; message: Message } | null>(null);
  const [busy, setBusy] = useState(false);
  const nameRef = useRef<HTMLInputElement>(null);
  const passwordRef = useRef<HTMLInputElement>(null);
  const isRegister = mode === 'register';

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (busy) return;
    const values = { name: name.trim(), email: email.trim(), password };
    const invalid = validate(mode, values);
    if (invalid) {
      setError(invalid);
      const refs = { name: nameRef, email: emailRef, password: passwordRef };
      refs[invalid.field].current?.focus({ preventScroll: true });
      return;
    }

    setError(null);
    setBusy(true);
    try {
      const session = isRegister
        ? await api.register(values.email, values.name, values.password)
        : await api.login(values.email, values.password);
      saveLastLoginMethod('email');
      onLogin(session);
    } catch (err) {
      setError({ field: null, message: errorMessage(err) });
      setBusy(false);
    }
  };

  const switchMode = () => {
    onModeChange(isRegister ? 'login' : 'register');
    setError(null);
  };

  // Links each field to its hint (register password only) and to the alert text when it is the
  // field the current error is about. Sign-in gets exactly the attributes it had before.
  const fieldA11y = (field: EmailField) => {
    const hintId = isRegister && field === 'password' ? PASSWORD_HINT_ID : null;
    const errorId = error?.field === field ? ALERT_ID : null;
    const describedBy = [hintId, errorId].filter(Boolean).join(' ');
    return {
      ...(error?.field === field ? { 'aria-invalid': true } : {}),
      ...(describedBy ? { 'aria-describedby': describedBy } : {}),
    };
  };

  // Register mode shows visible labels; sign-in keeps the labels screen-reader only.
  const labelClass = isRegister ? 'login-label' : 'login-sr-only';

  return (
    <form
      className={isRegister ? 'login-panel login-email login-email-register' : 'login-panel login-email'}
      data-hidden={hidden ? 'true' : 'false'}
      aria-hidden={hidden}
      onSubmit={submit}
      noValidate
    >
      {isRegister && (
        <header className="login-register-head">
          <Byte mood="wave" size={96} />
          <h2 className="login-register-title">{t('login.registerTitle')}</h2>
          <p className="login-register-line">{t('login.registerLine')}</p>
        </header>
      )}
      {isRegister && (
        <div className="login-field-group">
          <label className={labelClass} htmlFor="login-name">{t('login.nameLabel')}</label>
          <input
            ref={nameRef}
            id="login-name"
            className="login-field"
            type="text"
            autoComplete="nickname"
            maxLength={100}
            placeholder={t('login.nameLabel')}
            value={name}
            onChange={(e) => setName(e.target.value)}
            {...fieldA11y('name')}
          />
        </div>
      )}
      <div className="login-field-group">
        <label className={labelClass} htmlFor="login-email">{t('login.emailLabel')}</label>
        <input
          ref={emailRef}
          id="login-email"
          className="login-field"
          type="email"
          inputMode="email"
          autoComplete="email"
          autoCapitalize="none"
          spellCheck={false}
          placeholder={t('login.emailLabel')}
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          {...fieldA11y('email')}
        />
      </div>
      <div className="login-field-group">
        <label className={labelClass} htmlFor="login-password">{t('login.passwordLabel')}</label>
        <input
          ref={passwordRef}
          id="login-password"
          className="login-field"
          type="password"
          autoComplete={isRegister ? 'new-password' : 'current-password'}
          placeholder={t('login.passwordLabel')}
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          {...fieldA11y('password')}
        />
        {isRegister && (
          <p id={PASSWORD_HINT_ID} className="login-hint">{t('login.passwordHint', { min: PASSWORD_MIN })}</p>
        )}
      </div>
      {error && (
        <p id={ALERT_ID} className="login-alert" role="alert">
          {messageText(t, error.message)}
        </p>
      )}
      <button
        className={isRegister ? 'login-btn login-btn-teal' : 'login-btn login-btn-light'}
        type="submit"
        disabled={busy}
        aria-busy={busy}
      >
        {isRegister ? t('login.createAccount') : t('login.signIn')}
      </button>
      <button
        className={isRegister ? 'login-switch login-switch-secondary' : 'login-switch'}
        type="button"
        onClick={switchMode}
      >
        {isRegister ? t('login.toLogin') : t('login.toRegister')}
      </button>
    </form>
  );
}
