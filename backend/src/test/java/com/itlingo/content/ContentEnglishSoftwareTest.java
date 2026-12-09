package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the ten software lessons of theme 3 (plan 2026-12-10-english-themes-100-lessons). Needs no database.
class ContentEnglishSoftwareTest {

    @Test
    void shouldAddTenLessonsInOrderForTheEnglishCourse() {
        // Touch StarterContent first: it must be initialized before the theme classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> software = ContentEnglishSoftware.TOPICS;

        assertThat(all).containsSubsequence(software.toArray(new StarterTopic[0]));
        assertThat(software).extracting(StarterTopic::slug)
                .containsExactly("en-software-01", "en-software-02", "en-software-03", "en-software-04",
                        "en-software-05", "en-software-06", "en-software-07", "en-software-08",
                        "en-software-09", "en-software-10");
        assertThat(software).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldHaveTitlesAndDescriptionsInEnglishAndRussian() {
        assertThat(ContentEnglishSoftware.TOPICS).allSatisfy(topic -> {
            assertThat(topic.title()).as("title of %s", topic.slug()).isNotBlank();
            assertThat(topic.titleRu()).as("titleRu of %s", topic.slug()).isNotBlank();
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        });
    }

    @Test
    void shouldHaveTenQuestionsInEachLesson() {
        assertThat(ContentEnglishSoftware.TOPICS).allSatisfy(topic ->
                assertThat(topic.questions()).as("questions of %s", topic.slug()).hasSize(10));
    }

    @Test
    void shouldHaveNonBlankExplanationsInEnglishAndRussianForEveryQuestion() {
        ContentEnglishSoftware.TOPICS.forEach(topic -> topic.questions().forEach(q -> {
            assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        }));
    }

    @Test
    void shouldHaveThreeOrFourOptionsAndOneValidCorrectIndexForChoiceQuestions() {
        ContentEnglishSoftware.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type().isOptionAnswer())
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                            .isBetween(0, q.options().size() - 1);
                    assertThat(q.options()).as("distinct options of %s", q.prompt())
                            .extracting(StarterContent.StarterOption::text).doesNotHaveDuplicates();
                }));
    }

    @Test
    void shouldHaveNonEmptyAcceptedAnswersWithinFourWordsForTranslateAndWordBankQuestions() {
        // Short answers keep one wrong word below the 80% pass threshold of AnswerGrader.
        ContentEnglishSoftware.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .isNotEmpty()
                        .allSatisfy(answer -> assertThat(AnswerGrader.words(answer))
                                .as("words of '%s' in %s", answer, topic.slug())
                                .isNotEmpty()
                                .hasSizeLessThanOrEqualTo(4))));
    }

    @Test
    void shouldHaveAudioTextForListenAndTranscribeQuestions() {
        ContentEnglishSoftware.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.LISTEN || q.type() == QuestionType.TRANSCRIBE)
                .forEach(q -> assertThat(q.audioText()).as("audioText of %s", q.prompt()).isNotBlank()));
    }

    @Test
    void shouldHaveTheExpectedTypesInEachLesson() {
        assertThat(countByType(topicBySlug("en-software-01")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 2,
                        QuestionType.WORD_BANK, 1, QuestionType.LISTEN, 1));
        assertThat(countByType(topicBySlug("en-software-02")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 2,
                        QuestionType.TRANSCRIBE, 1, QuestionType.MATCH, 1));
        assertThat(countByType(topicBySlug("en-software-03")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 7, QuestionType.TRANSLATE, 1,
                        QuestionType.WORD_BANK, 1, QuestionType.LISTEN, 1));
        assertThat(countByType(topicBySlug("en-software-04")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 3,
                        QuestionType.MATCH, 1));
        assertThat(countByType(topicBySlug("en-software-05")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 2,
                        QuestionType.WORD_BANK, 1, QuestionType.TRANSCRIBE, 1));
        assertThat(countByType(topicBySlug("en-software-06")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 2,
                        QuestionType.LISTEN, 1, QuestionType.WORD_BANK, 1));
        assertThat(countByType(topicBySlug("en-software-07")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 7, QuestionType.TRANSLATE, 1,
                        QuestionType.MATCH, 1, QuestionType.TRANSCRIBE, 1));
        assertThat(countByType(topicBySlug("en-software-08")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 2,
                        QuestionType.WORD_BANK, 1, QuestionType.LISTEN, 1));
        assertThat(countByType(topicBySlug("en-software-09")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 7, QuestionType.TRANSLATE, 1,
                        QuestionType.TRANSCRIBE, 1, QuestionType.WORD_BANK, 1));
        assertThat(countByType(topicBySlug("en-software-10")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 3,
                        QuestionType.MATCH, 1));
    }

    private static StarterTopic topicBySlug(String slug) {
        return ContentEnglishSoftware.TOPICS.stream()
                .filter(topic -> topic.slug().equals(slug))
                .findFirst()
                .orElseThrow();
    }

    private static Map<QuestionType, Integer> countByType(StarterTopic topic) {
        return topic.questions().stream()
                .collect(Collectors.groupingBy(StarterQuestion::type, Collectors.summingInt(q -> 1)));
    }
}
