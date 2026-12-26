package com.itlingo.theory;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.List;

/**
 * Block of a theory chapter (ADR 0013). The JSON property {@code type} names the kind: {@code heading},
 * {@code paragraph}, {@code list}, {@code code}, {@code table}, {@code image}, {@code quote}, {@code rule}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = TheoryBlock.Heading.class, name = "heading"),
        @JsonSubTypes.Type(value = TheoryBlock.Paragraph.class, name = "paragraph"),
        @JsonSubTypes.Type(value = TheoryBlock.ListBlock.class, name = "list"),
        @JsonSubTypes.Type(value = TheoryBlock.Code.class, name = "code"),
        @JsonSubTypes.Type(value = TheoryBlock.Table.class, name = "table"),
        @JsonSubTypes.Type(value = TheoryBlock.Image.class, name = "image"),
        @JsonSubTypes.Type(value = TheoryBlock.Quote.class, name = "quote"),
        @JsonSubTypes.Type(value = TheoryBlock.Rule.class, name = "rule")
})
public sealed interface TheoryBlock {

    /** Heading of level 1 to 4; {@code id} is the anchor used by links such as {@code #what-is-oop}. */
    record Heading(int level, String id, List<TheoryInline> inlines) implements TheoryBlock {
    }

    record Paragraph(List<TheoryInline> inlines) implements TheoryBlock {
    }

    /** A list; nested items carry their depth (0 for top level). {@code ordered} comes from the first item. */
    record ListBlock(boolean ordered, List<ListItem> items) implements TheoryBlock {
    }

    /** A fenced code block. The text is raw and never parsed. {@code language} may be empty. */
    record Code(String language, String text) implements TheoryBlock {
    }

    /** A table: {@code head} is one row of cells, {@code rows} are the body rows. */
    record Table(List<List<TheoryInline>> head, List<List<List<TheoryInline>>> rows) implements TheoryBlock {
    }

    /** An image; {@code src} is relative to the course folder, for example {@code images/SQL/image.png}. */
    record Image(String src, String alt) implements TheoryBlock {
    }

    record Quote(List<TheoryInline> inlines) implements TheoryBlock {
    }

    /** A horizontal rule ({@code ---}). */
    record Rule() implements TheoryBlock {
    }

    record ListItem(int depth, List<TheoryInline> inlines) {
    }
}
