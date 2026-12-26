import type { ReactNode } from 'react';

// Small 24 x 24 icons from design/app-style.html. They paint with currentColor, so set the
// colour with CSS `color` on the icon or its parent. Decorative (aria-hidden) unless a
// translated `label` is given.
export type IconProps = {
  size?: number;
  label?: string;
  className?: string;
};

function Icon({ size = 24, label, className, children }: IconProps & { children: ReactNode }) {
  const a11y = label ? { role: 'img', 'aria-label': label } : { 'aria-hidden': true };
  return (
    <svg
      className={className ? `icon ${className}` : 'icon'}
      width={size}
      height={size}
      viewBox="0 0 24 24"
      focusable="false"
      {...a11y}
    >
      {children}
    </svg>
  );
}

export function FlameIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path d="M12 2c1 4 6 6 6 11a6 6 0 0 1-12 0c0-3 2-5 2-5 0 2 1.5 3 1.5 3C9 7 11 5 12 2z" fill="currentColor" />
    </Icon>
  );
}

export function BoltIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path d="M13.5 2 5 13.5h6L9.5 22 19 9.5h-6.2L13.5 2z" fill="currentColor" />
    </Icon>
  );
}

export function CheckIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path
        d="M5 12.5l4.5 4.5L19 7.5"
        fill="none"
        stroke="currentColor"
        strokeWidth="3.4"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </Icon>
  );
}

export function StarIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path d="M12 2.8l2.8 5.8 6.3.9-4.6 4.4 1.1 6.3L12 17.2l-5.6 3 1.1-6.3L2.9 9.5l6.3-.9z" fill="currentColor" />
    </Icon>
  );
}

export function CodeIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path
        d="M8.5 7 3.5 12l5 5M15.5 7l5 5-5 5"
        fill="none"
        stroke="currentColor"
        strokeWidth="3"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </Icon>
  );
}

export function XIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path d="M6 6l12 12M18 6 6 18" stroke="currentColor" strokeWidth="3" strokeLinecap="round" />
    </Icon>
  );
}

export function ClockIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <circle cx="12" cy="12" r="9" fill="none" stroke="currentColor" strokeWidth="2.6" />
      <path d="M12 7v5l3.5 2.5" fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round" />
    </Icon>
  );
}

export function TargetIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <circle cx="12" cy="12" r="9" fill="none" stroke="currentColor" strokeWidth="2.6" />
      <circle cx="12" cy="12" r="4" fill="currentColor" />
    </Icon>
  );
}

export function HomeIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path d="M3 11 12 3.5 21 11v9a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z" fill="currentColor" />
    </Icon>
  );
}

export function UserIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <circle cx="12" cy="8" r="4.5" fill="currentColor" />
      <path d="M3.5 21c.8-4.5 4.3-7 8.5-7s7.7 2.5 8.5 7z" fill="currentColor" />
    </Icon>
  );
}

// Open book, two filled pages with a gap at the spine (Theory tab).
export function BookIcon(props: IconProps) {
  return (
    <Icon {...props}>
      <path d="M2.5 5.2c3-1.4 6.6-1.5 9.2.9v13.4c-2.6-1.9-6.2-2-9.2-.9z" fill="currentColor" />
      <path d="M21.5 5.2c-3-1.4-6.6-1.5-9.2.9v13.4c2.6-1.9 6.2-2 9.2-.9z" fill="currentColor" />
    </Icon>
  );
}
