import type { TheoryInline, TheoryListItem } from '../../api';
import TheoryInlines from './TheoryInlines';

type Props = { ordered: boolean; items: TheoryListItem[]; course: string };
type ListNode = { inlines: TheoryInline[]; children: ListNode[] };

// Turns the flat items (depth 0, 1, 2...) into a tree. An item goes under the nearest earlier item
// with a smaller depth; an item with no such parent is a root.
function toTree(items: TheoryListItem[]): ListNode[] {
  const roots: ListNode[] = [];
  const stack: { depth: number; node: ListNode }[] = [];
  for (const item of items) {
    const node: ListNode = { inlines: item.inlines, children: [] };
    while (stack.length > 0 && stack[stack.length - 1].depth >= item.depth) stack.pop();
    const parent = stack[stack.length - 1];
    if (parent) parent.node.children.push(node);
    else roots.push(node);
    stack.push({ depth: item.depth, node });
  }
  return roots;
}

// Ordered or unordered list with nested levels (the nested list keeps the same kind).
export default function TheoryList({ ordered, items, course }: Props) {
  return <ListLevel nodes={toTree(items)} ordered={ordered} course={course} nested={false} />;
}

function ListLevel({
  nodes,
  ordered,
  course,
  nested,
}: {
  nodes: ListNode[];
  ordered: boolean;
  course: string;
  nested: boolean;
}) {
  const Tag = ordered ? 'ol' : 'ul';
  return (
    <Tag className={nested ? 'theory-list theory-list-nested' : 'theory-list'}>
      {nodes.map((node, i) => (
        <li key={i}>
          <TheoryInlines inlines={node.inlines} course={course} />
          {node.children.length > 0 && (
            <ListLevel nodes={node.children} ordered={ordered} course={course} nested />
          )}
        </li>
      ))}
    </Tag>
  );
}
