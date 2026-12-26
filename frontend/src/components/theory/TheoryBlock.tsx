import type { TheoryBlock } from '../../api';
import TheoryCode from './TheoryCode';
import TheoryInlines from './TheoryInlines';
import TheoryList from './TheoryList';
import { TheoryImage, TheoryTable } from './TheoryMedia';

type Props = { block: TheoryBlock; course: string };

// Headings are h1 to h4 (the markdown # to ####); the id is the anchor that #links point to.
const HEADINGS = ['h1', 'h2', 'h3', 'h4'] as const;

// One block of a chapter (ADR 0013 block model). Unknown types render nothing.
export default function TheoryBlockView({ block, course }: Props) {
  switch (block.type) {
    case 'heading': {
      const level = Math.min(4, Math.max(1, Math.round(block.level)));
      const Tag = HEADINGS[level - 1];
      return (
        <Tag id={block.id || undefined} className={`theory-heading theory-heading-${level}`}>
          <TheoryInlines inlines={block.inlines} course={course} />
        </Tag>
      );
    }
    case 'paragraph':
      return (
        <p className="theory-p">
          <TheoryInlines inlines={block.inlines} course={course} />
        </p>
      );
    case 'list':
      return <TheoryList ordered={block.ordered} items={block.items} course={course} />;
    case 'code':
      return <TheoryCode language={block.language} text={block.text} />;
    case 'table':
      return <TheoryTable head={block.head} rows={block.rows} course={course} />;
    case 'image':
      return <TheoryImage src={block.src} alt={block.alt} course={course} />;
    case 'quote':
      return (
        <blockquote className="theory-quote">
          <TheoryInlines inlines={block.inlines} course={course} />
        </blockquote>
      );
    case 'rule':
      return <hr className="theory-rule" />;
    default:
      return null;
  }
}
