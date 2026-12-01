import { useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { loadSession, saveSession, type Session } from './api';
import LoginPage from './pages/LoginPage';
import TopicsPage from './pages/TopicsPage';
import QuizPage from './pages/QuizPage';
import { LanguageSwitch, useI18n } from './i18n';

export default function App() {
  const [session, setSession] = useState<Session | null>(loadSession);
  const navigate = useNavigate();
  const { t } = useI18n();

  const handleSession = (next: Session | null) => {
    saveSession(next);
    setSession(next);
  };

  const logout = () => {
    handleSession(null);
    navigate('/login');
  };

  // Signed out: only the full-screen login route, without the top bar and the <main> wrapper.
  if (!session) {
    return (
      <Routes>
        <Route path="/login" element={<LoginPage onLogin={handleSession} />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    );
  }

  return (
    <div className="app">
      <header className="topbar">
        <Link to="/" className="brand">ITlingo</Link>
        {session ? (
          <div className="user">
            <span className="user-name">{session.name}</span>
            <LanguageSwitch variant="light" />
            <button className="btn-ghost" onClick={logout}>{t('app.logout')}</button>
          </div>
        ) : null}
      </header>

      <main>
        <Routes>
          <Route
            path="/login"
            element={session ? <Navigate to="/" replace /> : <LoginPage onLogin={handleSession} />}
          />
          <Route
            path="/"
            element={session ? <TopicsPage session={session} /> : <Navigate to="/login" replace />}
          />
          <Route
            path="/topics/:slug"
            element={session ? <QuizPage session={session} /> : <Navigate to="/login" replace />}
          />
        </Routes>
      </main>
    </div>
  );
}
