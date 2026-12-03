// 24 x 24 icons of the exercise screens, in the style of mascot/icons.tsx (currentColor, decorative).

export function SpeakerIcon({ size = 24 }: { size?: number }) {
  return (
    <svg className="icon" width={size} height={size} viewBox="0 0 24 24" focusable="false" aria-hidden="true">
      <path d="M4 9.5h3.5L12.5 5v14l-5-4.5H4z" fill="currentColor" />
      <path
        d="M15.5 8.5a5 5 0 0 1 0 7M18.5 5.5a9 9 0 0 1 0 13"
        fill="none"
        stroke="currentColor"
        strokeWidth="2.2"
        strokeLinecap="round"
      />
    </svg>
  );
}

export function ReplayIcon({ size = 24 }: { size?: number }) {
  return (
    <svg className="icon" width={size} height={size} viewBox="0 0 24 24" focusable="false" aria-hidden="true">
      <path
        d="M5 12a7 7 0 1 0 2.1-5"
        fill="none"
        stroke="currentColor"
        strokeWidth="2.4"
        strokeLinecap="round"
      />
      <path d="M4.5 3.5v5h5z" fill="currentColor" />
    </svg>
  );
}
