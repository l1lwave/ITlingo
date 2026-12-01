import { createContext, useContext } from 'react';
import type { Stats } from '../../api';

export type StatsValue = {
  // Latest XP and streak of the signed-in user; null until the first load succeeds.
  stats: Stats | null;
  // Reloads GET /api/me/stats and resolves with the new values (null if the request failed).
  // Call it after an answer so TopStats and the profile show the new numbers.
  refreshStats: () => Promise<Stats | null>;
};

export const StatsContext = createContext<StatsValue | null>(null);

// XP and streak shared by TopStats, ProfilePage and the lesson screens.
//   const { stats, refreshStats } = useStats();
export function useStats(): StatsValue {
  const value = useContext(StatsContext);
  if (!value) {
    throw new Error('useStats() must be used inside <StatsProvider> (see src/App.tsx).');
  }
  return value;
}
