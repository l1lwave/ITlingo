import { useCallback, useRef, useState } from 'react';
import { useI18n } from '../../i18n';
import CourseBadge from './CourseBadge';
import CourseSheet from './CourseSheet';
import { useCourse } from './courseContext';
import './course.css';

const EMPTY = '–';

// Top-left of the stats row: the current course as a button that opens the course sheet.
export default function CourseSwitcher() {
  const { t } = useI18n();
  const { status, course } = useCourse();
  const [open, setOpen] = useState(false);
  const buttonRef = useRef<HTMLButtonElement>(null);
  const close = useCallback(() => setOpen(false), []);

  // No courses (request failed or none exist): no switcher, the header shows streak and XP only.
  if (status === 'unavailable') return null;

  return (
    <>
      <button
        ref={buttonRef}
        type="button"
        className="course-switch"
        aria-haspopup="dialog"
        aria-expanded={open}
        aria-label={t('course.switcherLabel', { course: course?.title ?? EMPTY })}
        disabled={!course}
        onClick={() => setOpen(true)}
      >
        <CourseBadge course={course} />
        <svg className="course-switch-chevron" width="16" height="16" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
          <path d="M6 9l6 6 6-6" fill="none" stroke="currentColor" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </button>
      {open && course && <CourseSheet onClose={close} returnFocusTo={buttonRef} />}
    </>
  );
}
