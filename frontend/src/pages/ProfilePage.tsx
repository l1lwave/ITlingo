import { useState } from 'react';
import type { Session } from '../session';
import { LanguageSwitch, useI18n } from '../i18n';
import { BoltIcon, Byte, FlameIcon } from '../components/mascot';
import { useStats } from '../components/nav';

type Props = { session: Session; onLogout: () => Promise<void> };

const EMPTY = '–';

// Profile tab: who is signed in, streak and XP, interface language, log out.
export default function ProfilePage({ session, onLogout }: Props) {
  const { t } = useI18n();
  const { stats } = useStats();
  const [leaving, setLeaving] = useState(false);

  // Signing out waits for the backend to remove the cookie; the page goes away when it is done.
  const logout = () => {
    setLeaving(true);
    void onLogout();
  };

  return (
    <section className="profile" aria-labelledby="profile-title">
      <h1 id="profile-title" className="profile-title">{t('profile.title')}</h1>

      <div className="profile-head">
        <Byte mood="wave" size={112} label={t('mascot.label')} />
        <div className="profile-who">
          <p className="profile-name">{session.name}</p>
          <p className="profile-email">{session.email}</p>
        </div>
      </div>

      <dl className="profile-stats">
        <div className="profile-stat profile-stat-streak">
          <dt>{t('profile.streak')}</dt>
          <dd>
            <FlameIcon size={22} />
            {stats?.streakDays ?? EMPTY}
          </dd>
        </div>
        <div className="profile-stat profile-stat-xp">
          <dt>{t('profile.xp')}</dt>
          <dd>
            <BoltIcon size={22} />
            {stats ? `${stats.xp} XP` : EMPTY}
          </dd>
        </div>
      </dl>

      <div className="profile-row">
        <span className="profile-row-label">{t('profile.language')}</span>
        <LanguageSwitch variant="dark" />
      </div>

      <button
        type="button"
        className="btn btn-ghost profile-logout"
        disabled={leaving}
        aria-busy={leaving}
        onClick={logout}
      >
        {t('app.logout')}
      </button>
    </section>
  );
}
