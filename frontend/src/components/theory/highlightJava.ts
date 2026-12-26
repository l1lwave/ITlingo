// Small Java highlighter for code blocks. It only splits the text into tokens; the caller renders them
// as text nodes and spans, so the code is never parsed as HTML. Concatenating the tokens gives the
// original text back.

export type CodeTokenKind = 'plain' | 'keyword' | 'string' | 'comment' | 'number' | 'annotation';
export type CodeToken = { kind: CodeTokenKind; text: string };

const KEYWORDS = new Set([
  'abstract', 'assert', 'boolean', 'break', 'byte', 'case', 'catch', 'char', 'class', 'const',
  'continue', 'default', 'do', 'double', 'else', 'enum', 'extends', 'final', 'finally', 'float',
  'for', 'goto', 'if', 'implements', 'import', 'instanceof', 'int', 'interface', 'long', 'native',
  'new', 'package', 'private', 'protected', 'public', 'return', 'short', 'static', 'strictfp',
  'super', 'switch', 'synchronized', 'this', 'throw', 'throws', 'transient', 'try', 'void',
  'volatile', 'while', 'true', 'false', 'null',
]);

// Alternatives in priority order: comments, strings (text blocks first), annotations, numbers,
// identifiers. Anything else is left out of the match and comes back as plain text.
const TOKEN =
  /(\/\/[^\n]*|\/\*[\s\S]*?(?:\*\/|$))|("""[\s\S]*?(?:"""|$)|"(?:\\.|[^"\\\n])*"?|'(?:\\.|[^'\\\n])*'?)|(@[A-Za-z_]\w*)|(\b\d[\w.]*)|([A-Za-z_$][\w$]*)/g;

export function highlightJava(source: string): CodeToken[] {
  const tokens: CodeToken[] = [];
  let last = 0;
  for (const match of source.matchAll(TOKEN)) {
    const start = match.index;
    if (start > last) tokens.push({ kind: 'plain', text: source.slice(last, start) });
    const [text, comment, quoted, annotation, number, identifier] = match;
    let kind: CodeTokenKind = 'plain';
    if (comment !== undefined) kind = 'comment';
    else if (quoted !== undefined) kind = 'string';
    else if (annotation !== undefined) kind = 'annotation';
    else if (number !== undefined) kind = 'number';
    else if (identifier !== undefined && KEYWORDS.has(identifier)) kind = 'keyword';
    tokens.push({ kind, text });
    last = start + text.length;
  }
  if (last < source.length) tokens.push({ kind: 'plain', text: source.slice(last) });
  return tokens;
}
