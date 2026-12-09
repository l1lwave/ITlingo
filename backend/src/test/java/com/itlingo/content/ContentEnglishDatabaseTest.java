package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterOption;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

// Checks the ten database lessons (theme 8 of plan 2026-12-10-english-themes-100-lessons). Needs no database.
class ContentEnglishDatabaseTest {

    private static final List<String> SLUGS = List.of(
            "en-database-01", "en-database-02", "en-database-03", "en-database-04", "en-database-05",
            "en-database-06", "en-database-07", "en-database-08", "en-database-09", "en-database-10");

    @Test
    void shouldHaveTenLessonsInOrderWithTheExpectedSlugsAndCourse() {
        // Touch StarterContent first: it must be initialized before the theme classes (see their javadoc).
        List<StarterTopic> topics = StarterContent.TOPICS.stream()
                .filter(t -> t.slug().startsWith("en-database-"))
                .toList();
        List<StarterTopic> own = ContentEnglishDatabase.TOPICS;

        assertThat(own).extracting(StarterTopic::slug).containsExactlyElementsOf(SLUGS);
        assertThat(topics).containsExactlyElementsOf(own);
        assertThat(own).allMatch(t -> "english-it".equals(t.course()));
        assertThat(own).extracting(StarterTopic::title).doesNotContainNull().doesNotContain("");
        assertThat(own).extracting(StarterTopic::titleRu).doesNotContainNull().doesNotContain("");
    }

    @Test
    void shouldHaveTenQuestionsAndFilledDescriptionsInEveryLesson() {
        for (StarterTopic topic : ContentEnglishDatabase.TOPICS) {
            assertThat(topic.questions()).as("questions of %s", topic.slug()).hasSize(10);
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        }
    }

    @Test
    void shouldHaveNonBlankExplanationsForEveryQuestion() {
        allQuestions().forEach(q -> {
            assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        });
    }

    @Test
    void shouldHaveOneCorrectIndexInsideTheOptionsOfEveryChoiceQuestion() {
        allQuestions().filter(q -> q.type().isOptionAnswer()).forEach(q -> {
            assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
            assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                    .isBetween(0, q.options().size() - 1);
            List<String> texts = q.options().stream().map(StarterOption::text).toList();
            assertThat(texts).as("option texts of %s", q.prompt()).doesNotHaveDuplicates();
        });
    }

    @Test
    void shouldAcceptOnlyAnswersOfAtMostFourWords() {
        allQuestions()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK
                        || q.type() == QuestionType.TRANSCRIBE)
                .forEach(q -> q.acceptedAnswers().forEach(answer -> assertThat(AnswerGrader.words(answer).size())
                        .as("words in accepted answer '%s' of %s", answer, q.prompt())
                        .isBetween(1, 4)));
    }

    @Test
    void shouldGiveWordBankOneOrTwoDecoysThatAreNotInTheReferenceAnswer() {
        allQuestions().filter(q -> q.type() == QuestionType.WORD_BANK).forEach(q -> {
            assertThat(q.decoys()).as("decoys of %s", q.prompt()).hasSizeBetween(1, 2);
            List<String> answerWords = AnswerGrader.words(q.acceptedAnswers().get(0));
            assertThat(q.decoys().stream().map(AnswerGrader::normalize))
                    .as("decoys of %s", q.prompt())
                    .doesNotContainAnyElementsOf(answerWords);
        });
    }

    @Test
    void shouldKeepCorrectAnswerOutOfChoiceOptionsOnlyOnce() {
        // A CHOICE question must not repeat its correct text among the other options.
        allQuestions().filter(q -> q.type().isOptionAnswer()).forEach(q -> {
            String correct = q.options().get(q.correctIndex()).text();
            long matches = q.options().stream().filter(o -> o.text().equals(correct)).count();
            assertThat(matches).as("copies of the correct option in %s", q.prompt()).isEqualTo(1);
        });
    }

    private static Stream<StarterQuestion> allQuestions() {
        return ContentEnglishDatabase.TOPICS.stream().flatMap(t -> t.questions().stream());
    }
}
