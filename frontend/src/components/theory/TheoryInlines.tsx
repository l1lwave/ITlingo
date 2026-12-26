import { Link } from 'react-router-dom';
import type { TheoryInline } from '../../api';
import { chapterPath } from './theoryPaths';
import TheoryWord from './TheoryWord';
import { TheoryLinkContext, type TheoryLinkTarget } from './theoryLinkContext';

type Props = { inlines: TheoryInline[]; course: string };

// Inline tokens of a paragraph, heading, list item, quote or table cell. Words are tappable, code is not.
export default function TheoryInlines({ inlines, course }: Props) {
  return (
    <>
      {inlines.map((token, i) => (
        <TheoryInlineToken key={i} token={token} course={course} />
      ))}
    </>
  );
}

// Only http and https links leave the site; anything else is shown as plain text.
const EXTERNAL = /^https?:\/\//i;

function TheoryInlineToken({ token, course }: { token: TheoryInline; course: string }) {
  switch (token.type) {
    case 'word':
      return <TheoryWord text={token.text} glossaryKey={token.key} />;
    case 'text':
      return <>{token.text}</>;
    case 'code':
      return <code className="theory-inline-code">{token.text}</code>;
    case 'strong':
      return (
        <strong>
          <TheoryInlines inlines={token.inlines} course={course} />
        </strong>
      );
    case 'em':
      return (
        <em>
          <TheoryInlines inlines={token.inlines} course={course} />
        </em>
      );
    case 'br':
      return <br />;
    case 'link':
      return <TheoryLink token={token} course={course} />;
    default:
      return null;
  }
}

// A link: chapter and anchor links are router links, external http and https links open a new tab.
// The words inside keep the link target in context, so a word's bubble can offer the same link.
function TheoryLink({ token, course }: { token: Extract<TheoryInline, { type: 'link' }>; course: string }) {
  if (token.chapter) {
    const target: TheoryLinkTarget = { kind: 'chapter', to: chapterPath(course, token.chapter, token.anchor) };
    return (
      <Link className="theory-link" to={target.to}>
        <TheoryLinkContext.Provider value={target}>
          <TheoryInlines inlines={token.inlines} course={course} />
        </TheoryLinkContext.Provider>
      </Link>
    );
  }
  if (token.href && EXTERNAL.test(token.href)) {
    const target: TheoryLinkTarget = { kind: 'external', href: token.href };
    return (
      <a className="theory-link" href={target.href} target="_blank" rel="noopener">
        <TheoryLinkContext.Provider value={target}>
          <TheoryInlines inlines={token.inlines} course={course} />
        </TheoryLinkContext.Provider>
      </a>
    );
  }
  // Unknown internal targets stay plain text.
  return <TheoryInlines inlines={token.inlines} course={course} />;
}
