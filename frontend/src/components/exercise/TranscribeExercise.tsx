import { useEffect, useId, useRef, useState, type KeyboardEvent } from 'react';
import { MAX_ANSWER_LENGTH } from '../../api';
import { useI18n } from '../../i18n';
import TappableText from '../TappableText';
import { Byte, type ByteMood } from '../mascot';
import { SpeakerIcon } from './ExerciseIcons';
import { SLOW_RATE, speak, speechAvailable, stopSpeech } from './speech';
import './exercise.css';

type Props = {
  prompt: string;
  // English text read aloud; shown only in the transcript after checking.
  audioText: string;
  text: string;
  // True after checking (or while checking): the answer can no longer be edited.
  readOnly: boolean;
  // True once the result is shown: the transcript appears.
  checked: boolean;
  mood: ByteMood;
  onChange: (text: string) => void;
  // Ctrl/Cmd+Enter; plain Enter only inserts a line break, the check button submits.
  onSubmit: () => void;
};

// TRANSCRIBE exercise (ADR 0008): play the English text (normal or slow), type what was heard.
// Graded by the backend like TRANSLATE. The parent remounts it per question (key), so speech
// never carries over to the next one.
export default function TranscribeExercise({ prompt, audioText, text, readOnly, checked, mood, onChange, onSubmit }: Props) {
  const { t } = useI18n();
  const labelId = useId();
  const [available] = useState(speechAvailable);
  const [speaking, setSpeaking] = useState(false);
  // The utterance in progress; callbacks of a cancelled one (or after unmount) are ignored.
  const current = useRef<SpeechSynthesisUtterance | null>(null);

  useEffect(
    () => () => {
      current.current = null;
      stopSpeech();
    },
    [],
  );

  // Started only from a tap: browsers (iOS Safari in particular) block speech without a gesture.
  const play = (rate?: number) => {
    speak(
      audioText,
      (utterance) => {
        current.current = utterance;
        setSpeaking(true);
      },
      (utterance) => {
        if (current.current === utterance) {
          current.current = null;
          setSpeaking(false);
        }
      },
      rate,
    );
  };

  const onKeyDown = (e: KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) {
      e.preventDefault();
      if (!readOnly) onSubmit();
    }
  };

  return (
    <>
      <p className="quiz-label">{t('quiz.question')}</p>
      <div className="quiz-prompt-row">
        <Byte mood={mood} size={70} className="quiz-byte" />
        {/* The backend prompt ("Type what you hear") also labels the answer field. */}
        <h1 className="quiz-prompt" id={labelId}>
          <TappableText text={prompt} />
        </h1>
      </div>

      {available ? (
        <div className={speaking ? 'exercise-listen is-speaking' : 'exercise-listen'}>
          <button type="button" className="exercise-play" onClick={() => play()} aria-label={t('exercise.play')}>
            <SpeakerIcon size={34} />
          </button>
          <div className="exercise-listen-body">
            <button type="button" className="exercise-replay" onClick={() => play(SLOW_RATE)}>
              <SpeakerIcon size={18} />
              {t('exercise.playSlow')}
            </button>
          </div>
        </div>
      ) : (
        <p className="exercise-passage exercise-no-speech">{t('exercise.noSpeech')}</p>
      )}

      <textarea
        className="exercise-answer"
        aria-labelledby={labelId}
        lang="en"
        rows={3}
        maxLength={MAX_ANSWER_LENGTH}
        placeholder={t('exercise.typeWhatYouHear')}
        autoCapitalize="off"
        autoCorrect="off"
        autoComplete="off"
        spellCheck={false}
        readOnly={readOnly}
        value={text}
        onChange={(e) => onChange(e.target.value)}
        onKeyDown={onKeyDown}
      />

      {checked && (
        <details className="exercise-transcript">
          <summary>{t('exercise.transcript')}</summary>
          <p lang="en">
            <TappableText text={audioText} />
          </p>
        </details>
      )}
    </>
  );
}
