package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * JSON shape of the block and inline model (ADR 0013, contract in the theory plan). The controller test covers
 * only some types through MockMvc; this test serialises each type with a plain Jackson mapper that uses the same
 * annotations.
 */
class TheoryJsonShapeTest {

    private final JsonMapper mapper = new JsonMapper();

    private JsonNode json(Object value) {
        return mapper.valueToTree(value);
    }

    private static TheoryInline.Word word(String text) {
        return new TheoryInline.Word(text, text.toLowerCase());
    }

    @Test
    void shouldSerializeWordWithTextAndNormalisedKey() {
        JsonNode node = json(new TheoryInline.Word("Thread\u2019s", "thread's"));

        assertThat(node.get("type").asString()).isEqualTo("word");
        assertThat(node.get("text").asString()).isEqualTo("Thread\u2019s");
        assertThat(node.get("key").asString()).isEqualTo("thread's");
    }

    @Test
    void shouldSerializeListWithOrderedFlagAndDepthOfEveryItem() {
        JsonNode node = json(new TheoryBlock.ListBlock(false, List.of(
                new TheoryBlock.ListItem(0, List.of(word("outer"))),
                new TheoryBlock.ListItem(1, List.of(word("inner"))))));

        assertThat(node.get("type").asString()).isEqualTo("list");
        assertThat(node.get("ordered").asBoolean()).isFalse();
        assertThat(node.get("items").get(0).get("depth").asInt()).isZero();
        assertThat(node.get("items").get(1).get("depth").asInt()).isEqualTo(1);
        assertThat(node.get("items").get(1).get("inlines").get(0).get("type").asString()).isEqualTo("word");
    }

    @Test
    void shouldSerializeTableWithHeadRowsAndCellsAsInlineArrays() {
        JsonNode node = json(new TheoryBlock.Table(
                List.of(List.of(word("Name"))),
                List.of(List.of(List.of(new TheoryInline.Text("x"))))));

        assertThat(node.get("type").asString()).isEqualTo("table");
        assertThat(node.get("head").get(0).get(0).get("type").asString()).isEqualTo("word");
        assertThat(node.get("rows").get(0).get(0).get(0).get("type").asString()).isEqualTo("text");
        assertThat(node.get("rows").get(0).get(0).get(0).get("text").asString()).isEqualTo("x");
    }

    @Test
    void shouldSerializeImageWithSrcAndAlt() {
        JsonNode node = json(new TheoryBlock.Image("images/SQL/image.png", "Rank function"));

        assertThat(node.get("type").asString()).isEqualTo("image");
        assertThat(node.get("src").asString()).isEqualTo("images/SQL/image.png");
        assertThat(node.get("alt").asString()).isEqualTo("Rank function");
    }

    @Test
    void shouldSerializeQuoteAndHeadingWithLevelAndId() {
        JsonNode quote = json(new TheoryBlock.Quote(List.of(word("note"), new TheoryInline.Break())));
        JsonNode heading = json(new TheoryBlock.Heading(3, "what-is-oop", List.of(word("What"))));

        assertThat(quote.get("type").asString()).isEqualTo("quote");
        assertThat(quote.get("inlines").get(1).get("type").asString()).isEqualTo("br");
        assertThat(heading.get("type").asString()).isEqualTo("heading");
        assertThat(heading.get("level").asInt()).isEqualTo(3);
        assertThat(heading.get("id").asString()).isEqualTo("what-is-oop");
    }

    @Test
    void shouldSerializeRuleAsTypeOnly() {
        JsonNode node = json(new TheoryBlock.Rule());

        assertThat(node.get("type").asString()).isEqualTo("rule");
        assertThat(node.size()).isEqualTo(1);
    }

    @Test
    void shouldSerializeLinkToChapterWithAnchorWithoutHref() {
        JsonNode node = json(new TheoryInline.Link(List.of(word("what")), "oop", "what-is-oop", null));

        assertThat(node.get("type").asString()).isEqualTo("link");
        assertThat(node.get("chapter").asString()).isEqualTo("oop");
        assertThat(node.get("anchor").asString()).isEqualTo("what-is-oop");
        assertThat(node.has("href")).isFalse();
    }

    @Test
    void shouldSerializeLinkToChapterWithoutAnchorWithoutAnchorField() {
        JsonNode node = json(new TheoryInline.Link(List.of(word("core")), "core", null, null));

        assertThat(node.get("chapter").asString()).isEqualTo("core");
        assertThat(node.has("anchor")).isFalse();
        assertThat(node.has("href")).isFalse();
    }

    @Test
    void shouldSerializeExternalLinkWithHrefWithoutChapterOrAnchor() {
        JsonNode node = json(new TheoryInline.Link(List.of(word("Habr")), null, null, "https://habr.com/ru/post/1/"));

        assertThat(node.get("type").asString()).isEqualTo("link");
        assertThat(node.get("href").asString()).isEqualTo("https://habr.com/ru/post/1/");
        assertThat(node.has("chapter")).isFalse();
        assertThat(node.has("anchor")).isFalse();
    }

    @Test
    void shouldSerializeInlineCodeStrongEmAndBreakWithTheirTypeNames() {
        assertThat(json(new TheoryInline.Code("final")).get("type").asString()).isEqualTo("code");
        assertThat(json(new TheoryInline.Code("final")).get("text").asString()).isEqualTo("final");
        assertThat(json(new TheoryInline.Strong(List.of(word("a")))).get("type").asString()).isEqualTo("strong");
        assertThat(json(new TheoryInline.Em(List.of(word("a")))).get("type").asString()).isEqualTo("em");
        assertThat(json(new TheoryInline.Break()).get("type").asString()).isEqualTo("br");
        assertThat(json(new TheoryInline.Break()).size()).isEqualTo(1);
    }
}
