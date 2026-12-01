import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react';
import { api, type Stats } from '../../api';
import { StatsContext, type StatsValue } from './statsContext';

type Props = { token: string; children: ReactNode };

// Loads the user's stats once per session and lets pages refresh them (see useStats()).
// Render it with key={token} so a new session never shows the previous user's numbers.
export default function StatsProvider({ token, children }: Props) {
  const [stats, setStats] = useState<Stats | null>(null);
  // Number of the latest request; an older response that arrives later is ignored.
  const latestRequest = useRef(0);

  const refreshStats = useCallback(async () => {
    const request = ++latestRequest.current;
    try {
      const next = await api.stats(token);
      if (request === latestRequest.current) setStats(next);
      return next;
    } catch {
      // The header keeps the last known numbers (or "–"); pages show their own errors.
      return null;
    }
  }, [token]);

  // First load for this session. A response that arrives after unmount or after a newer
  // refreshStats() call is dropped.
  useEffect(() => {
    let cancelled = false;
    const request = ++latestRequest.current;
    api.stats(token)
      .then((next) => {
        if (!cancelled && request === latestRequest.current) setStats(next);
      })
      .catch(() => {
        // Same as refreshStats(): keep "–" until a later refresh succeeds.
      });
    return () => {
      cancelled = true;
    };
  }, [token]);

  const value = useMemo<StatsValue>(() => ({ stats, refreshStats }), [stats, refreshStats]);

  return <StatsContext.Provider value={value}>{children}</StatsContext.Provider>;
}
