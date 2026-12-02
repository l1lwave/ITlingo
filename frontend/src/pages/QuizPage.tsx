import { useParams } from 'react-router-dom';
import type { Session } from '../api';
import LessonView from '../components/lesson/LessonView';
import { useCourse } from '../components/course';
import { useLessonSession } from '../hooks/useLessonSession';

type Props = { session: Session };

// A topic lesson. Rendering is shared with the mistakes session (LessonView); the lesson state
// and logic live in useLessonSession.
export default function QuizPage({ session }: Props) {
  const { slug = '' } = useParams();
  const { course } = useCourse();
  const lesson = useLessonSession({ kind: 'topic', slug }, session.token);

  return <LessonView lesson={lesson} closeTo="/" plainText={course?.kind === 'LANGUAGE'} />;
}
