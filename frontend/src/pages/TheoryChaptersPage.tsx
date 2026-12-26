import { Link, useParams } from 'react-router-dom';
import { api } from '../api';
import { TheoryError, chapterPath, useTheoryData } from '../components/theory';
import { useI18n } from '../i18n';
import './theory.css';

// Chapter list of one course (/theory/:course): title and number of questions per chapter.
export default function TheoryChaptersPage() {
  const { t } = useI18n();
  const { course = '' } = useParams();
  const { data: chapters, failed, notFound, retry } = useTheoryData(course, () => api.theoryChapters(course));

  return (
    <section className="theory-page">
      <Link to="/theory" className="theory-back">
        <span aria-hidden="true">‹</span> {t('theory.back')}
      </Link>
      <h1>{t('theory.chapters')}</h1>
      {failed && <TheoryError onRetry={retry} notFound={notFound} />}
      {!chapters && !failed && <p>{t('theory.loading')}</p>}
      {chapters && (
        <div className="grid">
          {chapters.map((chapter) => (
            <Link key={chapter.slug} to={chapterPath(course, chapter.slug)} className="card topic">
              <span className="topic-text">
                <h2>{chapter.title}</h2>
                <p>{t('theory.questions', { n: chapter.questionCount })}</p>
              </span>
              <span className="chevron" aria-hidden="true">
                ›
              </span>
            </Link>
          ))}
        </div>
      )}
    </section>
  );
}
