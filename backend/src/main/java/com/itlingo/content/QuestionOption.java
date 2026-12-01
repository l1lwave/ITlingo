package com.itlingo.content;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/** One answer option of a question, stored in {@code question_options}. Immutable value object. */
@Embeddable
public class QuestionOption {

    @Column(name = "option_text", nullable = false, length = 500)
    private String text;

    @Column(name = "option_text_ru", length = 500)
    private String textRu;

    protected QuestionOption() {
    }

    public QuestionOption(String text, String textRu) {
        this.text = text;
        this.textRu = textRu;
    }

    public String getText() { return text; }
    public String getTextRu() { return textRu; }

    public String text(Lang lang) {
        return lang.pick(text, textRu);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof QuestionOption other)) {
            return false;
        }
        return Objects.equals(text, other.text) && Objects.equals(textRu, other.textRu);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, textRu);
    }
}
