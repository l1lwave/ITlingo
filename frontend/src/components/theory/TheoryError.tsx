import { useI18n } from '../../i18n';

type Props = { onRetry: () => void; notFound?: boolean };

// Short message shown instead of a blank page when a theory request fails. A 404 (unknown course or
// chapter) gets its own text and no retry button, because asking again will not change the answer.
export default function TheoryError({ onRetry, notFound = false }: Props) {
  const { t } = useI18n();
  if (notFound) {
    return (
      <div className="theory-error" role="alert">
        <p className="error">{t('theory.notFound')}</p>
      </div>
    );
  }
  return (
    <div className="theory-error" role="alert">
      <p className="error">{t('theory.loadError')}</p>
      <button type="button" className="btn btn-ghost" onClick={onRetry}>
        {t('theory.retry')}
      </button>
    </div>
  );
}
