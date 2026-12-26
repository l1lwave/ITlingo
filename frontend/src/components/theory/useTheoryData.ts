import { useCallback, useEffect, useLayoutEffect, useRef, useState } from 'react';
import { ApiError } from '../../api';

type Result<T> = { key: string; data?: T; failed: boolean; notFound: boolean };

// Loads one theory resource for a key (a course, or a course and chapter). Returns the data only for
// the current key, so a previous chapter never shows while the next one loads. retry() starts the load
// again. The loader is kept in a ref, so a new closure on every render does not start a new request.
// notFound is true when the backend answered 404 (unknown course or chapter); other errors are failed.
export function useTheoryData<T>(key: string, load: () => Promise<T>) {
  const [attempt, setAttempt] = useState(0);
  const [result, setResult] = useState<Result<T> | null>(null);
  const loader = useRef(load);

  useLayoutEffect(() => {
    loader.current = load;
  });

  useEffect(() => {
    let active = true;
    loader.current().then(
      (data) => {
        if (active) setResult({ key, data, failed: false, notFound: false });
      },
      (error: unknown) => {
        const notFound = error instanceof ApiError && error.status === 404;
        if (active) setResult({ key, failed: true, notFound });
      },
    );
    return () => {
      active = false;
    };
  }, [key, attempt]);

  const retry = useCallback(() => {
    setResult(null);
    setAttempt((n) => n + 1);
  }, []);

  const current = result?.key === key ? result : null;
  return {
    data: current && !current.failed ? (current.data ?? null) : null,
    failed: current?.failed === true,
    notFound: current?.notFound === true,
    retry,
  };
}
