import { useParams, useSearchParams } from 'react-router-dom';
import type { Session } from '../api';
import LessonView from '../components/lesson/LessonView';
import { useCourse } from '../components/course';
import { useLessonSession } from '../hooks/useLessonSession';

type Props = { session: Session };

// Optional ?from=<0-based index>: the question the lesson opens on. Anything that is not a
// whole number counts as 0; the hook clamps it to the list.
function parseStart(raw: string | null): number {
  return raw !== null && /^\d+$/.test(raw) ? Number(raw) : 0;
}

// A topic lesson. Rendering is shared with the mistakes session (LessonView); the lesson state
// and logic live in useLessonSession.
export default function QuizPage({ session }: Props) {
  const { slug = '' } = useParams();
  const [searchParams] = useSearchParams();
  const { course } = useCourse();
  const lesson = useLessonSession({ kind: 'topic', slug }, session.token, parseStart(searchParams.get('from')));

  return <LessonView lesson={lesson} closeTo="/" plainText={course?.kind === 'LANGUAGE'} />;
}
