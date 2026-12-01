import { useSvgId } from './useSvgId';
import './mascot.css';

type Props = {
  // Width in px; the height follows the 200 x 240 drawing.
  width?: number;
  // Gentle flicker; switched off under prefers-reduced-motion.
  animated?: boolean;
  className?: string;
};

// Large decorative flame drawn behind Byte on the streak screen. Always aria-hidden.
export default function Flame({ width = 230, animated = false, className }: Props) {
  const gradient = useSvgId('flame');
  const classes = ['flame', animated ? 'flame-flicker' : '', className].filter(Boolean).join(' ');

  return (
    <svg
      className={classes}
      width={width}
      height={Math.round((width * 240) / 200)}
      viewBox="0 0 200 240"
      focusable="false"
      aria-hidden="true"
    >
      <defs>
        <linearGradient id={gradient} x1="0" y1="1" x2="0" y2="0">
          <stop offset="0" stopColor="#ff7a00" />
          <stop offset="0.55" stopColor="#ffb21f" />
          <stop offset="1" stopColor="#ffe680" />
        </linearGradient>
      </defs>
      <path
        d="M100 6 C112 40 150 54 160 98 C168 60 186 70 186 70 C200 120 188 196 134 226 C116 236 84 236 66 226 C12 196 0 128 22 86 C26 108 40 118 40 118 C34 72 70 52 100 6 Z"
        fill={`url(#${gradient})`}
      />
      <path
        d="M100 70 C110 96 136 108 138 146 C140 186 118 208 100 208 C82 208 60 186 62 150 C64 120 88 106 100 70 Z"
        fill="#fff2b3"
        opacity="0.55"
      />
    </svg>
  );
}
