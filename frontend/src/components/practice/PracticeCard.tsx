import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';

type Props = {
  to: string;
  tone: 'teal' | 'blue';
  title: string;
  // Empty while the count is loading.
  subtitle: string;
  // Decorative content on the right, e.g. Byte.
  aside?: ReactNode;
};

// Large 3D link card on the Practice page (mock: path banner style).
export default function PracticeCard({ to, tone, title, subtitle, aside }: Props) {
  return (
    <Link to={to} className={`practice-card practice-card-${tone}`}>
      <span className="practice-card-text">
        <span className="practice-card-title">{title}</span>
        {subtitle && <span className="practice-card-subtitle">{subtitle}</span>}
      </span>
      {aside}
    </Link>
  );
}
