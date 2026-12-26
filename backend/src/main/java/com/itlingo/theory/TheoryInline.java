package com.itlingo.theory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.List;

/**
 * Inline token of the theory model (ADR 0013). The JSON property {@code type} names the kind:
 * {@code word} (clickable), {@code text}, {@code code} (inline code), {@code strong}, {@code em},
 * {@code link}, {@code br}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = TheoryInline.Word.class, name = "word"),
        @JsonSubTypes.Type(value = TheoryInline.Text.class, name = "text"),
        @JsonSubTypes.Type(value = TheoryInline.Code.class, name = "code"),
        @JsonSubTypes.Type(value = TheoryInline.Strong.class, name = "strong"),
        @JsonSubTypes.Type(value = TheoryInline.Em.class, name = "em"),
        @JsonSubTypes.Type(value = TheoryInline.Link.class, name = "link"),
        @JsonSubTypes.Type(value = TheoryInline.Break.class, name = "br")
})
public sealed interface TheoryInline {

    /** A clickable word: ASCII letters and digits with inner apostrophes. {@code key} is the glossary key. */
    record Word(String text, String key) implements TheoryInline {
    }

    /** Plain text: punctuation, spaces and anything that is not a word. */
    record Text(String text) implements TheoryInline {
    }

    /** Inline code. Not clickable. */
    record Code(String text) implements TheoryInline {
    }

    record Strong(List<TheoryInline> inlines) implements TheoryInline {
    }

    record Em(List<TheoryInline> inlines) implements TheoryInline {
    }

    /** A link to another chapter or to an anchor (chapter and anchor set), or an external link (href set). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Link(List<TheoryInline> inlines, String chapter, String anchor, String href) implements TheoryInline {
    }

    /** A line break ({@code <br>} or a markdown hard break). */
    record Break() implements TheoryInline {
    }

    /** Concatenates the visible text of the tokens; used to build heading anchors. */
    static String plainText(List<TheoryInline> inlines) {
        StringBuilder sb = new StringBuilder();
        for (TheoryInline token : inlines) {
            if (token instanceof Word word) {
                sb.append(word.text());
            } else if (token instanceof Text text) {
                sb.append(text.text());
            } else if (token instanceof Code code) {
                sb.append(code.text());
            } else if (token instanceof Strong strong) {
                sb.append(plainText(strong.inlines()));
            } else if (token instanceof Em em) {
                sb.append(plainText(em.inlines()));
            } else if (token instanceof Link link) {
                sb.append(plainText(link.inlines()));
            } else if (token instanceof Break) {
                sb.append(' ');
            }
        }
        return sb.toString();
    }
}
