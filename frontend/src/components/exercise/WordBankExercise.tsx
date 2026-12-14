import type { TranslationDirection } from '../../api';
import { useI18n } from '../../i18n';
import TappableText from '../TappableText';
import { Byte, type ByteMood } from '../mascot';
import './exercise.css';

type Props = {
  // The source sentence to translate.
  prompt: string;
  direction: TranslationDirection;
  // Shuffled tiles from the backend: correct words and decoys, deliberately not told apart.
  bank: string[];
  // Indexes into bank of the placed tiles, in answer order.
  placed: number[];
  // True after checking (or while checking): tiles can no longer move.
  locked: boolean;
  mood: ByteMood;
  onChange: (placed: number[]) => void;
};

// WORD_BANK exercise (ADR 0008): build the translation from word tiles. Tapping a bank tile appends
// it to the answer; tapping a placed tile returns it. A placed tile leaves an empty slot in the bank,
// so the other tiles do not jump. Graded by the backend from the joined words.
export default function WordBankExercise({ prompt, direction, bank, placed, locked, mood, onChange }: Props) {
  // lang: the hint inside the answer row is in the interface language, the tiles are not.
  const { t, lang } = useI18n();
  const toEnglish = direction === 'RU_EN';
  const tileLang = toEnglish ? 'en' : 'ru';
  // Indexes outside the bank (e.g. a language switch sent a different bank) are ignored.
  const shown = placed.filter((i) => i >= 0 && i < bank.length);
  const used = new Set(shown);

  const place = (i: number) => {
    if (!locked && !used.has(i)) onChange([...shown, i]);
  };
  const unplace = (i: number) => {
    if (!locked) onChange(shown.filter((x) => x !== i));
  };

  return (
    <>
      <p className="quiz-label">
        {toEnglish ? t('exercise.translateToEnglish') : t('exercise.translateToRussian')}
      </p>
      <div className="quiz-prompt-row">
        <Byte mood={mood} size={70} className="quiz-byte" />
        <h1 className="quiz-prompt exercise-source" lang={toEnglish ? 'ru' : 'en'}>
          <TappableText text={prompt} />
        </h1>
      </div>

      <div className="exercise-wb-answer-row">
        <ul className="exercise-wb-answer" aria-label={t('exercise.yourAnswer')} lang={tileLang}>
          {shown.length === 0 && (
            <li className="exercise-wb-empty" lang={lang}>{t('exercise.wordBankHint')}</li>
          )}
          {shown.map((i) => (
            <li key={i}>
              <button type="button" className="exercise-tile" disabled={locked} onClick={() => unplace(i)}>
                {bank[i]}
              </button>
            </li>
          ))}
        </ul>
        {/* Always rendered so the bank does not move; hidden (and unfocusable) while there is nothing to clear. */}
        <button
          type="button"
          className={shown.length > 0 && !locked ? 'exercise-link-btn' : 'exercise-link-btn is-hidden'}
          onClick={() => onChange([])}
        >
          {t('exercise.clearAll')}
        </button>
      </div>

      <ul className="exercise-wb-bank" aria-label={t('exercise.wordBankHint')} lang={tileLang}>
        {bank.map((word, i) => (
          <li key={i}>
            {used.has(i) ? (
              // Empty slot of the same width; hidden from assistive technology.
              <span className="exercise-tile is-slot" aria-hidden="true">{word}</span>
            ) : (
              <button type="button" className="exercise-tile" disabled={locked} onClick={() => place(i)}>
                {word}
              </button>
            )}
          </li>
        ))}
      </ul>
    </>
  );
}
