package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the shipped Java interview starter topics themselves; it needs no database.
class ContentJavaInterviewTest {

    private static final List<String> NEW_SLUGS = List.of(
            "java-interview-basics", "java-interview-oop", "java-interview-collections",
            "java-interview-concurrency", "java-interview-jvm", "java-interview-spring");

    /** Reads the topics through StarterContent, which must initialize first (see the class javadoc). */
    private static List<StarterTopic> newTopics() {
        return StarterContent.TOPICS.stream()
                .filter(t -> NEW_SLUGS.contains(t.slug()))
                .toList();
    }

    private static StarterTopic topic(String slug) {
        return newTopics().stream()
                .filter(t -> t.slug().equals(slug))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing starter topic " + slug));
    }

    @Test
    void shouldAddSixJavaInterviewTopicsInBasicToHardOrder() {
        List<String> slugs = newTopics().stream().map(StarterTopic::slug).toList();

        assertThat(slugs).containsExactlyElementsOf(NEW_SLUGS);
    }

    @Test
    void shouldUseTheJavaCourseForEveryNewTopic() {
        for (StarterTopic t : newTopics()) {
            assertThat(t.course()).as("course of %s", t.slug()).isEqualTo("java");
        }
    }

    @Test
    void shouldHaveUniqueSlugsAcrossAllStarterTopics() {
        List<String> allSlugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(allSlugs.stream().collect(Collectors.toSet())).hasSize(allSlugs.size());
    }

    @Test
    void shouldHaveEightQuestionsWithAtLeastOneTranslateInEachNewTopic() {
        for (String slug : NEW_SLUGS) {
            List<StarterQuestion> questions = topic(slug).questions();

            assertThat(questions).as("question count of %s", slug).hasSize(8);
            assertThat(questions).as("TRANSLATE count of %s", slug)
                    .filteredOn(q -> q.type() == QuestionType.TRANSLATE).isNotEmpty();
        }
    }

    @Test
    void shouldHaveOneCorrectIndexInsideTheOptionRangeForEveryChoiceQuestion() {
        for (StarterTopic t : newTopics()) {
            for (StarterQuestion q : t.questions()) {
                if (q.type() != QuestionType.CHOICE) {
                    continue;
                }
                assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                        .isBetween(0, q.options().size() - 1);
                // Exactly one correct option: no distractor may repeat the correct text.
                List<String> texts = q.options().stream().map(StarterContent.StarterOption::text).toList();
                assertThat(texts.stream().collect(Collectors.toSet())).as("distinct options of %s", q.prompt())
                        .hasSize(texts.size());
            }
        }
    }

    @Test
    void shouldHaveNonBlankExplanationsAndDescriptionsInBothLanguages() {
        for (StarterTopic t : newTopics()) {
            assertThat(t.description()).as("description of %s", t.slug()).isNotBlank();
            assertThat(t.descriptionRu()).as("descriptionRu of %s", t.slug()).isNotBlank();
            assertThat(t.titleRu()).as("titleRu of %s", t.slug()).isNotBlank();

            for (StarterQuestion q : t.questions()) {
                assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
                assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
            }
        }
    }

    @Test
    void shouldHaveAcceptedAnswersForEveryTranslateQuestion() {
        for (StarterTopic t : newTopics()) {
            for (StarterQuestion q : t.questions()) {
                if (q.type() != QuestionType.TRANSLATE) {
                    continue;
                }
                assertThat(q.direction()).as("direction of %s", q.prompt()).isNotNull();
                assertThat(q.acceptedAnswers()).as("acceptedAnswers of %s", q.prompt()).hasSizeBetween(1, 5);
                assertThat(q.acceptedAnswers()).doesNotContainNull();
            }
        }
    }
}
