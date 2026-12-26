package com.itlingo.theory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hand-written parser for the subset of markdown used by the theory chapters (ADR 0013). It turns one chapter
 * into {@link TheoryBlock}s; the inline parts go through {@link InlineParser}.
 *
 * <p>Block constructs: ATX headings (levels 1 to 4 are kept, deeper ones become 4), paragraphs with hard breaks,
 * fenced code blocks (the text is raw), pipe tables, bullet and numbered lists with nesting by indentation and
 * continuation lines, {@code >} quotes, {@code ---} rules and images that stand alone on a line.
 *
 * <p>Use one instance per chapter. {@link #parse} may be called again; it starts from scratch each time.
 */
public final class MarkdownParser {

    private static final Pattern FENCE_OPEN = Pattern.compile("^ {0,3}(`{3,})\\s*([^`\\s]*)\\s*$");
    private static final Pattern FENCE_CLOSE = Pattern.compile("^ {0,3}(`{3,})\\s*$");
    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*)$");
    private static final Pattern RULE = Pattern.compile("^ {0,3}(?:(?:-\\s*){3,}|(?:\\*\\s*){3,}|(?:_\\s*){3,})$");
    private static final Pattern QUOTE_LINE = Pattern.compile("^ {0,3}>.*$");
    private static final Pattern IMAGE_LINE = Pattern.compile("^\\s*!\\[([^\\]]*)\\]\\(([^)\\s]+)\\)\\s*$");
    private static final Pattern LIST_ITEM = Pattern.compile("^(\\s*)([*+-]|\\d+[.)])\\s+(.*)$");

    private final InlineParser inlineParser;

    // State of the current parse. Reset at the start of parse().
    private final List<TheoryBlock> blocks = new ArrayList<>();
    private final List<String> paragraph = new ArrayList<>();
    private final Map<String, Integer> anchorCounts = new HashMap<>();
    private final Set<String> usedIds = new HashSet<>();
    private ListState list;
    private boolean blankBefore;

    /**
     * @param chapterSlug slug of the chapter; used for {@code #anchor} links
     * @param targets     chapters and anchors that links may resolve to
     */
    public MarkdownParser(String chapterSlug, LinkTargets targets) {
        this.inlineParser = new InlineParser(chapterSlug, targets);
    }

    /**
     * Parses one chapter.
     *
     * @param markdown the chapter text (LF or CRLF line endings)
     * @return the blocks in document order
     */
    public List<TheoryBlock> parse(String markdown) {
        blocks.clear();
        paragraph.clear();
        anchorCounts.clear();
        usedIds.clear();
        list = null;
        blankBefore = false;

        String[] lines = markdown.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        int i = 0;
        while (i < lines.length) {
            String line = lines[i];
            if (line.isBlank()) {
                flushParagraph();
                blankBefore = true;
                i++;
                continue;
            }
            Matcher fence = FENCE_OPEN.matcher(line);
            if (fence.matches()) {
                i = readFence(lines, i, fence.group(1).length(), fence.group(2));
                continue;
            }
            Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                startBlock();
                blocks.add(heading(heading.group(1).length(), heading.group(2)));
                i++;
                continue;
            }
            if (RULE.matcher(line).matches()) {
                startBlock();
                blocks.add(new TheoryBlock.Rule());
                i++;
                continue;
            }
            if (QUOTE_LINE.matcher(line).matches()) {
                startBlock();
                i = readQuote(lines, i);
                continue;
            }
            if (line.strip().startsWith("|") && i + 1 < lines.length && isTableSeparator(lines[i + 1])) {
                startBlock();
                i = readTable(lines, i);
                continue;
            }
            Matcher image = IMAGE_LINE.matcher(line);
            if (image.matches()) {
                startBlock();
                blocks.add(new TheoryBlock.Image(image.group(2), image.group(1).strip()));
                i++;
                continue;
            }
            Matcher item = LIST_ITEM.matcher(line);
            if (item.matches()) {
                flushParagraph();
                String marker = item.group(2);
                if (list == null) {
                    list = new ListState(Character.isDigit(marker.charAt(0)));
                }
                list.add(item.group(1).length(), item.group(3).strip());
                blankBefore = false;
                i++;
                continue;
            }
            if (list != null) {
                boolean indented = line.startsWith("  ") || line.startsWith("\t");
                // A continuation of the last item: indented, or a lazy line right after the item.
                if (indented || !blankBefore) {
                    list.continueLast(line.strip(), blankBefore);
                    blankBefore = false;
                    i++;
                    continue;
                }
                closeList();
            }
            paragraph.add(line);
            blankBefore = false;
            i++;
        }
        flushParagraph();
        closeList();
        return List.copyOf(blocks);
    }

    /** Closes the open paragraph and list before a block of another kind starts. */
    private void startBlock() {
        flushParagraph();
        closeList();
        blankBefore = false;
    }

    private void flushParagraph() {
        if (paragraph.isEmpty()) {
            return;
        }
        StringBuilder joined = new StringBuilder();
        boolean afterHardBreak = false;
        for (int k = 0; k < paragraph.size(); k++) {
            String raw = paragraph.get(k);
            if (k > 0 && !afterHardBreak) {
                joined.append(' ');
            }
            joined.append(raw.strip());
            // Two trailing spaces are a markdown hard break; the next line starts right after the break.
            afterHardBreak = k < paragraph.size() - 1 && raw.endsWith("  ");
            if (afterHardBreak) {
                joined.append("<br>");
            }
        }
        paragraph.clear();
        blocks.add(new TheoryBlock.Paragraph(inlineParser.parse(joined.toString())));
    }

    private void closeList() {
        if (list == null) {
            return;
        }
        blocks.add(list.toBlock());
        list = null;
    }

    private TheoryBlock.Heading heading(int hashes, String rawText) {
        String text = rawText.strip().replaceFirst("\\s+#+$", "");
        List<TheoryInline> inlines = inlineParser.parse(text);
        return new TheoryBlock.Heading(Math.min(hashes, 4), uniqueAnchor(anchorOf(TheoryInline.plainText(inlines))),
                inlines);
    }

    /**
     * Returns an id for a heading that is unique within the chapter. Repeats of a heading are numbered as GitHub
     * does (x, x-1, x-2). If a suffixed id is already taken by another heading, the suffix keeps growing until
     * the id is free. Every id handed out is recorded in {@link #usedIds}.
     */
    private String uniqueAnchor(String base) {
        int count = anchorCounts.merge(base, 1, Integer::sum);
        // The first use keeps the plain id; repeats get a suffix.
        int next = count;
        String id = count == 1 ? base : base + "-" + (count - 1);
        while (!usedIds.add(id)) {
            id = base + "-" + next;
            next++;
        }
        return id;
    }

    /**
     * Builds an anchor from heading text: lowercase, keep letters, digits, {@code -} and {@code _}, spaces become
     * {@code -}, everything else is removed. For example {@code What is OOP?} becomes {@code what-is-oop}.
     *
     * @param plainHeadingText the visible text of the heading, without markdown markers
     * @return the anchor id
     */
    public static String anchorOf(String plainHeadingText) {
        StringBuilder sb = new StringBuilder();
        for (char ch : plainHeadingText.toLowerCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetterOrDigit(ch) || ch == '-' || ch == '_') {
                sb.append(ch);
            } else if (ch == ' ') {
                sb.append('-');
            }
        }
        return sb.toString();
    }

    /** Reads a fenced code block starting at {@code start}; returns the index after it. */
    private int readFence(String[] lines, int start, int ticks, String language) {
        List<String> code = new ArrayList<>();
        int j = start + 1;
        boolean closed = false;
        while (j < lines.length) {
            Matcher close = FENCE_CLOSE.matcher(lines[j]);
            if (close.matches() && close.group(1).length() >= ticks) {
                closed = true;
                break;
            }
            code.add(lines[j]);
            j++;
        }
        startBlock();
        blocks.add(new TheoryBlock.Code(language, String.join("\n", code)));
        return closed ? j + 1 : j;
    }

    /** Reads a {@code >} quote; blank quote lines separate paragraphs inside it. */
    private int readQuote(String[] lines, int start) {
        List<List<String>> groups = new ArrayList<>();
        List<String> current = new ArrayList<>();
        int j = start;
        while (j < lines.length && QUOTE_LINE.matcher(lines[j]).matches()) {
            String content = lines[j].replaceFirst("^ {0,3}>\\s?", "");
            if (content.isBlank()) {
                if (!current.isEmpty()) {
                    groups.add(current);
                }
                current = new ArrayList<>();
            } else {
                current.add(content.strip());
            }
            j++;
        }
        if (!current.isEmpty()) {
            groups.add(current);
        }
        List<TheoryInline> inlines = new ArrayList<>();
        for (int g = 0; g < groups.size(); g++) {
            if (g > 0) {
                inlines.add(new TheoryInline.Break());
            }
            inlines.addAll(inlineParser.parse(String.join(" ", groups.get(g))));
        }
        blocks.add(new TheoryBlock.Quote(inlines));
        return j;
    }

    /** Reads a pipe table: a header row, a separator row, then body rows that start with a pipe. */
    private int readTable(String[] lines, int start) {
        List<List<TheoryInline>> head = new ArrayList<>();
        for (String cell : splitCells(lines[start])) {
            head.add(inlineParser.parse(cell));
        }
        List<List<List<TheoryInline>>> rows = new ArrayList<>();
        int j = start + 2;
        while (j < lines.length && lines[j].strip().startsWith("|")) {
            List<List<TheoryInline>> row = new ArrayList<>();
            for (String cell : splitCells(lines[j])) {
                row.add(inlineParser.parse(cell));
            }
            rows.add(row);
            j++;
        }
        blocks.add(new TheoryBlock.Table(head, rows));
        return j;
    }

    /** Splits a table row into raw cell texts. Pipes inside backticks do not split cells. */
    static List<String> splitCells(String row) {
        String s = row.strip();
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean inCode = false;
        for (char ch : s.toCharArray()) {
            if (ch == '`') {
                inCode = !inCode;
            }
            if (ch == '|' && !inCode) {
                cells.add(cell.toString().strip());
                cell.setLength(0);
            } else {
                cell.append(ch);
            }
        }
        cells.add(cell.toString().strip());
        if (s.startsWith("|")) {
            cells.remove(0);
        }
        if (s.endsWith("|") && !cells.isEmpty() && cells.get(cells.size() - 1).isEmpty()) {
            cells.remove(cells.size() - 1);
        }
        return cells;
    }

    static boolean isTableSeparator(String line) {
        String s = line.strip();
        return s.contains("|") && s.contains("-") && s.matches("[|:\\- \\t]+");
    }

    /** A list being read. Items keep their raw text until the list is closed, then parse as inlines. */
    private final class ListState {
        private final boolean ordered;
        private final List<Integer> indents = new ArrayList<>();
        private final List<Integer> depths = new ArrayList<>();
        private final List<StringBuilder> texts = new ArrayList<>();

        ListState(boolean ordered) {
            this.ordered = ordered;
        }

        void add(int indent, String text) {
            depths.add(depthFor(indent));
            texts.add(new StringBuilder(text));
        }

        /** Appends a continuation line to the last item; after a blank line it starts a new line (break). */
        void continueLast(String text, boolean afterBlank) {
            StringBuilder last = texts.get(texts.size() - 1);
            last.append(afterBlank ? "<br>" : " ").append(text);
        }

        /** Depth of an item from its indentation: each new deeper indentation is one level deeper. */
        private int depthFor(int indent) {
            if (indents.isEmpty()) {
                indents.add(indent);
                return 0;
            }
            while (indents.size() > 1 && indent < indents.get(indents.size() - 1)) {
                indents.remove(indents.size() - 1);
            }
            if (indent > indents.get(indents.size() - 1)) {
                indents.add(indent);
            }
            return indents.size() - 1;
        }

        TheoryBlock.ListBlock toBlock() {
            List<TheoryBlock.ListItem> items = new ArrayList<>();
            for (int k = 0; k < texts.size(); k++) {
                items.add(new TheoryBlock.ListItem(depths.get(k), inlineParser.parse(texts.get(k).toString())));
            }
            return new TheoryBlock.ListBlock(ordered, items);
        }
    }
}
