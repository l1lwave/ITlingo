import { useState } from 'react';
import { Link } from 'react-router-dom';
import type { Session } from '../api';
import LessonView from '../components/lesson/LessonView';
import { useCourse } from '../components/course';
import { Byte } from '../components/mascot';
import { useLessonSession } from '../hooks/useLessonSession';
import { useI18n } from '../i18n';
import './mistakes.css';

type Props = { session: Session };

// Review of mistakes (ADR 0006 point 3, /practice/mistakes): the quiz with the user's mistakes as
// the question source. The course is fixed when the page opens: on a language switch the course
// context briefly goes back to 'loading', and that must not start a new session.
export default function MistakesPage({ session }: Props) {
  const { t } = useI18n();
  const { status, course } = useCourse();
  // undefined: not decided yet (courses loading); null: all topics; string: the course slug.
  const [scope, setScope] = useState<string | null | undefined>(undefined);
  if (scope === undefined && status !== 'loading') {
    setScope(status === 'ready' && course ? course.slug : null);
  }

  if (scope === undefined) return <p>{t('quiz.loading')}</p>;
  return <MistakesSession token={session.token} course={scope ?? undefined} plainText={course?.kind === 'LANGUAGE'} />;
}

type SessionProps = { token: string; course?: string; plainText: boolean };

function MistakesSession({ token, course, plainText }: SessionProps) {
  const { t } = useI18n();
  const lesson = useLessonSession({ kind: 'mistakes', course }, token);

  if (!lesson.error && lesson.empty) {
    return (
      <section className="mistakes-empty">
        <Byte mood="happy" size={140} animated />
        <h1 className="mistakes-empty-title">{t('mistakes.emptyTitle')}</h1>
        <p className="mistakes-empty-hint">{t('mistakes.emptyHint')}</p>
        <Link to="/practice" className="btn btn-teal">
          {t('mistakes.backToPractice')}
        </Link>
      </section>
    );
  }

  const summary = lesson.summary;
  return (
    <LessonView
      lesson={lesson}
      closeTo="/practice"
      plainText={plainText}
      completeTitle={t('mistakes.completeTitle')}
      completeSubtitle={
        summary ? t('mistakes.completeSubtitle', { fixed: summary.correctFirst, total: summary.total }) : undefined
      }
    />
  );
}
