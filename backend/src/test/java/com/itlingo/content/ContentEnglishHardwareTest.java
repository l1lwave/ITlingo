package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the ten hardware lessons of the english-it course (plan 2026-12-10-english-themes-100-lessons). Needs no database.
class ContentEnglishHardwareTest {

    @Test
    void shouldAddTenHardwareLessonsInOrderForTheEnglishCourse() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> hardware = ContentEnglishHardware.TOPICS;

        assertThat(all).containsSubsequence(hardware.toArray(new StarterTopic[0]));
        assertThat(hardware).extracting(StarterTopic::slug)
                .containsExactly("en-hardware-01", "en-hardware-02", "en-hardware-03", "en-hardware-04",
                        "en-hardware-05", "en-hardware-06", "en-hardware-07", "en-hardware-08",
                        "en-hardware-09", "en-hardware-10");
        assertThat(hardware).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldHaveTitlesAndDescriptionsInBothLanguages() {
        ContentEnglishHardware.TOPICS.forEach(topic -> {
            assertThat(topic.title()).as("title of %s", topic.slug()).isNotBlank();
            assertThat(topic.titleRu()).as("titleRu of %s", topic.slug()).isNotBlank();
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        });
    }

    @Test
    void shouldHaveExactlyTenQuestionsInEachLesson() {
        ContentEnglishHardware.TOPICS.forEach(topic ->
                assertThat(topic.questions()).as("questions of %s", topic.slug()).hasSize(10));
    }

    @Test
    void shouldHaveThreeOrFourOptionsAndOneValidCorrectIndexForChoiceQuestions() {
        ContentEnglishHardware.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type().isOptionAnswer())
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s in %s", q.prompt(), topic.slug())
                            .hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s in %s", q.prompt(), topic.slug())
                            .isBetween(0, q.options().size() - 1);
                    assertThat(q.options()).as("option texts of %s", q.prompt())
                            .allSatisfy(option -> assertThat(option.text()).isNotBlank());
                }));
    }

    @Test
    void shouldKeepEveryAcceptedAnswerAtMostFourWordsSoThatOneWrongWordFails() {
        // With 80 % as the pass score, a five-word answer would accept a sentence with one wrong word.
        ContentEnglishHardware.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK
                        || q.type() == QuestionType.TRANSCRIBE)
                .forEach(q -> q.acceptedAnswers().forEach(answer ->
                        assertThat(AnswerGrader.words(answer))
                                .as("accepted answer \"%s\" of %s in %s", answer, q.prompt(), topic.slug())
                                .hasSizeLessThanOrEqualTo(4))));
    }

    @Test
    void shouldHaveNonBlankExplanationsInEnglishAndRussianForEveryQuestion() {
        ContentEnglishHardware.TOPICS.forEach(topic -> topic.questions().forEach(q -> {
            assertThat(q.explanation()).as("explanation of %s in %s", q.prompt(), topic.slug()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s in %s", q.prompt(), topic.slug()).isNotBlank();
        }));
    }

    @Test
    void shouldHaveNonEmptyAcceptedAnswersForTranslateWordBankAndTranscribeQuestions() {
        ContentEnglishHardware.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK
                        || q.type() == QuestionType.TRANSCRIBE)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .isNotEmpty()
                        .allSatisfy(answer -> assertThat(answer).isNotBlank())));
    }
}
