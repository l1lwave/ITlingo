// Signed-in layout and shared stats (ADR 0004).
//   import { useStats } from '../components/nav';
//   const { stats, refreshStats } = useStats();
//   await refreshStats();   // after an answer; resolves with the new Stats or null on error
export { default as AppLayout } from './AppLayout';
export { default as BottomNav } from './BottomNav';
export { default as StatsProvider } from './StatsProvider';
export { default as TopStats } from './TopStats';
export { useStats, type StatsValue } from './statsContext';
