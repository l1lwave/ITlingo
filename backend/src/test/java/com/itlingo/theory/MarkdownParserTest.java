package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MarkdownParserTest {

    private static final LinkTargets TARGETS = new LinkTargets(
            Map.of("oop.md", "oop"), Map.of("oop", Set.of("what-is-oop")));

    private static List<TheoryBlock> parse(String markdown) {
        return new MarkdownParser("oop", TARGETS).parse(markdown);
    }

    @Test
    void shouldBuildHeadingLevelAndAnchorFromPlainTextWithoutMarkers() {
        List<TheoryBlock> blocks = parse("# What is _OOP_?");

        TheoryBlock.Heading heading = (TheoryBlock.Heading) blocks.get(0);
        assertThat(heading.level()).isEqualTo(1);
        assertThat(heading.id()).isEqualTo("what-is-oop");
        assertThat(heading.inlines()).hasSize(6);
    }

    @Test
    void shouldBuildAnchorFromQuotedWordsAndNumberRepeatsWithSuffix() {
        List<TheoryBlock> blocks = parse("### What is _\"encapsulation\"_?\n## Same\n## Same ##");

        assertThat(((TheoryBlock.Heading) blocks.get(0)).id()).isEqualTo("what-is-encapsulation");
        assertThat(((TheoryBlock.Heading) blocks.get(0)).level()).isEqualTo(3);
        assertThat(((TheoryBlock.Heading) blocks.get(1)).id()).isEqualTo("same");
        assertThat(((TheoryBlock.Heading) blocks.get(2)).id()).isEqualTo("same-1");
        assertThat(((TheoryBlock.Heading) blocks.get(2)).inlines())
                .containsExactly(new TheoryInline.Word("Same", "same"));
    }

    @Test
    void shouldKeepAnchorRulesForPunctuationAndSlashes() {
        assertThat(MarkdownParser.anchorOf("Input/output streams in Java")).isEqualTo("inputoutput-streams-in-java");
        assertThat(MarkdownParser.anchorOf("Make a HashMap from a HashSet<Map.Entry<K, V>>."))
                .isEqualTo("make-a-hashmap-from-a-hashsetmapentryk-v");
    }

    @Test
    void shouldKeepFencedCodeWithHtmlInsideRawAndUnparsed() {
        List<TheoryBlock> blocks = parse("```html\n<head>\n<T> *not em*\n\n</head>\n```");

        assertThat(blocks).containsExactly(new TheoryBlock.Code("html", "<head>\n<T> *not em*\n\n</head>"));
    }

    @Test
    void shouldReadFenceWithoutLanguageAsEmptyLanguage() {
        assertThat(parse("```\nplain\n```")).containsExactly(new TheoryBlock.Code("", "plain"));
    }

    @Test
    void shouldParseTableWithHeadAndRowsAndKeepPipesInsideCode() {
        List<TheoryBlock> blocks = parse("| Name | Meaning |\n|:-----|-----|\n| `a|b` | _x_ |\n| one | two |");

        TheoryBlock.Table table = (TheoryBlock.Table) blocks.get(0);
        assertThat(table.head()).hasSize(2);
        assertThat(table.rows()).hasSize(2);
        assertThat(table.rows().get(0).get(0)).containsExactly(new TheoryInline.Code("a|b"));
        assertThat(table.rows().get(0).get(1)).containsExactly(new TheoryInline.Em(
                List.of(new TheoryInline.Word("x", "x"))));
        assertThat(table.rows().get(1).get(1)).containsExactly(new TheoryInline.Word("two", "two"));
    }

    @Test
    void shouldNestListItemsByIndentationAndKeepOrder() {
        List<TheoryBlock> blocks = parse("+ one\n    + two\n        + three\n+ four");

        TheoryBlock.ListBlock list = (TheoryBlock.ListBlock) blocks.get(0);
        assertThat(list.ordered()).isFalse();
        assertThat(list.items()).extracting(TheoryBlock.ListItem::depth).containsExactly(0, 1, 2, 0);
        assertThat(list.items().get(3).inlines()).containsExactly(new TheoryInline.Word("four", "four"));
    }

    @Test
    void shouldMarkNumberedListAsOrdered() {
        List<TheoryBlock> blocks = parse("1. first\n2. second");

        assertThat(((TheoryBlock.ListBlock) blocks.get(0)).ordered()).isTrue();
        assertThat(((TheoryBlock.ListBlock) blocks.get(0)).items()).hasSize(2);
    }

    @Test
    void shouldKeepItemsSeparatedByBlankLineInOneList() {
        List<TheoryBlock> blocks = parse("+ a\n\n+ b");

        assertThat(blocks).hasSize(1);
        assertThat(((TheoryBlock.ListBlock) blocks.get(0)).items()).hasSize(2);
    }

    @Test
    void shouldAppendIndentedContinuationLineToItem() {
        List<TheoryBlock> blocks = parse("* **Description**\n    more text");

        List<TheoryInline> inlines = ((TheoryBlock.ListBlock) blocks.get(0)).items().get(0).inlines();
        assertThat(inlines).containsExactly(
                new TheoryInline.Strong(List.of(new TheoryInline.Word("Description", "description"))),
                new TheoryInline.Text(" "),
                new TheoryInline.Word("more", "more"),
                new TheoryInline.Text(" "),
                new TheoryInline.Word("text", "text"));
    }

    @Test
    void shouldKeepLinkToOtherChapterInParagraph() {
        List<TheoryBlock> blocks = parse("Read [what](oop.md#what-is-oop) first.");

        TheoryBlock.Paragraph paragraph = (TheoryBlock.Paragraph) blocks.get(0);
        assertThat(paragraph.inlines().get(2)).isEqualTo(new TheoryInline.Link(
                List.of(new TheoryInline.Word("what", "what")), "oop", "what-is-oop", null));
    }

    @Test
    void shouldParseQuoteWithBlankLineAsTwoParagraphsSeparatedByBreak() {
        List<TheoryBlock> blocks = parse("> line one\n>\n> line two");

        assertThat(blocks).containsExactly(new TheoryBlock.Quote(List.of(
                new TheoryInline.Word("line", "line"),
                new TheoryInline.Text(" "),
                new TheoryInline.Word("one", "one"),
                new TheoryInline.Break(),
                new TheoryInline.Word("line", "line"),
                new TheoryInline.Text(" "),
                new TheoryInline.Word("two", "two"))));
    }

    @Test
    void shouldParseRuleBetweenParagraphs() {
        List<TheoryBlock> blocks = parse("first\n\n---\n\nsecond");

        assertThat(blocks).hasSize(3);
        assertThat(blocks.get(1)).isEqualTo(new TheoryBlock.Rule());
        assertThat(blocks.get(2)).isInstanceOf(TheoryBlock.Paragraph.class);
    }

    @Test
    void shouldParseImageLineWithEmptyAltAsImageBlock() {
        assertThat(parse("![ ](images/SQL/image.png)"))
                .containsExactly(new TheoryBlock.Image("images/SQL/image.png", ""));
    }

    @Test
    void shouldJoinParagraphLinesWithSpaceAndKeepTwoSpaceHardBreak() {
        List<TheoryBlock> blocks = parse("first line\nsecond line  \nthird");

        assertThat(blocks).containsExactly(new TheoryBlock.Paragraph(List.of(
                new TheoryInline.Word("first", "first"),
                new TheoryInline.Text(" "),
                new TheoryInline.Word("line", "line"),
                new TheoryInline.Text(" "),
                new TheoryInline.Word("second", "second"),
                new TheoryInline.Text(" "),
                new TheoryInline.Word("line", "line"),
                new TheoryInline.Break(),
                new TheoryInline.Word("third", "third"))));
    }

    @Test
    void shouldParseEmptyMarkdownAsNoBlocks() {
        assertThat(parse("")).isEmpty();
    }

    @Test
    void shouldCapHeadingLevelAtFourForDeeperHeadings() {
        List<TheoryBlock> blocks = parse("##### Deep one\n###### Deepest");

        assertThat(((TheoryBlock.Heading) blocks.get(0)).level()).isEqualTo(4);
        assertThat(((TheoryBlock.Heading) blocks.get(0)).id()).isEqualTo("deep-one");
        assertThat(((TheoryBlock.Heading) blocks.get(1)).level()).isEqualTo(4);
        assertThat(((TheoryBlock.Heading) blocks.get(1)).id()).isEqualTo("deepest");
    }

    @Test
    void shouldKeepUnderscoreInsideWordAndHyphenInHeadingId() {
        List<TheoryBlock> blocks = parse("## Using snake_case and Java-8 styles");

        assertThat(((TheoryBlock.Heading) blocks.get(0)).id()).isEqualTo("using-snake_case-and-java-8-styles");
    }

    // The third "Same" must not get "same-1", which the second heading already has. Input
    // "## Same / ## Same-1 / ## Same" gives ids [same, same-1, same-2].
    @Test
    void shouldGiveDifferentIdsWhenRepeatedHeadingCollidesWithSuffixedHeading() {
        List<TheoryBlock> blocks = parse("## Same\n## Same-1\n## Same");

        List<String> ids = blocks.stream().map(block -> ((TheoryBlock.Heading) block).id()).toList();
        assertThat(ids).containsExactly("same", "same-1", "same-2");
    }

    @Test
    void shouldKeepAltTextOfStandaloneImage() {
        assertThat(parse("![Stack frames](images/SQL/image.png)"))
                .containsExactly(new TheoryBlock.Image("images/SQL/image.png", "Stack frames"));
    }
}
