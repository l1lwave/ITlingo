import { useRef, useState, type FormEvent, type RefObject } from 'react';
import { api, type Session } from '../../api';
import { messageText, useI18n, type Message } from '../../i18n';
import { errorMessage, validate, type EmailField, type EmailMode } from './emailFormRules';
import { saveLastLoginMethod } from './loginStorage';

type Props = {
  hidden: boolean;
  emailRef: RefObject<HTMLInputElement | null>;
  onLogin: (session: Session) => void;
};

const ALERT_ID = 'login-email-alert';

// Email sign-in panel; the "No account? Create one" link switches it to registration in place.
export default function EmailForm({ hidden, emailRef, onLogin }: Props) {
  const { t } = useI18n();
  const [mode, setMode] = useState<EmailMode>('login');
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
    setMode(isRegister ? 'login' : 'register');
    setError(null);
  };

  // Marks the field the current error is about, and links it to the alert text.
  const fieldA11y = (field: EmailField) =>
    error?.field === field ? { 'aria-invalid': true, 'aria-describedby': ALERT_ID } : {};

  return (
    <form
      className="login-panel login-email"
      data-hidden={hidden ? 'true' : 'false'}
      aria-hidden={hidden}
      onSubmit={submit}
      noValidate
    >
      {isRegister && (
        <>
          <label className="login-sr-only" htmlFor="login-name">{t('login.nameLabel')}</label>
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
        </>
      )}
      <label className="login-sr-only" htmlFor="login-email">{t('login.emailLabel')}</label>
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
      <label className="login-sr-only" htmlFor="login-password">{t('login.passwordLabel')}</label>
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
      {error && (
        <p id={ALERT_ID} className="login-alert" role="alert">
          {messageText(t, error.message)}
        </p>
      )}
      <button className="login-btn login-btn-light" type="submit" disabled={busy} aria-busy={busy}>
        {isRegister ? t('login.createAccount') : t('login.signIn')}
      </button>
      <button className="login-switch" type="button" onClick={switchMode}>
        {isRegister ? t('login.toLogin') : t('login.toRegister')}
      </button>
    </form>
  );
}
