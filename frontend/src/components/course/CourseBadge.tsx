import type { Course } from '../../api';

type Badge = { text: string; modifier: string };

// Our own two-letter monograms and colours (ADR 0005 point 6): no official logos.
const BADGES = new Map<string, Badge>([
  ['java', { text: 'Jv', modifier: 'course-badge--java' }],
  ['python', { text: 'Py', modifier: 'course-badge--python' }],
  ['javascript', { text: 'JS', modifier: 'course-badge--javascript' }],
  ['english-it', { text: 'EN', modifier: 'course-badge--english' }],
]);

const EMPTY = '–';

// 36 px rounded monogram. Unknown courses get the first two letters of the title, in teal.
// Decorative: the course name is given by the surrounding label.
export default function CourseBadge({ course }: { course: Course | null }) {
  if (!course) {
    return <span className="course-badge" aria-hidden="true">{EMPTY}</span>;
  }
  const known = BADGES.get(course.slug);
  const text = known ? known.text : course.title.slice(0, 2).toUpperCase();
  const className = known ? `course-badge ${known.modifier}` : 'course-badge';
  return <span className={className} aria-hidden="true">{text}</span>;
}
