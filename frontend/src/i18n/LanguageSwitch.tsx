import { useI18n } from './context';
import { LANGS, type Lang } from './translate';
import './languageSwitch.css';

type Props = {
  // dark: on dark backgrounds (login screen, profile); light: on light backgrounds (currently unused).
  variant: 'dark' | 'light';
  className?: string;
};

// Each language is named in its own language (endonym), so these are not translated.
const OPTIONS: Record<Lang, { short: string; name: string }> = {
  ru: { short: 'RU', name: 'Русский' },
  en: { short: 'EN', name: 'English' },
};

// Two-option segmented control "RU" / "EN". Pressing an option switches the interface language.
export default function LanguageSwitch({ variant, className }: Props) {
  const { lang, setLang, t } = useI18n();
  const classes = ['lang-switch', `lang-switch-${variant}`, className].filter(Boolean).join(' ');

  return (
    <div className={classes} role="group" aria-label={t('language.switchLabel')}>
      {LANGS.map((option) => (
        <button
          key={option}
          type="button"
          className="lang-switch-btn"
          lang={option}
          title={OPTIONS[option].name}
          aria-pressed={lang === option}
          onClick={() => setLang(option)}
        >
          {OPTIONS[option].short}
        </button>
      ))}
    </div>
  );
}
