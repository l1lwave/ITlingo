import type { AnswerResult } from '../../api';
import TappableText from '../TappableText';
import { CheckIcon, XIcon } from '../mascot';

type Props = {
  options: string[];
  selected: number | null;
  // Set after checking; locks the options and marks the correct and the picked wrong one.
  result: AnswerResult | null;
  // True for English-for-IT courses: the option text uses the UI font instead of monospace.
  plainText: boolean;
  onSelect: (index: number) => void;
};

// Option cards of the quiz (mock screen 2). Pure presentation.
// The option text is a TappableText (F3): tapping a word shows its translation and stops the
// click there, so it never selects the option. After checking, the options are locked with
// aria-disabled instead of the disabled attribute: browsers swallow clicks on the children of a
// disabled button, which would make the words untappable after answering.
export default function QuizOptions({ options, selected, result, plainText, onSelect }: Props) {
  const locked = result !== null;
  return (
    <ul className="quiz-options">
      {options.map((opt, i) => {
        const isCorrect = result !== null && i === result.correctIndex;
        const isWrong = result !== null && !result.correct && i === selected;
        const isSelected = result === null && i === selected;
        const classes = [
          'quiz-option',
          plainText && 'quiz-option--text',
          isSelected && 'is-selected',
          isCorrect && 'is-correct',
          isWrong && 'is-wrong',
        ]
          .filter(Boolean)
          .join(' ');
        // The mark repeats the colour state with a shape: check, cross or number.
        const mark = isCorrect ? <CheckIcon size={18} /> : isWrong ? <XIcon size={18} /> : i + 1;
        return (
          <li key={i}>
            <button
              type="button"
              className={classes}
              aria-disabled={locked}
              aria-pressed={selected === i}
              onClick={() => {
                if (!locked) onSelect(i);
              }}
            >
              <span className="quiz-option-mark" aria-hidden="true">{mark}</span>
              <span className="quiz-option-text">
                <TappableText text={opt} nested />
              </span>
            </button>
          </li>
        );
      })}
    </ul>
  );
}
