package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InlineParserTest {

    private static final LinkTargets TARGETS = new LinkTargets(
            Map.of("oop.md", "oop", "core.md", "core"),
            Map.of("oop", Set.of("what-is-oop"), "core", Set.of("java-core")));

    private static List<TheoryInline> parse(String text) {
        return new InlineParser("oop", TARGETS).parse(text);
    }

    /** Compact rendering used by the assertions: w: word, t: text, c: code, br, strong[..], em[..], link(..). */
    private static String show(List<TheoryInline> tokens) {
        StringBuilder sb = new StringBuilder();
        for (TheoryInline token : tokens) {
            if (sb.length() > 0) {
                sb.append('|');
            }
            if (token instanceof TheoryInline.Word word) {
                sb.append("w:").append(word.text());
            } else if (token instanceof TheoryInline.Text text) {
                sb.append("t:").append(text.text());
            } else if (token instanceof TheoryInline.Code code) {
                sb.append("c:").append(code.text());
            } else if (token instanceof TheoryInline.Break) {
                sb.append("br");
            } else if (token instanceof TheoryInline.Strong strong) {
                sb.append("strong[").append(show(strong.inlines())).append(']');
            } else if (token instanceof TheoryInline.Em em) {
                sb.append("em[").append(show(em.inlines())).append(']');
            } else if (token instanceof TheoryInline.Link link) {
                sb.append("link(");
                if (link.href() != null) {
                    sb.append(link.href());
                } else {
                    sb.append(link.chapter());
                    if (link.anchor() != null) {
                        sb.append('#').append(link.anchor());
                    }
                }
                sb.append(")[").append(show(link.inlines())).append(']');
            }
        }
        return sb.toString();
    }

    @Test
    void shouldSplitPlainTextIntoWordsAndTextTokens() {
        assertThat(show(parse("Java is fast."))).isEqualTo("w:Java|t: |w:is|t: |w:fast|t:.");
    }

    @Test
    void shouldKeepApostropheInsideWordAndNormaliseItsKey() {
        List<TheoryInline> tokens = parse("Thread\u2019s pool");

        assertThat(tokens.get(0)).isEqualTo(new TheoryInline.Word("Thread\u2019s", "thread's"));
        assertThat(show(tokens)).isEqualTo("w:Thread’s|t: |w:pool");
    }

    @Test
    void shouldKeepPureNumbersAsPlainText() {
        assertThat(show(parse("Java 8 has 42 items"))).isEqualTo("w:Java|t: 8 |w:has|t: 42 |w:items");
    }

    @Test
    void shouldReturnInlineCodeAsNotClickableCodeToken() {
        assertThat(show(parse("use `final` keyword"))).isEqualTo("w:use|t: |c:final|t: |w:keyword");
    }

    @Test
    void shouldParseStrongAndEmphasisWithStarsAndUnderscores() {
        assertThat(show(parse("**bold** and _em_ and *it*")))
                .isEqualTo("strong[w:bold]|t: |w:and|t: |em[w:em]|t: |w:and|t: |em[w:it]");
    }

    @Test
    void shouldParseTripleMarkersAsEmphasisAroundStrong() {
        assertThat(show(parse("___O(N)___."))).isEqualTo("em[strong[w:O|t:(|w:N|t:)]]|t:.");
    }

    @Test
    void shouldNotTreatUnderscoresInsideIdentifiersAsEmphasis() {
        assertThat(show(parse("snake_case"))).isEqualTo("w:snake|t:_|w:case");
    }

    @Test
    void shouldNotLetEscapedStarCloseEmphasis() {
        // An escaped star is text: the emphasis ends at the last star only.
        assertThat(show(parse("*a\\*b*"))).isEqualTo("em[w:a|t:*|w:b]");
    }

    @Test
    void shouldKeepEscapedBackticksInsideEmphasisAsLiteralText() {
        // Source core.md: _\`Error: Main method not found\`_ (escaped backticks inside italics).
        assertThat(show(parse("_\\`Error: Main method not found\\`_.")))
                .isEqualTo("em[t:`|w:Error|t:: |w:Main|t: |w:method|t: |w:not|t: |w:found|t:`]|t:.");
    }

    @Test
    void shouldLinkToOtherChapterAndAnchorOfSameChapter() {
        assertThat(show(parse("see [Core](core.md#java-core)")))
                .isEqualTo("w:see|t: |link(core#java-core)[w:Core]");
        assertThat(show(parse("[what](#what-is-oop)"))).isEqualTo("link(oop#what-is-oop)[w:what]");
    }

    @Test
    void shouldKeepUnknownInternalTargetsAsPlainWords() {
        assertThat(show(parse("[Interview questions](README.md)")))
                .isEqualTo("w:Interview|t: |w:questions");
        assertThat(show(parse("[Back](#no-such-anchor)"))).isEqualTo("w:Back");
    }

    @Test
    void shouldCreateExternalLinkWithHref() {
        assertThat(show(parse("[Habr](https://habr.com/ru/post/454264/)")))
                .isEqualTo("link(https://habr.com/ru/post/454264/)[w:Habr]");
    }

    @Test
    void shouldMapBrTagToBreakToken() {
        assertThat(show(parse("a<br>b"))).isEqualTo("w:a|br|w:b");
    }

    @Test
    void shouldMapStrongTagToStrongToken() {
        assertThat(show(parse("<strong>bold</strong>"))).isEqualTo("strong[w:bold]");
    }

    @Test
    void shouldKeepRawTypeParametersAsPlainTextWithoutSplittingThem() {
        assertThat(show(parse("List<T> and <String>"))).isEqualTo("w:List|t:<T> |w:and|t: <String>");
    }

    @Test
    void shouldReturnEmptyListForEmptyText() {
        assertThat(parse("")).isEmpty();
    }

    @Test
    void shouldKeepApostropheAtWordEdgeAsPlainText() {
        assertThat(show(parse("'Java' and Java\u2019s"))).isEqualTo("t:'|w:Java|t:' |w:and|t: |w:Java’s");
    }

    @Test
    void shouldTreatWordsMixingLettersAndDigitsAsWords() {
        assertThat(show(parse("ES6 and 2nd"))).isEqualTo("w:ES6|t: |w:and|t: |w:2nd");
    }

    @Test
    void shouldLinkToChapterWithoutAnchorAsWholeChapterLink() {
        assertThat(show(parse("[Core](core.md)"))).isEqualTo("link(core)[w:Core]");
    }

    @Test
    void shouldKeepWordsOfLinkToOtherChapterWithUnknownAnchor() {
        assertThat(show(parse("[Core](core.md#no-such-anchor)"))).isEqualTo("w:Core");
    }

    @Test
    void shouldIgnoreLinkTitleAndKeepTarget() {
        assertThat(show(parse("[Core](core.md \"Core chapter\")"))).isEqualTo("link(core)[w:Core]");
    }

    @Test
    void shouldMapBrVariantWithSlashAndUpperCaseToBreakToken() {
        assertThat(show(parse("a<BR/>b"))).isEqualTo("w:a|br|w:b");
    }
}
