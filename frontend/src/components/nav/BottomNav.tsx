import { NavLink } from 'react-router-dom';
import { useI18n } from '../../i18n';
import { HomeIcon, UserIcon } from '../mascot';

// Tab bar with Path and Profile. NavLink sets aria-current="page" on the active tab,
// which is also what the CSS styles.
export default function BottomNav() {
  const { t } = useI18n();

  return (
    <nav className="bottom-nav" aria-label={t('nav.label')}>
      <ul className="bottom-nav-list">
        <li>
          <NavLink to="/" end className="bottom-nav-link">
            <HomeIcon size={28} />
            <span className="sr-only">{t('nav.path')}</span>
          </NavLink>
        </li>
        <li>
          <NavLink to="/profile" className="bottom-nav-link">
            <UserIcon size={28} />
            <span className="sr-only">{t('nav.profile')}</span>
          </NavLink>
        </li>
      </ul>
    </nav>
  );
}
