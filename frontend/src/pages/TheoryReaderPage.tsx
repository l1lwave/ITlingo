import { useEffect } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { api } from '../api';
import {
  TheoryBlockView,
  TheoryError,
  TheoryGlossaryContext,
  coursePath,
  useTheoryData,
  useTheoryGlossary,
} from '../components/theory';
import { useI18n } from '../i18n';
import './theory.css';

// The #fragment of the URL without the '#', decoded; empty when there is none.
function anchorOf(hash: string): string {
  if (hash.length <= 1) return '';
  try {
    return decodeURIComponent(hash.slice(1));
  } catch {
    return '';
  }
}

// Reader (/theory/:course/:chapter): the chapter blocks, with the translation words. A #anchor scrolls
// to its heading; a chapter without one starts at the top.
export default function TheoryReaderPage() {
  const { t } = useI18n();
  const { course = '', chapter = '' } = useParams();
  // location.key changes on every navigation, so a click on the same #anchor scrolls again.
  const { hash, key: locationKey } = useLocation();
  const { data, failed, notFound, retry } = useTheoryData(`${course}/${chapter}`, () => api.theoryChapter(course, chapter));
  const glossary = useTheoryGlossary(course, chapter);

  useEffect(() => {
    if (!data) return;
    const id = anchorOf(hash);
    if (!id) {
      window.scrollTo({ top: 0 });
      return;
    }
    document.getElementById(id)?.scrollIntoView({ block: 'start' });
  }, [data, hash, locationKey]);

  return (
    <section className="theory-page">
      <Link to={coursePath(course)} className="theory-back">
        <span aria-hidden="true">‹</span> {t('theory.back')}
      </Link>
      {failed && <TheoryError onRetry={retry} notFound={notFound} />}
      {!data && !failed && <p>{t('theory.loading')}</p>}
      {data && (
        <TheoryGlossaryContext.Provider value={glossary}>
          <article className="theory-article" aria-label={t('theory.reader')}>
            <h1 className="theory-chapter-title">{data.title}</h1>
            {data.blocks.map((block, i) => (
              <TheoryBlockView key={i} block={block} course={course} />
            ))}
          </article>
        </TheoryGlossaryContext.Provider>
      )}
    </section>
  );
}
