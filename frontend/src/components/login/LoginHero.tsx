import { useI18n, type MessageKey } from '../../i18n';
import { Byte, type ByteMood } from '../mascot';

type Props = {
  mood: ByteMood;
  line: MessageKey;
};

// Byte with a short line, shown above the brand row on the landing and sign-in screens.
// Decorative: the translated line is the only text.
export default function LoginHero({ mood, line }: Props) {
  const { t } = useI18n();
  return (
    <div className="login-hero">
      <Byte mood={mood} size={96} />
      <p className="login-hero-line">{t(line)}</p>
    </div>
  );
}
