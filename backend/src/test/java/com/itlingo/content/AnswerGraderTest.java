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
        // Placeholder words are not articles ("a" is one since E4).
        List<String> abc = List.of("p", "b", "c");
        assertThat(AnswerGrader.wordDistance(abc, abc)).isZero();
        assertThat(AnswerGrader.wordDistance(List.of("p", "c"), abc)).isEqualTo(1);
        assertThat(AnswerGrader.wordDistance(List.of("p", "x", "b", "c"), abc)).isEqualTo(1);
        assertThat(AnswerGrader.wordDistance(List.of("p", "x", "c"), abc)).isEqualTo(1);
        assertThat(AnswerGrader.wordDistance(List.of(), abc)).isEqualTo(3);
        assertThat(AnswerGrader.wordDistance(List.of("c", "b", "p"), abc)).isEqualTo(2);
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
        assertThat(AnswerGrader.score("p b c d e x", "p b c d e f")).isEqualTo(83);
        // Far more words than the accepted answer: the distance exceeds its length, clamped to 0.
        assertThat(AnswerGrader.score("x y z w v", "p b")).isZero();
        assertThat(AnswerGrader.score("", "p b")).isZero();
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
        // 8 words, only the article "the" missing (cost 0.3): 1 - 0.3 / 8 = 96.25 -> 96
        assertThat(grade.score()).isEqualTo(96);
        assertThat(grade.articleOnly()).isTrue();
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
        assertThat(AnswerGrader.grade("anything", List.of())).isEqualTo(new AnswerGrader.Grade(0, false, null, false));
    }

    // --- article weight (E4) ---

    @Test
    void shouldCostArticleEditsThreeTenthsOfAWord() {
        List<String> accepted = List.of("the", "build", "is", "green");
        assertThat(AnswerGrader.wordDistance(List.of("build", "is", "green"), accepted)).isEqualTo(0.3);
        assertThat(AnswerGrader.wordDistance(List.of("a", "build", "is", "green"), accepted)).isEqualTo(0.3);
        assertThat(AnswerGrader.wordDistance(List.of("the", "the", "build", "is", "green"), accepted))
                .isEqualTo(0.3);
        // An article replaced by a content word (or the reverse) is an ordinary substitution.
        assertThat(AnswerGrader.wordDistance(List.of("our", "build", "is", "green"), accepted)).isEqualTo(1.0);
    }

    @Test
    void shouldPassASingleMissingTheWithArticleOnly() {
        AnswerGrader.Grade grade = AnswerGrader.grade("release is planned for friday",
                List.of("The release is planned for Friday."));

        // 6 words, 1 - 0.3 / 6 = 95
        assertThat(grade).isEqualTo(new AnswerGrader.Grade(95, true, "The release is planned for Friday.", true));
    }

    @Test
    void shouldPassTwoArticleErrors() {
        AnswerGrader.Grade grade = AnswerGrader.grade("I fixed bug in a login form",
                List.of("I fixed a bug in the login form."));

        // 8 words, missing "a" + "a" instead of "the": 1 - 0.6 / 8 = 92.5 -> 92
        assertThat(grade.score()).isEqualTo(92);
        assertThat(grade.passed()).isTrue();
        assertThat(grade.articleOnly()).isTrue();
    }

    @Test
    void shouldFailAWrongContentWordWithOneArticleError() {
        AnswerGrader.Grade grade = AnswerGrader.grade("can you check my request",
                List.of("Can you review the request"));

        // 5 words, "check" for "review" 1 + "my" for "the" 1 (content for article): 1 - 2 / 5 = 60
        assertThat(grade.score()).isEqualTo(60);
        assertThat(grade.passed()).isFalse();
        assertThat(grade.articleOnly()).isFalse();

        AnswerGrader.Grade missing = AnswerGrader.grade("can you check request",
                List.of("Can you review the request"));
        // 5 words, 1 + 0.3: 1 - 1.3 / 5 = 74
        assertThat(missing.score()).isEqualTo(74);
        assertThat(missing.passed()).isFalse();
        assertThat(missing.articleOnly()).isFalse();
    }

    @Test
    void shouldPassArticleSubstitutionWithArticleOnly() {
        AnswerGrader.Grade a = AnswerGrader.grade("I fixed a bug", List.of("I fixed the bug."));
        AnswerGrader.Grade an = AnswerGrader.grade("an release is ready", List.of("The release is ready"));

        // 4 words, 1 - 0.3 / 4 = 92.5 -> 92
        assertThat(a).isEqualTo(new AnswerGrader.Grade(92, true, "I fixed the bug.", true));
        assertThat(an).isEqualTo(new AnswerGrader.Grade(92, true, "The release is ready", true));
    }

    @Test
    void shouldNotSetArticleOnlyForAnExactMatchOrOtherErrors() {
        assertThat(AnswerGrader.grade("The release is ready!", List.of("the release is ready")))
                .isEqualTo(new AnswerGrader.Grade(100, true, "the release is ready", false));
        assertThat(AnswerGrader.grade("the release is done", List.of("The release is ready")).articleOnly())
                .isFalse();
        // Swapped content words are ordinary edits, so this is not an article-only difference.
        assertThat(AnswerGrader.grade("the is release ready", List.of("The release is ready")).articleOnly())
                .isFalse();
        // A misplaced article is: deleting and re-inserting it costs 0.3 + 0.3, 1 - 0.6 / 4 = 85.
        assertThat(AnswerGrader.grade("release the is ready", List.of("The release is ready")))
                .isEqualTo(new AnswerGrader.Grade(85, true, "The release is ready", true));
    }

    @Test
    void shouldPreferTheExactAcceptedAnswerOverAnArticleVariant() {
        AnswerGrader.Grade grade = AnswerGrader.grade("I fixed the bug",
                List.of("I fixed a bug.", "I fixed the bug."));

        assertThat(grade).isEqualTo(new AnswerGrader.Grade(100, true, "I fixed the bug.", false));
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
