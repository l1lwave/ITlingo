// Route paths of the theory screens (App.tsx: /theory, /theory/:course, /theory/:course/:chapter).
export function coursePath(course: string): string {
  return `/theory/${encodeURIComponent(course)}`;
}

// Chapter reader; an optional anchor becomes the #fragment that the reader scrolls to.
export function chapterPath(course: string, chapter: string, anchor?: string | null): string {
  const hash = anchor ? `#${encodeURIComponent(anchor)}` : '';
  return `${coursePath(course)}/${encodeURIComponent(chapter)}${hash}`;
}
