import { createContext, useContext } from 'react';
import type { Course } from '../../api';

// loading: courses for the current language are being fetched.
// ready: at least one course is available. unavailable: the request failed or returned no course;
// the app then works as before courses existed (all topics, no switcher).
export type CourseStatus = 'loading' | 'ready' | 'unavailable';

export type CourseValue = {
  status: CourseStatus;
  // Courses for the current interface language; empty unless status is 'ready'.
  courses: Course[];
  // The chosen course, or the first one when nothing valid is stored; null unless status is 'ready'.
  course: Course | null;
  // Chooses a course and remembers it on this device.
  setCourse: (course: Course) => void;
};

export const CourseContext = createContext<CourseValue | null>(null);

// Courses and the chosen one (ADR 0005).
//   const { courses, course, setCourse } = useCourse();
export function useCourse(): CourseValue {
  const value = useContext(CourseContext);
  if (!value) {
    throw new Error('useCourse() must be used inside <CourseProvider> (see components/nav/AppLayout.tsx).');
  }
  return value;
}
