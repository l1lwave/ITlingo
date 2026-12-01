import { useState } from 'react';
import { useI18n, type Lang } from '../../i18n';
import { Byte, CheckIcon, Flame } from '../mascot';
import './lesson.css';

type Props = {
  streak: number;
  onContinue: () => void;
};

type Day = { label: string; today: boolean; done: boolean; start: boolean; end: boolean };

// Monday to Sunday of the current week. A day is done when it lies in the streak that ends today
// (today - streak + 1 .. today). Weekday names come from Intl, so they follow the interface language.
function weekDays(lang: Lang, streak: number, today: Date): Day[] {
  const todayIndex = (today.getDay() + 6) % 7; // Monday = 0
  const format = new Intl.DateTimeFormat(lang, { weekday: 'short' });
  const offsets = Array.from({ length: 7 }, (_, i) => i - todayIndex); // days from today
  const done = offsets.map((offset) => offset <= 0 && offset > -streak);
  return offsets.map((offset, i) => ({
    label: format.format(new Date(today.getFullYear(), today.getMonth(), today.getDate() + offset)),
    today: offset === 0,
    done: done[i],
    // Ends of a run of done days get rounded caps, so consecutive days form one pill.
    start: done[i] && (i === 0 || !done[i - 1]),
    end: done[i] && (i === 6 || !done[i + 1]),
  }));
}

// Mock screen 3: the streak grew during this lesson. Byte is decorative; the h1 names the screen.
export default function StreakScreen({ streak, onContinue }: Props) {
  const { lang, t } = useI18n();
  // The day is fixed when the screen opens; it does not change while the user looks at it.
  const [today] = useState(() => new Date());
  const days = weekDays(lang, streak, today);

  return (
    <section className="streak-screen">
      <div className="streak-hero">
        <Flame width={230} animated className="streak-flame" />
        <Byte mood="cool" size={170} animated className="streak-byte" />
      </div>
      <p className="streak-number" aria-hidden="true">{streak}</p>
      <h1 className="streak-title">{t('streak.title', { n: streak })}</h1>
      <p className="streak-hint">{t('streak.hint')}</p>

      <ol className="streak-week">
        {days.map((day, i) => {
          const classes = [
            'streak-day',
            day.today && 'is-today',
            day.done && 'is-done',
            day.start && 'is-start',
            day.end && 'is-end',
          ]
            .filter(Boolean)
            .join(' ');
          return (
            <li key={i} className={classes}>
              <span className="streak-label">{day.label}</span>
              <span className="streak-cell">
                <span className="streak-band" aria-hidden="true" />
                <span className="streak-dot">{day.done && <CheckIcon size={18} />}</span>
              </span>
            </li>
          );
        })}
      </ol>

      <div className="lesson-footer">
        <button type="button" className="btn btn-teal" onClick={onContinue}>
          {t('streak.continue')}
        </button>
      </div>
    </section>
  );
}
