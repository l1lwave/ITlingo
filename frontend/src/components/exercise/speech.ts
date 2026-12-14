// Text-to-speech for LISTEN and TRANSCRIBE exercises (ADR 0007, ADR 0008) through the browser's speechSynthesis.
// Voices differ by device; an English voice is preferred, the utterance is tagged en-US anyway.

const RATE = 0.9;
// Slow playback of TRANSCRIBE (ADR 0008).
export const SLOW_RATE = 0.6;

export function speechAvailable(): boolean {
  return (
    typeof window !== 'undefined' &&
    'speechSynthesis' in window &&
    typeof window.SpeechSynthesisUtterance === 'function'
  );
}

// en-US first, then any other English voice; null lets the browser pick by the utterance language.
function englishVoice(voices: SpeechSynthesisVoice[]): SpeechSynthesisVoice | null {
  const tag = (voice: SpeechSynthesisVoice) => voice.lang.replace('_', '-').toLowerCase();
  return voices.find((v) => tag(v) === 'en-us') ?? voices.find((v) => tag(v).startsWith('en')) ?? null;
}

// Stops whatever is being spoken and starts the text. onStart runs before speaking starts, because
// some browsers (no voices, headless) fire onerror synchronously inside speak(). onDone runs when
// the utterance ends, fails or is cancelled. Call only from a user gesture (iOS Safari ignores
// speech otherwise).
export function speak(
  text: string,
  onStart: (utterance: SpeechSynthesisUtterance) => void,
  onDone: (utterance: SpeechSynthesisUtterance) => void,
  rate: number = RATE,
): void {
  const synth = window.speechSynthesis;
  synth.cancel();
  const utterance = new SpeechSynthesisUtterance(text);
  utterance.lang = 'en-US';
  const voice = englishVoice(synth.getVoices());
  if (voice) {
    utterance.voice = voice;
    utterance.lang = voice.lang;
  }
  utterance.rate = rate;
  utterance.onend = () => onDone(utterance);
  utterance.onerror = () => onDone(utterance);
  onStart(utterance);
  synth.speak(utterance);
}

export function stopSpeech(): void {
  if (speechAvailable()) window.speechSynthesis.cancel();
}
