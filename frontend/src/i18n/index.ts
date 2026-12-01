// Public entry point of the interface-language module (ADR 0003).
//   import { useI18n, LanguageSwitch } from '../i18n';
//   const { lang, t } = useI18n();  t('login.signIn')  t('login.errors.passwordTooShort', { min: 6 })
// New strings: add the key to en.ts, then the same key to ru.ts (tsc fails if it is missing).
// Plurals: en.ts { one, other }, ru.ts { one, few, many }; t('streak.title', { n: 5 }) -> "5 дней подряд!".
export { default as LanguageProvider } from './LanguageProvider';
export { default as LanguageSwitch } from './LanguageSwitch';
export { useI18n, type I18nValue } from './context';
export { pluralCategory, type PluralCategory } from './plural';
export {
  LANGS,
  isLang,
  messageText,
  type Lang,
  type Message,
  type MessageKey,
  type MessageParams,
  type Translate,
} from './translate';
