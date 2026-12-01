import { createContext, useContext } from 'react';
import type { Lang, Translate } from './translate';

export type I18nValue = {
  lang: Lang;
  setLang: (lang: Lang) => void;
  t: Translate;
};

export const I18nContext = createContext<I18nValue | null>(null);

// Current language, a setter that persists it, and t(key, params?) bound to the language.
export function useI18n(): I18nValue {
  const value = useContext(I18nContext);
  if (!value) {
    throw new Error('useI18n() must be used inside <LanguageProvider> (see src/main.tsx).');
  }
  return value;
}
