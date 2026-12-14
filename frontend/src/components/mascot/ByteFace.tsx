type Props = {
  // Width and height in px (the face is square).
  size?: number;
  className?: string;
};

// The square face of Byte: the screen with the happy eyes and the smile, cropped to a square.
// Flat fills only, so no unique ids are needed. Always decorative (aria-hidden).
export default function ByteFace({ size = 40, className }: Props) {
  return (
    <svg
      className={className ? `byte-face ${className}` : 'byte-face'}
      width={size}
      height={size}
      viewBox="44 27 112 112"
      focusable="false"
      aria-hidden="true"
    >
      <rect x="44" y="27" width="112" height="112" rx="26" fill="#071318" />
      <rect x="45" y="28" width="110" height="110" rx="25" fill="none" stroke="#14d3a0" strokeOpacity="0.35" strokeWidth="2" />
      <g fill="#3dffc4">
        <rect x="74" y="64" width="13" height="18" rx="4" />
        <rect x="113" y="64" width="13" height="18" rx="4" />
        <rect x="77" y="67" width="5" height="5" rx="1.5" fill="#d9fff2" />
        <rect x="116" y="67" width="5" height="5" rx="1.5" fill="#d9fff2" />
        <path d="M84 96 Q100 110 116 96" fill="none" stroke="#3dffc4" strokeWidth="5" strokeLinecap="round" />
      </g>
    </svg>
  );
}
