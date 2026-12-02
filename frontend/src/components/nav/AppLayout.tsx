import { Outlet } from 'react-router-dom';
import { CourseProvider } from '../course';
import BottomNav from './BottomNav';
import TopStats from './TopStats';
import './nav.css';

// Signed-in screens with navigation: stats on top, the page, the tab bar fixed at the bottom.
// Full-screen routes (the quiz) are rendered outside this layout. The course is shared here (ADR 0005).
export default function AppLayout() {
  return (
    <CourseProvider>
      <div className="shell">
        <TopStats />
        <main className="shell-main">
          <Outlet />
        </main>
        <BottomNav />
      </div>
    </CourseProvider>
  );
}
