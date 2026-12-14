import { useId } from 'react';

// A per-instance id that is safe inside SVG url(#...) references. React's useId() may contain
// characters such as ':' or '«»'; only letters, digits, '_' and '-' are kept (still unique,
// because React ids differ in their alphanumeric part).
export function useSvgId(prefix: string): string {
  return `${prefix}-${useId().replace(/[^A-Za-z0-9_-]/g, '')}`;
}
