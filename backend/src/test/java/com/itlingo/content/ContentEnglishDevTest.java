package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the ten dev lessons of the English theme 5 (plan 2026-12-10-english-themes-100-lessons). Needs no database.
class ContentEnglishDevTest {

    @Test
    void shouldDefineTenLessonsInOrderForTheEnglishCourse() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> dev = ContentEnglishDev.TOPICS;

        assertThat(all).containsSubsequence(dev.toArray(new StarterTopic[0]));
        assertThat(dev).extracting(StarterTopic::slug)
                .containsExactly("en-dev-01", "en-dev-02", "en-dev-03", "en-dev-04", "en-dev-05",
                        "en-dev-06", "en-dev-07", "en-dev-08", "en-dev-09", "en-dev-10");
        assertThat(dev).extracting(StarterTopic::title)
                .containsExactly("Source code and bugs", "Talking about functions", "Git commands in English",
                        "Pull requests and reviews", "Writing tests", "Deployments and releases",
                        "Code comments and docs", "Code style discussions", "Debugging sessions",
                        "Refactoring a function");
        assertThat(dev).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldHaveTenQuestionsInEachLesson() {
        ContentEnglishDev.TOPICS.forEach(topic ->
                assertThat(topic.questions()).as("questions of %s", topic.slug()).hasSize(10));
    }

    @Test
    void shouldHaveNonBlankDescriptionsAndExplanationsInBothLanguages() {
        ContentEnglishDev.TOPICS.forEach(topic -> {
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
            topic.questions().forEach(q -> {
                assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
                assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
            });
        });
    }

    @Test
    void shouldHaveThreeOrFourOptionsAndAValidCorrectIndexForChoiceQuestions() {
        ContentEnglishDev.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type().isOptionAnswer())
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                            .isBetween(0, q.options().size() - 1);
                }));
    }

    @Test
    void shouldHaveNonEmptyAcceptedAnswersForTranslateWordBankAndTranscribeQuestions() {
        ContentEnglishDev.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK
                        || q.type() == QuestionType.TRANSCRIBE)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .isNotEmpty()
                        .allSatisfy(answer -> assertThat(answer).isNotBlank())));
    }

    @Test
    void shouldHaveAcceptedAnswersWithinFourWordsForTranslateAndWordBankQuestions() {
        // Short answers keep one wrong word below the 80% pass threshold of AnswerGrader.
        ContentEnglishDev.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .allSatisfy(answer -> assertThat(AnswerGrader.words(answer))
                                .as("words of '%s' in %s", answer, topic.slug())
                                .isNotEmpty()
                                .hasSizeLessThanOrEqualTo(4))));
    }

    @Test
    void shouldMixChoiceWithOtherTypesInEachLesson() {
        // Every lesson mixes types: at least one CHOICE and at least one non-CHOICE question.
        ContentEnglishDev.TOPICS.forEach(topic -> {
            List<StarterQuestion> questions = topic.questions();
            assertThat(questions.stream().filter(q -> q.type() == QuestionType.CHOICE).count())
                    .as("CHOICE questions of %s", topic.slug()).isGreaterThanOrEqualTo(1);
            assertThat(questions.stream().filter(q -> q.type() != QuestionType.CHOICE).count())
                    .as("non-CHOICE questions of %s", topic.slug()).isGreaterThanOrEqualTo(1);
        });
    }
}
