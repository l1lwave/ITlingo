import { useI18n } from '../../i18n';
import { CourseSwitcher } from '../course';
import { BoltIcon, FlameIcon } from '../mascot';
import { useStats } from './statsContext';

const EMPTY = '–';

// Top of the signed-in screens: course switcher on the left (ADR 0005), streak and XP on the right.
export default function TopStats() {
  const { t } = useI18n();
  const { stats } = useStats();
  const streak = stats?.streakDays ?? EMPTY;
  const xp = stats?.xp ?? EMPTY;

  return (
    <header className="top-stats">
      <div className="top-stats-inner">
        <CourseSwitcher />
        <div className="top-stats-values">
          <span className="stat-chip stat-chip-streak" role="img" aria-label={t('topics.streakLabel', { days: streak })}>
            <FlameIcon size={22} />
            {streak}
          </span>
          <span className="stat-chip stat-chip-xp" role="img" aria-label={t('topics.xpLabel', { xp })}>
            <BoltIcon size={22} />
            {xp}
          </span>
        </div>
      </div>
    </header>
  );
}
