import { useEffect, useRef, useState } from 'react';
import type { AnswerResult } from '../../api';
import { useI18n } from '../../i18n';
import TappableText from '../TappableText';
import QuizOptions from '../lesson/QuizOptions';
import { Byte, type ByteMood } from '../mascot';
import { ReplayIcon, SpeakerIcon } from './ExerciseIcons';
import { speak, speechAvailable, stopSpeech } from './speech';
import './exercise.css';

type Props = {
  prompt: string;
  // English passage read aloud; shown as text only when speech is unavailable or after checking.
  audioText: string;
  options: string[];
  selected: number | null;
  result: AnswerResult | null;
  plainText: boolean;
  mood: ByteMood;
  onSelect: (index: number) => void;
};

// LISTEN exercise (ADR 0007): play the passage with speechSynthesis, then answer like a CHOICE
// question. The parent remounts it per question (key), so speech never carries over to the next one.
export default function ListenExercise({ prompt, audioText, options, selected, result, plainText, mood, onSelect }: Props) {
  const { t } = useI18n();
  const [available] = useState(speechAvailable);
  const [played, setPlayed] = useState(false);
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
  const play = () => {
    setPlayed(true);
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
    );
  };

  return (
    <>
      <p className="quiz-label">{t('quiz.question')}</p>

      {available ? (
        <div className={speaking ? 'exercise-listen is-speaking' : 'exercise-listen'}>
          <button type="button" className="exercise-play" onClick={play} aria-label={t('exercise.play')}>
            <SpeakerIcon size={34} />
          </button>
          <div className="exercise-listen-body">
            <p className="exercise-hint">{t('exercise.listenHint')}</p>
            {played && (
              <button type="button" className="exercise-replay" onClick={play}>
                <ReplayIcon size={18} />
                {t('exercise.replay')}
              </button>
            )}
          </div>
        </div>
      ) : (
        <p className="exercise-passage" lang="en">
          <TappableText text={audioText} />
        </p>
      )}

      <div className="quiz-prompt-row">
        <Byte mood={mood} size={70} className="quiz-byte" />
        <h1 className="quiz-prompt">
          <TappableText text={prompt} />
        </h1>
      </div>

      <QuizOptions options={options} selected={selected} result={result} plainText={plainText} onSelect={onSelect} />

      {available && result && (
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
