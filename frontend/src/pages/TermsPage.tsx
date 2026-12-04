import { Link } from 'react-router-dom';
import { useI18n } from '../i18n';
import { TERMS } from '../legal/terms';
import '../legal/legal.css';

// Public terms of use (/terms). No sign-in needed; the text follows the current language.
export default function TermsPage() {
  const { lang, t } = useI18n();
  const doc = TERMS[lang];

  return (
    <main>
      <Link to="/login" className="legal-back">
        {t('legal.back')}
      </Link>
      <article className="legal-doc" aria-labelledby="legal-title">
        <h1 id="legal-title">{t('legal.termsTitle')}</h1>
        <p className="legal-draft">{doc.draft}</p>
        {doc.sections.map((section) => (
          <section key={section.heading} className="legal-section">
            <h2>{section.heading}</h2>
            {section.paragraphs.map((paragraph) => (
              <p key={paragraph}>{paragraph}</p>
            ))}
          </section>
        ))}
      </article>
    </main>
  );
}
