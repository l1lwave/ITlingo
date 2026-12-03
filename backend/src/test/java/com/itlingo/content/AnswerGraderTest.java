package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

// Pure functions; no Spring, no database.
class AnswerGraderTest {

    @Test
    void shouldLowercaseStripPunctuationAndCollapseSpaces() {
        assertThat(AnswerGrader.normalize("  I fixed   a BUG,  in the login-form!! ")).isEqualTo("i fixed a bug in the login form");
    }

    @Test
    void shouldTreatAllApostrophesTheSameAndJoinTheWord() {
        String expected = "ive fixed it";
        assertThat(AnswerGrader.normalize("I've fixed it")).isEqualTo(expected);
        assertThat(AnswerGrader.normalize("I’ve fixed it")).isEqualTo(expected);
        assertThat(AnswerGrader.normalize("I‘ve fixed it")).isEqualTo(expected);
        assertThat(AnswerGrader.normalize("I`ve fixed it")).isEqualTo(expected);
        assertThat(AnswerGrader.normalize("I´ve fixed it")).isEqualTo(expected);
        assertThat(AnswerGrader.normalize("Ive fixed it")).isEqualTo(expected);
    }

    @Test
    void shouldStripAllKindsOfQuotes() {
        assertThat(AnswerGrader.normalize("«Релиз» “готов” \"сегодня\" „да“")).isEqualTo("релиз готов сегодня да");
    }

    @Test
    void shouldReplaceYoWithYeIncludingDecomposedForm() {
        assertThat(AnswerGrader.normalize("Всё ЁЛКА")).isEqualTo("все елка");
        assertThat(AnswerGrader.normalize("Всё")).isEqualTo("все");
    }

    @Test
    void shouldReturnEmptyStringForNullBlankOrPunctuationOnly() {
        assertThat(AnswerGrader.normalize(null)).isEmpty();
        assertThat(AnswerGrader.normalize("   ")).isEmpty();
        assertThat(AnswerGrader.normalize("?!...")).isEmpty();
        assertThat(AnswerGrader.words("?!")).isEmpty();
    }

    @Test
    void shouldCountWordInsertionsDeletionsAndSubstitutions() {
        List<String> abc = List.of("a", "b", "c");
        assertThat(AnswerGrader.wordDistance(abc, abc)).isZero();
        assertThat(AnswerGrader.wordDistance(List.of("a", "c"), abc)).isEqualTo(1);
        assertThat(AnswerGrader.wordDistance(List.of("a", "x", "b", "c"), abc)).isEqualTo(1);
        assertThat(AnswerGrader.wordDistance(List.of("a", "x", "c"), abc)).isEqualTo(1);
        assertThat(AnswerGrader.wordDistance(List.of(), abc)).isEqualTo(3);
        assertThat(AnswerGrader.wordDistance(List.of("c", "b", "a"), abc)).isEqualTo(2);
    }

    @Test
    void shouldScoreExactMatchIgnoringCaseAndPunctuationAs100() {
        assertThat(AnswerGrader.score("i fixed a bug in the login form", "I fixed a bug in the login form."))
                .isEqualTo(100);
    }

    @Test
    void shouldScoreOneWrongWordOfFiveAs80AndOneOfFourAs75() {
        assertThat(AnswerGrader.score("can you check my request", "Can you review my request")).isEqualTo(80);
        assertThat(AnswerGrader.score("can you check it", "Can you review it")).isEqualTo(75);
    }

    @Test
    void shouldFloorTheScoreAndClampItAtZero() {
        // 1 - 1/6 = 83.33 -> 83
        assertThat(AnswerGrader.score("a b c d e x", "a b c d e f")).isEqualTo(83);
        // Far more words than the accepted answer: the distance exceeds its length, clamped to 0.
        assertThat(AnswerGrader.score("x y z w v", "a b")).isZero();
        assertThat(AnswerGrader.score("", "a b")).isZero();
    }

    @Test
    void shouldPassAtExactly80AndFailBelow() {
        AnswerGrader.Grade pass = AnswerGrader.grade("can you check my request", List.of("Can you review my request"));
        AnswerGrader.Grade fail = AnswerGrader.grade("can you check it", List.of("Can you review it"));

        assertThat(pass.passed()).isTrue();
        assertThat(pass.score()).isEqualTo(AnswerGrader.PASS_SCORE);
        assertThat(fail.passed()).isFalse();
    }

    @Test
    void shouldReturnTheBestAcceptedAnswerInItsOriginalForm() {
        List<String> accepted = List.of("I fixed a bug in the login form.", "I fixed the bug in the login form.",
                "I've fixed a bug in the login form.");

        AnswerGrader.Grade grade = AnswerGrader.grade("Ive fixed a bug in login form", accepted);

        assertThat(grade.expected()).isEqualTo("I've fixed a bug in the login form.");
        // 8 words, 1 missing -> 87
        assertThat(grade.score()).isEqualTo(87);
        assertThat(grade.passed()).isTrue();
    }

    @Test
    void shouldPreferTheFirstAcceptedAnswerOnTies() {
        AnswerGrader.Grade grade = AnswerGrader.grade("totally different", List.of("First answer", "Second answer"));

        assertThat(grade.expected()).isEqualTo("First answer");
        assertThat(grade.score()).isZero();
        assertThat(grade.passed()).isFalse();
    }

    @Test
    void shouldFailWithoutExpectedWhenThereAreNoAcceptedAnswers() {
        assertThat(AnswerGrader.grade("anything", List.of())).isEqualTo(new AnswerGrader.Grade(0, false, null));
    }

    @Test
    void shouldGradeRussianAnswersWithYoAndQuotes() {
        AnswerGrader.Grade grade = AnswerGrader.grade("релиз запланирован на пятницу",
                List.of("«Релиз» запланирован на пятницу."));
        AnswerGrader.Grade yo = AnswerGrader.grade("Всё готово", List.of("Все готово."));

        assertThat(grade.score()).isEqualTo(100);
        assertThat(yo.score()).isEqualTo(100);
    }
}
