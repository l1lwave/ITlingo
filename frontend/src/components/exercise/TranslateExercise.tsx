import { useId, type KeyboardEvent } from 'react';
import { MAX_ANSWER_LENGTH, type TranslationDirection } from '../../api';
import { useI18n } from '../../i18n';
import TappableText from '../TappableText';
import { Byte, type ByteMood } from '../mascot';
import './exercise.css';

type Props = {
  // The source sentence to translate.
  prompt: string;
  direction: TranslationDirection;
  text: string;
  // True after checking: the answer can no longer be edited.
  readOnly: boolean;
  mood: ByteMood;
  onChange: (text: string) => void;
  // Ctrl/Cmd+Enter; plain Enter only inserts a line break, the check button submits.
  onSubmit: () => void;
};

// TRANSLATE exercise (ADR 0007): direction label, the source sentence and a text field. Grading is
// done by the backend; the answer is submitted with the quiz check button.
export default function TranslateExercise({ prompt, direction, text, readOnly, mood, onChange, onSubmit }: Props) {
  const { t } = useI18n();
  const labelId = useId();
  const toEnglish = direction === 'RU_EN';

  const onKeyDown = (e: KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) {
      e.preventDefault();
      if (!readOnly) onSubmit();
    }
  };

  return (
    <>
      <p className="quiz-label" id={labelId}>
        {toEnglish ? t('exercise.translateToEnglish') : t('exercise.translateToRussian')}
      </p>
      <div className="quiz-prompt-row">
        <Byte mood={mood} size={70} className="quiz-byte" />
        <h1 className="quiz-prompt exercise-source" lang={toEnglish ? 'ru' : 'en'}>
          <TappableText text={prompt} />
        </h1>
      </div>

      <textarea
        className="exercise-answer"
        aria-labelledby={labelId}
        lang={toEnglish ? 'en' : 'ru'}
        rows={3}
        maxLength={MAX_ANSWER_LENGTH}
        placeholder={t('exercise.yourAnswerPlaceholder')}
        autoCapitalize="off"
        autoCorrect="off"
        autoComplete="off"
        spellCheck={false}
        readOnly={readOnly}
        value={text}
        onChange={(e) => onChange(e.target.value)}
        onKeyDown={onKeyDown}
      />
    </>
  );
}
