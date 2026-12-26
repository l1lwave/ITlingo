import { Link } from 'react-router-dom';
import { useI18n } from '../i18n';
import { PRIVACY } from '../legal/privacy';
import '../legal/legal.css';

type Props = { signedIn?: boolean };

// Public privacy policy (/privacy). No sign-in needed; the text follows the current language.
// The back link leads to the app when signed in, to the login screen otherwise.
export default function PrivacyPage({ signedIn = false }: Props) {
  const { lang, t } = useI18n();
  const doc = PRIVACY[lang];

  return (
    <main>
      <Link to={signedIn ? '/' : '/login'} className="legal-back">
        {signedIn ? t('legal.backToApp') : t('legal.back')}
      </Link>
      <article className="legal-doc" aria-labelledby="legal-title">
        <h1 id="legal-title">{t('legal.privacyTitle')}</h1>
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
