import { Link } from 'react-router-dom';
import { api } from '../api';
import { TheoryError, useTheoryData } from '../components/theory';
import { coursePath } from '../components/theory/theoryPaths';
import { useI18n } from '../i18n';
import './theory.css';

// Theory tab (/theory): the course picker. Only Java for now; the list comes from the backend.
export default function TheoryCoursesPage() {
  const { t } = useI18n();
  const { data: courses, failed, retry } = useTheoryData('courses', () => api.theoryCourses());

  return (
    <section className="theory-page">
      <h1>{t('theory.title')}</h1>
      <p className="theory-lead">{t('theory.chooseCourse')}</p>
      {failed && <TheoryError onRetry={retry} />}
      {!courses && !failed && <p>{t('theory.loading')}</p>}
      {courses && (
        <div className="grid">
          {courses.map((course) => (
            <Link key={course.slug} to={coursePath(course.slug)} className="card topic">
              <span className="topic-text">
                <h2>{course.title}</h2>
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
