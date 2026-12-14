import { useState } from 'react';
import { Navigate, Route, Routes, useNavigate } from 'react-router-dom';
// Inter Variable for the whole app (the login screen uses it too).
import '@fontsource-variable/inter';
import { loadSession, saveSession, type Session } from './api';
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
import { AppLayout, StatsProvider } from './components/nav';
import { CourseProvider } from './components/course';

export default function App() {
  const [session, setSession] = useState<Session | null>(loadSession);
  const navigate = useNavigate();

  const handleSession = (next: Session | null) => {
    saveSession(next);
    setSession(next);
  };

  const logout = () => {
    handleSession(null);
    navigate('/login');
  };

  // Signed out: only the full-screen login route.
  if (!session) {
    return (
      <Routes>
        <Route path="/login" element={<LoginPage onLogin={handleSession} />} />
        <Route path="/privacy" element={<PrivacyPage />} />
        <Route path="/terms" element={<TermsPage />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  // Signed in: stats and the course are shared by every screen, the quiz included.
  // Keyed by token so a new session starts fresh.
  return (
    <StatsProvider key={session.token} token={session.token}>
      <CourseProvider>
        <Routes>
          <Route element={<AppLayout />}>
            <Route path="/" element={<TopicsPage session={session} />} />
            <Route path="/profile" element={<ProfilePage session={session} onLogout={logout} />} />
            <Route path="/practice" element={<PracticePage session={session} />} />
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
                <QuizPage session={session} />
              </main>
            }
          />
          {/* Practice screens are full screen too, like the lesson. */}
          <Route
            path="/practice/mistakes"
            element={
              <main>
                <MistakesPage session={session} />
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
        </Routes>
      </CourseProvider>
    </StatsProvider>
  );
}
