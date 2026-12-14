package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class QuestionOptionTest {

    @Test
    void shouldReturnRussianOptionTextWhenLangIsRuAndTextRuIsPresent() {
        QuestionOption option = new QuestionOption("final", "финальный");

        assertThat(option.text(Lang.RU)).isEqualTo("финальный");
    }

    @Test
    void shouldReturnEnglishOptionTextWhenLangIsRuAndTextRuIsNull() {
        QuestionOption option = new QuestionOption("abstract", null);

        assertThat(option.text(Lang.RU)).isEqualTo("abstract");
    }

    @Test
    void shouldReturnEnglishOptionTextWhenLangIsEnEvenIfTextRuIsPresent() {
        QuestionOption option = new QuestionOption("final", "финальный");

        assertThat(option.text(Lang.EN)).isEqualTo("final");
    }

    @Test
    void shouldCompareOptionsByBothTexts() {
        assertThat(new QuestionOption("final", "финальный"))
                .isEqualTo(new QuestionOption("final", "финальный"))
                .isNotEqualTo(new QuestionOption("final", null));
    }
}
