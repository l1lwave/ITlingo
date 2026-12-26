package com.itlingo.theory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the inline markdown of one paragraph, heading, cell or list item into {@link TheoryInline} tokens.
 *
 * <p>Handled: inline code, {@code **strong**} and {@code __strong__}, {@code *em*} and {@code _em_} (the
 * underscore rule for identifiers such as {@code snake_case} is applied), links to chapters, anchors and
 * external pages, {@code <br>}, {@code <strong>}, {@code <em>}, backslash escapes. Any other {@code <...>} is
 * kept as plain text. Plain text is split into clickable words and plain text tokens.
 *
 * <p>Instances are cheap and stateless between calls; {@link #parse} may be called many times.
 */
public final class InlineParser {

    /** ASCII letters and digits, with inner apostrophes (straight or curly). */
    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9]+(?:['\u2019][A-Za-z0-9]+)*");
    private static final Pattern BREAK = Pattern.compile("<br\\s*/?>", Pattern.CASE_INSENSITIVE);
    /** Tag-like raw text such as {@code <T>}, {@code <String>}, {@code <T,U>}, {@code </b>}. */
    private static final Pattern RAW_TAG = Pattern.compile("</?[A-Za-z][^<>\\n]*>");
    private static final String ASCII_PUNCTUATION = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";

    private final String currentSlug;
    private final LinkTargets targets;

    /**
     * @param currentSlug slug of the chapter being parsed; {@code #anchor} links point into it
     * @param targets     the chapters and anchors that links may resolve to
     */
    public InlineParser(String currentSlug, LinkTargets targets) {
        this.currentSlug = currentSlug;
        this.targets = targets;
    }

    /**
     * Parses inline markdown.
     *
     * @param text raw markdown of one inline run; newlines count as spaces
     * @return the tokens in reading order, with adjacent text merged
     */
    public List<TheoryInline> parse(String text) {
        List<TheoryInline> out = new ArrayList<>();
        StringBuilder plain = new StringBuilder();
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (c == '\n') {
                plain.append(' ');
                i++;
            } else if (c == '\\' && i + 1 < n && ASCII_PUNCTUATION.indexOf(text.charAt(i + 1)) >= 0) {
                plain.append(text.charAt(i + 1));
                i += 2;
            } else if (c == '`') {
                int run = runLength(text, i, '`');
                int close = findBacktickClose(text, i + run, run);
                if (close < 0) {
                    plain.append(text, i, i + run);
                    i += run;
                } else {
                    flushPlain(out, plain);
                    out.add(new TheoryInline.Code(codeText(text.substring(i + run, close))));
                    i = close + run;
                }
            } else if (c == '[') {
                int close = findBracketClose(text, i);
                int paren = close > 0 && close + 1 < n && text.charAt(close + 1) == '('
                        ? findParenClose(text, close + 1) : -1;
                if (paren > 0) {
                    flushPlain(out, plain);
                    out.addAll(link(text.substring(i + 1, close), text.substring(close + 2, paren)));
                    i = paren + 1;
                } else {
                    plain.append(c);
                    i++;
                }
            } else if (c == '<') {
                int consumed = tag(text, i, out, plain);
                if (consumed > 0) {
                    i += consumed;
                } else {
                    plain.append(c);
                    i++;
                }
            } else if (c == '*' || c == '_') {
                int consumed = emphasis(text, i, out, plain);
                if (consumed > 0) {
                    i += consumed;
                } else {
                    int run = runLength(text, i, c);
                    plain.append(text, i, i + run);
                    i += run;
                }
            } else {
                plain.append(c);
                i++;
            }
        }
        flushPlain(out, plain);
        return normalise(out);
    }

    /** Handles {@code <br>}, {@code <strong>...</strong>}, {@code <em>...</em>} and raw tag-like text. */
    private int tag(String text, int i, List<TheoryInline> out, StringBuilder plain) {
        Matcher br = BREAK.matcher(text).region(i, text.length());
        if (br.lookingAt()) {
            flushPlain(out, plain);
            out.add(new TheoryInline.Break());
            return br.end() - i;
        }
        if (text.startsWith("<strong>", i)) {
            int end = text.indexOf("</strong>", i + 8);
            if (end > 0) {
                flushPlain(out, plain);
                out.add(new TheoryInline.Strong(parse(text.substring(i + 8, end))));
                return end + "</strong>".length() - i;
            }
        }
        if (text.startsWith("<em>", i)) {
            int end = text.indexOf("</em>", i + 4);
            if (end > 0) {
                flushPlain(out, plain);
                out.add(new TheoryInline.Em(parse(text.substring(i + 4, end))));
                return end + "</em>".length() - i;
            }
        }
        Matcher raw = RAW_TAG.matcher(text).region(i, text.length());
        if (raw.lookingAt()) {
            // Raw text is not split into words, so <T> and <String> stay as they are.
            flushPlain(out, plain);
            out.add(new TheoryInline.Text(raw.group()));
            return raw.end() - i;
        }
        return 0;
    }

    /**
     * Tries to parse emphasis that opens at {@code i}. Returns the number of characters consumed, or 0 when
     * the run is not an opener (the caller then keeps the characters as text).
     */
    private int emphasis(String text, int i, List<TheoryInline> out, StringBuilder plain) {
        char c = text.charAt(i);
        int n = text.length();
        int run = runLength(text, i, c);
        char before = i > 0 ? text.charAt(i - 1) : ' ';
        char after = i + run < n ? text.charAt(i + run) : ' ';
        if (Character.isWhitespace(after)) {
            return 0;
        }
        if (c == '_' && isAsciiAlnum(before)) {
            return 0;
        }
        int closeAt = findEmphasisClose(text, i + run, c, run);
        if (closeAt < 0) {
            return 0;
        }
        int closeRun = runLength(text, closeAt, c);
        flushPlain(out, plain);
        List<TheoryInline> inner = parse(text.substring(i + run, closeAt));
        out.add(emphasisNode(run, inner));
        // A longer closing run than the opener leaves the extra characters as text.
        plain.append(text, closeAt + run, closeAt + closeRun);
        return closeAt + closeRun - i;
    }

    private static TheoryInline emphasisNode(int run, List<TheoryInline> inner) {
        if (run == 1) {
            return new TheoryInline.Em(inner);
        }
        if (run == 2) {
            return new TheoryInline.Strong(inner);
        }
        return new TheoryInline.Em(List.of(new TheoryInline.Strong(inner)));
    }

    private static int findEmphasisClose(String text, int from, char c, int run) {
        int n = text.length();
        int j = from;
        while (j < n) {
            char ch = text.charAt(j);
            if (ch == '\\' && j + 1 < n && ASCII_PUNCTUATION.indexOf(text.charAt(j + 1)) >= 0) {
                // An escaped character (for example \` or \*) is text, so it cannot open or close anything.
                j += 2;
            } else if (ch == '`') {
                int r = runLength(text, j, '`');
                int close = findBacktickClose(text, j + r, r);
                j = close >= 0 ? close + r : j + r;
            } else if (ch == ']' && j + 1 < n && text.charAt(j + 1) == '(') {
                int paren = findParenClose(text, j + 1);
                j = paren > 0 ? paren + 1 : j + 1;
            } else if (ch == c) {
                int r = runLength(text, j, c);
                char prev = text.charAt(j - 1);
                char next = j + r < n ? text.charAt(j + r) : ' ';
                boolean canClose = !Character.isWhitespace(prev) && (c == '*' || !isAsciiAlnum(next));
                if (canClose && r >= run) {
                    return j;
                }
                j += r;
            } else {
                j++;
            }
        }
        return -1;
    }

    private List<TheoryInline> link(String innerText, String rawTarget) {
        String target = rawTarget.trim();
        int space = target.indexOf(' ');
        if (space > 0) {
            // [text](url "title"): the title is ignored.
            target = target.substring(0, space);
        }
        List<TheoryInline> inner = parse(innerText);
        if (target.startsWith("http://") || target.startsWith("https://")) {
            return List.of(new TheoryInline.Link(inner, null, null, target));
        }
        int hash = target.indexOf('#');
        String file = hash < 0 ? target : target.substring(0, hash);
        String anchor = hash < 0 ? "" : target.substring(hash + 1);
        String slug = file.isEmpty() ? currentSlug : targets.slugByFile().get(file);
        if (slug == null) {
            // Unknown internal target (for example README.md): keep the words, drop the link.
            return inner;
        }
        if (anchor.isEmpty()) {
            return List.of(new TheoryInline.Link(inner, slug, null, null));
        }
        if (!targets.anchorsOf(slug).contains(anchor)) {
            return inner;
        }
        return List.of(new TheoryInline.Link(inner, slug, anchor, null));
    }

    private static void flushPlain(List<TheoryInline> out, StringBuilder plain) {
        if (plain.length() == 0) {
            return;
        }
        addPlain(out, plain.toString());
        plain.setLength(0);
    }

    /** Splits plain text into words and text tokens. Digit-only runs and punctuation stay as text. */
    private static void addPlain(List<TheoryInline> out, String s) {
        Matcher m = WORD.matcher(s);
        int last = 0;
        while (m.find()) {
            if (m.start() > last) {
                out.add(new TheoryInline.Text(s.substring(last, m.start())));
            }
            String word = m.group();
            if (hasAsciiLetter(word)) {
                out.add(new TheoryInline.Word(word, word.replace('\u2019', '\'').toLowerCase(Locale.ROOT)));
            } else {
                out.add(new TheoryInline.Text(word));
            }
            last = m.end();
        }
        if (last < s.length()) {
            out.add(new TheoryInline.Text(s.substring(last)));
        }
    }

    /** Merges adjacent text tokens and drops empty ones. */
    private static List<TheoryInline> normalise(List<TheoryInline> tokens) {
        List<TheoryInline> merged = new ArrayList<>();
        for (TheoryInline token : tokens) {
            if (token instanceof TheoryInline.Text text) {
                if (text.text().isEmpty()) {
                    continue;
                }
                int last = merged.size() - 1;
                if (last >= 0 && merged.get(last) instanceof TheoryInline.Text previous) {
                    merged.set(last, new TheoryInline.Text(previous.text() + text.text()));
                    continue;
                }
            }
            merged.add(token);
        }
        return merged;
    }

    /** Code span content: newlines become spaces, and one space on each side is removed (CommonMark). */
    private static String codeText(String raw) {
        String s = raw.replace('\n', ' ');
        if (s.length() >= 2 && s.charAt(0) == ' ' && s.charAt(s.length() - 1) == ' ' && !s.isBlank()) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static int runLength(String text, int from, char c) {
        int j = from;
        while (j < text.length() && text.charAt(j) == c) {
            j++;
        }
        return j - from;
    }

    /** Index of the backtick run of exactly {@code run} characters that closes a code span, or -1. */
    private static int findBacktickClose(String text, int from, int run) {
        int j = from;
        while (j < text.length()) {
            if (text.charAt(j) == '`') {
                int r = runLength(text, j, '`');
                if (r == run) {
                    return j;
                }
                j += r;
            } else {
                j++;
            }
        }
        return -1;
    }

    /** Index of the {@code ]} matching the {@code [} at {@code open}, or -1. */
    private static int findBracketClose(String text, int open) {
        int depth = 0;
        int j = open + 1;
        while (j < text.length()) {
            char ch = text.charAt(j);
            if (ch == '\\') {
                j += 2;
                continue;
            }
            if (ch == '`') {
                int r = runLength(text, j, '`');
                int close = findBacktickClose(text, j + r, r);
                j = close >= 0 ? close + r : j + r;
                continue;
            }
            if (ch == '[') {
                depth++;
            } else if (ch == ']') {
                if (depth == 0) {
                    return j;
                }
                depth--;
            }
            j++;
        }
        return -1;
    }

    /** Index of the {@code )} matching the {@code (} at {@code open}, or -1. */
    private static int findParenClose(String text, int open) {
        int depth = 0;
        for (int j = open; j < text.length(); j++) {
            char ch = text.charAt(j);
            if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
                if (depth == 0) {
                    return j;
                }
            }
        }
        return -1;
    }

    private static boolean hasAsciiLetter(String s) {
        for (int k = 0; k < s.length(); k++) {
            char ch = s.charAt(k);
            if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAsciiAlnum(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch >= '0' && ch <= '9');
    }
}
