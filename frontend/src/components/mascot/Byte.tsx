import type { ReactNode } from 'react';
import { useSvgId } from './useSvgId';
import './mascot.css';

export type ByteMood = 'happy' | 'wave' | 'joy' | 'cool' | 'oops';

type Props = {
  mood?: ByteMood;
  // Width and height in px (the drawing is square).
  size?: number;
  // Translated text for meaningful uses (role="img"); without it the mascot is decorative.
  label?: string;
  // Idle bounce; switched off under prefers-reduced-motion.
  animated?: boolean;
  className?: string;
};

type Arms = 'down' | 'up' | 'wave';
type Face = 'happy' | 'joy' | 'cool' | 'oops';

const POSES: Record<ByteMood, { arms: Arms; face: Face }> = {
  happy: { arms: 'down', face: 'happy' },
  wave: { arms: 'wave', face: 'happy' },
  joy: { arms: 'up', face: 'joy' },
  cool: { arms: 'down', face: 'cool' },
  oops: { arms: 'down', face: 'oops' },
};

const ARMS: Record<Arms, ReactNode> = {
  down: (
    <>
      <path d="M32 98 C18 104 14 118 20 130" />
      <path d="M168 98 C182 104 186 118 180 130" />
      <circle cx="20" cy="132" r="7" fill="#f4f8fb" stroke="none" />
      <circle cx="180" cy="132" r="7" fill="#f4f8fb" stroke="none" />
    </>
  ),
  up: (
    <>
      <path d="M34 80 C16 70 12 52 18 36" />
      <path d="M166 80 C184 70 188 52 182 36" />
      <circle cx="18" cy="32" r="8" fill="#f4f8fb" stroke="none" />
      <circle cx="182" cy="32" r="8" fill="#f4f8fb" stroke="none" />
    </>
  ),
  wave: (
    <>
      <path d="M32 98 C18 104 14 118 20 130" />
      <path d="M168 86 C186 78 192 62 188 46" />
      <circle cx="20" cy="132" r="7" fill="#f4f8fb" stroke="none" />
      <circle cx="188" cy="42" r="8" fill="#f4f8fb" stroke="none" />
    </>
  ),
};

// Faces are drawn as glowing pixels on the screen.
const FACES: Record<Face, ReactNode> = {
  happy: (
    <g fill="#3dffc4">
      <rect x="74" y="64" width="13" height="18" rx="4" />
      <rect x="113" y="64" width="13" height="18" rx="4" />
      <rect x="77" y="67" width="5" height="5" rx="1.5" fill="#d9fff2" />
      <rect x="116" y="67" width="5" height="5" rx="1.5" fill="#d9fff2" />
      <path d="M84 96 Q100 110 116 96" fill="none" stroke="#3dffc4" strokeWidth="5" strokeLinecap="round" />
    </g>
  ),
  joy: (
    <g fill="none" stroke="#3dffc4" strokeWidth="5.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M72 78 L80 68 L88 78" />
      <path d="M112 78 L120 68 L128 78" />
      <path d="M82 92 Q100 116 118 92 Z" fill="#3dffc4" />
    </g>
  ),
  cool: (
    <g>
      <path
        d="M60 66 h80 v6 h-6 c0 12 -6 18 -16 18 c-10 0 -14 -6 -15 -14 h-6 c-1 8 -5 14 -15 14 c-10 0 -16 -6 -16 -18 h-6 z"
        fill="#0b0f12"
        stroke="#3dffc4"
        strokeWidth="2"
      />
      <path d="M72 72 l8 8 M110 72 l8 8" stroke="#3dffc4" strokeOpacity="0.8" strokeWidth="3" strokeLinecap="round" />
      <path d="M86 102 Q102 112 118 98" fill="none" stroke="#3dffc4" strokeWidth="5" strokeLinecap="round" />
    </g>
  ),
  oops: (
    <g fill="#ff8a8e">
      <rect x="75" y="66" width="12" height="14" rx="4" />
      <rect x="113" y="66" width="12" height="14" rx="4" />
      {/* brows raised in the middle: upset, not angry */}
      <path d="M72 63 l14 -6 M128 63 l-14 -6" stroke="#ff8a8e" strokeWidth="4" strokeLinecap="round" />
      <path d="M86 104 Q100 94 114 104" fill="none" stroke="#ff8a8e" strokeWidth="5" strokeLinecap="round" />
    </g>
  ),
};

// Byte (Байт), the ITlingo mascot: an original cartoon computer (ADR 0004).
// Gradient ids are unique per instance, so any number of mascots can share a page.
export default function Byte({ mood = 'happy', size = 120, label, animated = false, className }: Props) {
  const id = useSvgId('byte');
  const caseGrad = `${id}-case`;
  const screenGlow = `${id}-screen`;
  const pose = POSES[mood];
  const classes = ['byte', animated ? 'byte-bounce' : '', className].filter(Boolean).join(' ');
  const a11y = label ? { role: 'img', 'aria-label': label } : { 'aria-hidden': true };

  return (
    <svg
      className={classes}
      width={size}
      height={size}
      viewBox="0 0 200 200"
      focusable="false"
      {...a11y}
    >
      <defs>
        <linearGradient id={caseGrad} x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stopColor="#f4f8fb" />
          <stop offset="1" stopColor="#d6e1ea" />
        </linearGradient>
        <radialGradient id={screenGlow} cx="50%" cy="45%" r="65%">
          <stop offset="0" stopColor="#11353a" />
          <stop offset="1" stopColor="#071318" />
        </radialGradient>
      </defs>

      <g fill="none" stroke="#d6e1ea" strokeWidth="9" strokeLinecap="round">
        {ARMS[pose.arms]}
      </g>

      {/* Body shared by every mood: shadow, stand, monitor case, screen. */}
      <ellipse cx="100" cy="186" rx="46" ry="7" fill="#000" opacity="0.35" />
      <rect x="86" y="140" width="28" height="22" rx="6" fill="#b8c7d4" />
      <rect x="62" y="158" width="76" height="20" rx="10" fill="#9fb1c1" />
      <rect x="62" y="154" width="76" height="18" rx="9" fill={`url(#${caseGrad})`} />
      <rect x="30" y="34" width="140" height="116" rx="30" fill="#a9bccb" />
      <rect x="30" y="28" width="140" height="114" rx="30" fill={`url(#${caseGrad})`} />
      <rect x="44" y="42" width="112" height="82" rx="18" fill={`url(#${screenGlow})`} />
      <rect x="44" y="42" width="112" height="82" rx="18" fill="none" stroke="#14d3a0" strokeOpacity="0.35" strokeWidth="2" />
      <path d="M54 52 h30" stroke="#ffffff" strokeOpacity="0.18" strokeWidth="5" strokeLinecap="round" />
      <circle cx="152" cy="133" r="4" fill="#14d3a0" />
      <path d="M58 133 h10 M74 133 h10" stroke="#a9bccb" strokeWidth="3" strokeLinecap="round" />
      <circle cx="62" cy="104" r="6" fill="#ff7b9c" opacity="0.45" />
      <circle cx="138" cy="104" r="6" fill="#ff7b9c" opacity="0.45" />

      {FACES[pose.face]}
    </svg>
  );
}
