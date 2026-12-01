import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { I18nContext, type I18nValue } from './context';
import { detectInitialLang, storeLang, translate, type Lang, type Translate } from './translate';

type Props = { children: ReactNode };

// Holds the interface language for the whole app and keeps <html lang> in sync with it.
export default function LanguageProvider({ children }: Props) {
  const [lang, setLangState] = useState<Lang>(detectInitialLang);

  useEffect(() => {
    document.documentElement.lang = lang;
  }, [lang]);

  const setLang = useCallback((next: Lang) => {
    storeLang(next);
    document.documentElement.lang = next;
    setLangState(next);
  }, []);

  const t = useCallback<Translate>((key, params) => translate(lang, key, params), [lang]);

  const value = useMemo<I18nValue>(() => ({ lang, setLang, t }), [lang, setLang, t]);

  return <I18nContext.Provider value={value}>{children}</I18nContext.Provider>;
}
