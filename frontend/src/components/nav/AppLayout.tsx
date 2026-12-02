import { Outlet } from 'react-router-dom';
import BottomNav from './BottomNav';
import TopStats from './TopStats';
import './nav.css';

// Signed-in screens with navigation: stats on top, the page, the tab bar fixed at the bottom.
// Full-screen routes (the quiz) are rendered outside this layout. The course is provided in App.tsx.
export default function AppLayout() {
  return (
    <div className="shell">
      <TopStats />
      <main className="shell-main">
        <Outlet />
      </main>
      <BottomNav />
    </div>
  );
}
