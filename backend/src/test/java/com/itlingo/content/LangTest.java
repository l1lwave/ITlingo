package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class LangTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void shouldParseNullAndBlankAsEnglish(String value) {
        assertThat(Lang.parse(value)).isEqualTo(Lang.EN);
    }

    @Test
    void shouldParseEnAsEnglish() {
        assertThat(Lang.parse("en")).isEqualTo(Lang.EN);
        assertThat(Lang.parse("EN")).isEqualTo(Lang.EN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ru", "RU", "Ru", " Ru ", "rU\t"})
    void shouldParseRuInAnyCaseAndWithSurroundingSpacesAsRussian(String value) {
        assertThat(Lang.parse(value)).isEqualTo(Lang.RU);
    }

    @ParameterizedTest
    @ValueSource(strings = {"de", "xx", "ru-RU", "russian"})
    void shouldParseUnknownValuesAsEnglishWithoutError(String value) {
        // ADR 0003: anything other than "ru" means English, so a bad query parameter never fails the request.
        assertThat(Lang.parse(value)).isEqualTo(Lang.EN);
    }

    @Test
    @DisplayName("pick returns the Russian text in RU when it is present")
    void shouldPickRussianTextInRussianWhenPresent() {
        assertThat(Lang.RU.pick("Hello", "Привет")).isEqualTo("Привет");
    }

    @Test
    void shouldPickEnglishTextInRussianWhenRussianIsNull() {
        assertThat(Lang.RU.pick("Hello", null)).isEqualTo("Hello");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldPickEnglishTextInRussianWhenRussianIsBlank(String russian) {
        assertThat(Lang.RU.pick("Hello", russian)).isEqualTo("Hello");
    }

    @Test
    void shouldAlwaysPickEnglishTextInEnglishEvenWhenRussianIsPresent() {
        assertThat(Lang.EN.pick("Hello", "Привет")).isEqualTo("Hello");
        assertThat(Lang.EN.pick("Hello", null)).isEqualTo("Hello");
    }
}
