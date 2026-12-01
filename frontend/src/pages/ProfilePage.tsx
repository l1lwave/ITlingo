import type { Session } from '../api';
import { LanguageSwitch, useI18n } from '../i18n';
import { BoltIcon, Byte, FlameIcon } from '../components/mascot';
import { useStats } from '../components/nav';

type Props = { session: Session; onLogout: () => void };

const EMPTY = '–';

// Profile tab: who is signed in, streak and XP, interface language, log out.
export default function ProfilePage({ session, onLogout }: Props) {
  const { t } = useI18n();
  const { stats } = useStats();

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

      <button type="button" className="btn btn-ghost profile-logout" onClick={onLogout}>
        {t('app.logout')}
      </button>
    </section>
  );
}
