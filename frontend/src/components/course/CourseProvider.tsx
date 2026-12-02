import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { api, type Course } from '../../api';
import { useI18n } from '../../i18n';
import { CourseContext, type CourseValue } from './courseContext';

type Props = { children: ReactNode };

const COURSE_STORAGE_KEY = 'itlingo.course';

// Storage can throw (private mode, disabled storage); then the choice lasts for this page only.
function readStoredSlug(): string | null {
  try {
    return localStorage.getItem(COURSE_STORAGE_KEY);
  } catch {
    return null;
  }
}

function storeSlug(slug: string): void {
  try {
    localStorage.setItem(COURSE_STORAGE_KEY, slug);
  } catch {
    // Storage unavailable: the choice is kept in memory until reload.
  }
}

// Loads the courses for the interface language and keeps the chosen course.
// Render it inside the signed-in layout (components/nav/AppLayout.tsx).
export default function CourseProvider({ children }: Props) {
  const { lang } = useI18n();
  const [courses, setCourses] = useState<Course[]>([]);
  const [storedSlug, setStoredSlug] = useState<string | null>(readStoredSlug);

  // A response for a previous language that arrives late is ignored.
  useEffect(() => {
    let cancelled = false;
    api
      .courses(lang)
      .then((next) => {
        if (!cancelled) setCourses(next);
      })
      .catch(() => {
        if (!cancelled) setCourses([]);
      });
    return () => {
      cancelled = true;
    };
  }, [lang]);

  // A stored slug that is not in the list (or no slug at all) falls back to the first course.
  const course = courses.find((item) => item.slug === storedSlug) ?? courses[0] ?? null;

  const setCourse = useCallback((next: Course) => {
    storeSlug(next.slug);
    setStoredSlug(next.slug);
  }, []);

  const value = useMemo<CourseValue>(() => ({ courses, course, setCourse }), [courses, course, setCourse]);

  return <CourseContext.Provider value={value}>{children}</CourseContext.Provider>;
}
