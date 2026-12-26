import { useEffect, useSyncExternalStore } from 'react';
import { Navigate, Outlet, Route, Routes, useLocation } from 'react-router-dom';
// Inter Variable for the whole app (the login screen uses it too).
import '@fontsource-variable/inter';
import { api } from './api';
import { clearReturnTo, getAuth, startSession, subscribeAuth } from './session';
import LoginPage from './pages/LoginPage';
import PrivacyPage from './pages/PrivacyPage';
import TermsPage from './pages/TermsPage';
import TopicsPage from './pages/TopicsPage';
import QuizPage from './pages/QuizPage';
import TopicSnakePage from './pages/TopicSnakePage';
import ProfilePage from './pages/ProfilePage';
import PracticePage from './pages/PracticePage';
import MistakesPage from './pages/MistakesPage';
import FlashcardsPage from './pages/FlashcardsPage';
import TheoryCoursesPage from './pages/TheoryCoursesPage';
import TheoryChaptersPage from './pages/TheoryChaptersPage';
import TheoryReaderPage from './pages/TheoryReaderPage';
import { AppLayout, StatsProvider } from './components/nav';
import { CourseProvider } from './components/course';

export default function App() {
  const { session, epoch, expired, signOutFailed, returnTo } = useSyncExternalStore(subscribeAuth, getAuth);
  const { pathname } = useLocation();

  // Signed in and past the login screen: returnTo has been used.
  const arrived = session !== null && pathname !== '/login';
  useEffect(() => {
    if (arrived) clearReturnTo();
  }, [arrived]);

  // A sign-out that the backend has not confirmed is tried again at start and when the connection is back.
  useEffect(() => {
    const retry = () => void api.retrySignOut();
    retry();
    window.addEventListener('online', retry);
    return () => window.removeEventListener('online', retry);
  }, []);

  // Signed out: only the full-screen login route.
  if (!session) {
    return (
      <Routes>
        <Route
          path="/login"
          element={
            <LoginPage
              onLogin={startSession}
              sessionExpired={expired}
              signOutFailed={signOutFailed}
              onRetrySignOut={api.retrySignOut}
            />
          }
        />
        <Route path="/privacy" element={<PrivacyPage />} />
        <Route path="/terms" element={<TermsPage />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  // Signed in: stats and the course are shared by every screen, the quiz included.
  // Keyed by epoch so a new session starts fresh.
  return (
    <Routes>
      {/* Outside the providers: public pages, so opening them sends no request for the user. */}
      <Route path="/privacy" element={<PrivacyPage signedIn />} />
      <Route path="/terms" element={<TermsPage signedIn />} />
      <Route path="/login" element={<Navigate to={returnTo} replace />} />
      <Route
        element={
          <StatsProvider key={epoch}>
            <CourseProvider>
              <Outlet />
            </CourseProvider>
          </StatsProvider>
        }
      >
        <Route element={<AppLayout />}>
          <Route path="/" element={<TopicsPage />} />
          <Route path="/profile" element={<ProfilePage session={session} onLogout={api.signOut} />} />
          <Route path="/practice" element={<PracticePage />} />
          {/* Theory (ADR 0013): inside the shell, so the tab bar stays visible while reading. */}
          <Route path="/theory" element={<TheoryCoursesPage />} />
          <Route path="/theory/:course" element={<TheoryChaptersPage />} />
          <Route path="/theory/:course/:chapter" element={<TheoryReaderPage />} />
        </Route>
        {/* The lesson is full screen: no stats row, no tab bar. */}
        {/* A topic opens on its question snake (F5); a node starts the lesson from that question. */}
        <Route
          path="/topics/:slug"
          element={
            <main>
              <TopicSnakePage />
            </main>
          }
        />
        <Route
          path="/topics/:slug/lesson"
          element={
            <main>
              <QuizPage />
            </main>
          }
        />
        {/* Practice screens are full screen too, like the lesson. */}
        <Route
          path="/practice/mistakes"
          element={
            <main>
              <MistakesPage />
            </main>
          }
        />
        <Route
          path="/practice/cards"
          element={
            <main>
              <FlashcardsPage />
            </main>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
