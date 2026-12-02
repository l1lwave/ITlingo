import { createContext, useContext } from 'react';
import type { Course } from '../../api';

export type CourseValue = {
  // Courses for the current interface language; empty until loaded (or if loading failed).
  courses: Course[];
  // The chosen course, or the first one when nothing valid is stored; null while courses are empty.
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
