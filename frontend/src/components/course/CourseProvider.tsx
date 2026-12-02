import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { api, type Course } from '../../api';
import { useI18n, type Lang } from '../../i18n';
import { CourseContext, type CourseStatus, type CourseValue } from './courseContext';

type Props = { children: ReactNode };

// Courses fetched for one language. courses is null when the request failed or returned nothing.
type Loaded = { lang: Lang; courses: Course[] | null };

const COURSE_STORAGE_KEY = 'itlingo.course';

// One shared empty list, so the context value does not change on every render while loading.
const NO_COURSES: Course[] = [];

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
  const [loaded, setLoaded] = useState<Loaded | null>(null);
  const [storedSlug, setStoredSlug] = useState<string | null>(readStoredSlug);

  // A response for a previous language that arrives late is ignored. A later successful load
  // for the current language returns the status to 'ready' (course mode).
  useEffect(() => {
    let cancelled = false;
    api
      .courses(lang)
      .then((next) => {
        if (!cancelled) setLoaded({ lang, courses: next.length > 0 ? next : null });
      })
      .catch(() => {
        if (!cancelled) setLoaded({ lang, courses: null });
      });
    return () => {
      cancelled = true;
    };
  }, [lang]);

  // Undefined while the current language is still loading.
  const current = loaded && loaded.lang === lang ? loaded.courses : undefined;
  const status: CourseStatus = current === undefined ? 'loading' : current === null ? 'unavailable' : 'ready';
  const courses = current ?? NO_COURSES;
  // A stored slug that is not in the list (or no slug at all) falls back to the first course.
  const course = current ? (current.find((item) => item.slug === storedSlug) ?? current[0] ?? null) : null;

  const setCourse = useCallback((next: Course) => {
    storeSlug(next.slug);
    setStoredSlug(next.slug);
  }, []);

  const value = useMemo<CourseValue>(
    () => ({ status, courses, course, setCourse }),
    [status, courses, course, setCourse],
  );

  return <CourseContext.Provider value={value}>{children}</CourseContext.Provider>;
}
