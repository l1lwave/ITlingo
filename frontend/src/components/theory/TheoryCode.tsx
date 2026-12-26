import { Fragment } from 'react';
import { highlightJava } from './highlightJava';

type Props = { language: string; text: string };

// Code block: dark panel with the language label, monospace, horizontal scroll. Java gets token colours;
// other languages are shown as plain text. The text is never parsed as markup.
export default function TheoryCode({ language, text }: Props) {
  const label = language.trim();
  const tokens = label.toLowerCase() === 'java' ? highlightJava(text) : [{ kind: 'plain' as const, text }];
  return (
    <div className="theory-code">
      {label && <div className="theory-code-label">{label}</div>}
      <pre className="theory-code-body">
        <code>
          {tokens.map((token, i) =>
            token.kind === 'plain' ? (
              <Fragment key={i}>{token.text}</Fragment>
            ) : (
              <span key={i} className={`tok-${token.kind}`}>
                {token.text}
              </span>
            ),
          )}
        </code>
      </pre>
    </div>
  );
}
