import { NavLink } from 'react-router-dom';
import { useI18n } from '../../i18n';
import { BookIcon, HomeIcon, TargetIcon, UserIcon } from '../mascot';

// Tab bar with Path, Practice, Theory and Profile. NavLink sets aria-current="page" on the active tab,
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
          <NavLink to="/practice" className="bottom-nav-link">
            <TargetIcon size={28} />
            <span className="sr-only">{t('nav.practice')}</span>
          </NavLink>
        </li>
        <li>
          <NavLink to="/theory" className="bottom-nav-link">
            <BookIcon size={28} />
            <span className="sr-only">{t('nav.theory')}</span>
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
