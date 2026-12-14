import { useEffect, useId, useRef, type RefObject } from 'react';
import { createPortal } from 'react-dom';
import type { Course } from '../../api';
import { useI18n } from '../../i18n';
import { CheckIcon, XIcon } from '../mascot';
import CourseBadge from './CourseBadge';
import { useCourse } from './courseContext';

type Props = {
  onClose: () => void;
  // The switcher button; focus goes back to it when the sheet closes.
  returnFocusTo: RefObject<HTMLButtonElement | null>;
};

const FOCUSABLE = 'button:not([disabled]), [href], input:not([disabled]), select, textarea, [tabindex]:not([tabindex="-1"])';

// Bottom sheet with the courses in two groups (plan F1, ADR 0005).
// Rendered in a portal on <body> so it covers the tab bar. Only mounted while open.
export default function CourseSheet({ onClose, returnFocusTo }: Props) {
  const { t } = useI18n();
  const { courses, course, setCourse } = useCourse();
  const dialogRef = useRef<HTMLDivElement>(null);
  const closeRef = useRef<HTMLButtonElement>(null);
  const titleId = useId();

  // Escape closes, Tab stays inside the sheet, body scroll is locked while open.
  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        event.preventDefault();
        onClose();
        return;
      }
      const dialog = dialogRef.current;
      if (event.key !== 'Tab' || !dialog) return;
      const items = Array.from(dialog.querySelectorAll<HTMLElement>(FOCUSABLE));
      const first = items[0];
      const last = items[items.length - 1];
      if (!first || !last) return;
      const active = document.activeElement;
      const outside = !dialog.contains(active);
      if (event.shiftKey && (active === first || outside)) {
        event.preventDefault();
        last.focus();
      } else if (!event.shiftKey && (active === last || outside)) {
        event.preventDefault();
        first.focus();
      }
    };

    // Captured now: the trigger is mounted before the sheet, and the cleanup needs it after unmount.
    const trigger = returnFocusTo.current;
    document.addEventListener('keydown', onKeyDown);
    document.body.classList.add('course-sheet-open');
    closeRef.current?.focus();
    return () => {
      document.removeEventListener('keydown', onKeyDown);
      document.body.classList.remove('course-sheet-open');
      trigger?.focus();
    };
  }, [onClose, returnFocusTo]);

  const choose = (next: Course) => {
    setCourse(next);
    onClose();
  };

  const programming = courses.filter((item) => item.kind === 'PROGRAMMING');
  const language = courses.filter((item) => item.kind === 'LANGUAGE');

  return createPortal(
    <div className="course-layer">
      <div className="course-backdrop" aria-hidden="true" onClick={onClose} />
      <div ref={dialogRef} className="course-sheet" role="dialog" aria-modal="true" aria-labelledby={titleId}>
        <div className="course-sheet-head">
          <h2 id={titleId} className="course-sheet-title">{t('course.sheetTitle')}</h2>
          <button ref={closeRef} type="button" className="course-close" aria-label={t('course.close')} onClick={onClose}>
            <XIcon size={22} />
          </button>
        </div>
        {programming.length > 0 && (
          <CourseGroup title={t('course.groupProgramming')} items={programming} current={course} onChoose={choose} />
        )}
        {language.length > 0 && (
          <CourseGroup title={t('course.groupLanguage')} items={language} current={course} onChoose={choose} />
        )}
      </div>
    </div>,
    document.body,
  );
}

type GroupProps = {
  title: string;
  items: Course[];
  current: Course | null;
  onChoose: (course: Course) => void;
};

function CourseGroup({ title, items, current, onChoose }: GroupProps) {
  return (
    <section className="course-group">
      <h3 className="course-group-title">{title}</h3>
      <ul className="course-list">
        {items.map((item) => {
          const isCurrent = item.slug === current?.slug;
          return (
            <li key={item.slug}>
              <button
                type="button"
                className="course-row"
                aria-current={isCurrent ? 'true' : undefined}
                onClick={() => onChoose(item)}
              >
                <CourseBadge course={item} />
                <span className="course-row-title">{item.title}</span>
                {isCurrent && <CheckIcon size={22} className="course-row-check" />}
              </button>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
