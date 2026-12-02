package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterCourse;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

// Checks the shipped starter data itself; it needs no database.
class StarterContentTest {

    private static Stream<StarterQuestion> allQuestions() {
        return StarterContent.TOPICS.stream().flatMap(t -> t.questions().stream());
    }

    @Test
    void shouldHaveUniqueTopicSlugs() {
        List<String> slugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(slugs).doesNotHaveDuplicates();
    }

    @Test
    void shouldHaveRussianTopicTitleAndDescriptionForEveryStarterTopic() {
        for (StarterTopic topic : StarterContent.TOPICS) {
            assertThat(topic.titleRu()).as("titleRu of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        }
    }

    @Test
    void shouldHaveRussianPromptAndExplanationForEveryStarterQuestion() {
        allQuestions().forEach(q -> {
            assertThat(q.promptRu()).as("promptRu of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        });
    }

    @Test
    void shouldHaveCorrectIndexInsideOptionsForEveryStarterQuestion() {
        allQuestions().forEach(q -> assertThat(q.correctIndex())
                .as("correctIndex of %s", q.prompt())
                .isBetween(0, q.options().size() - 1));
    }

    @Test
    void shouldHaveEnglishTextForEveryOption() {
        List<String> blank = allQuestions()
                .flatMap(q -> q.options().stream())
                .filter(o -> o.text() == null || o.text().isBlank())
                .map(o -> o.text())
                .collect(Collectors.toList());

        assertThat(blank).isEmpty();
    }

    @Test
    void shouldHaveTheFourCoursesOfAdr0005InOrder() {
        assertThat(StarterContent.COURSES)
                .extracting(StarterCourse::slug, StarterCourse::kind)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("java", CourseKind.PROGRAMMING),
                        org.assertj.core.groups.Tuple.tuple("python", CourseKind.PROGRAMMING),
                        org.assertj.core.groups.Tuple.tuple("javascript", CourseKind.PROGRAMMING),
                        org.assertj.core.groups.Tuple.tuple("english-it", CourseKind.LANGUAGE));
        assertThat(StarterContent.COURSES.get(3).titleRu()).isEqualTo("Английский для IT");
        StarterContent.COURSES.forEach(c -> assertThat(c.titleRu()).as("titleRu of %s", c.slug()).isNotBlank());
    }

    @Test
    void shouldReferToAKnownCourseOrSharedFromEveryStarterTopic() {
        List<String> courseSlugs = StarterContent.COURSES.stream().map(StarterCourse::slug).toList();

        for (StarterTopic topic : StarterContent.TOPICS) {
            if (topic.course() != null) {
                assertThat(courseSlugs).as("course of %s", topic.slug()).contains(topic.course());
            }
        }
    }

    @Test
    void shouldAssignStarterTopicsToCoursesAsInAdr0005() {
        assertThat(StarterContent.TOPICS.stream().filter(t -> t.slug().equals("java")).findFirst().orElseThrow()
                .course()).isEqualTo("java");
        StarterContent.TOPICS.stream()
                .filter(t -> List.of("sql", "networking", "git").contains(t.slug()))
                .forEach(t -> assertThat(t.course()).as("course of %s", t.slug()).isNull());
    }

    @Test
    void shouldListStarterTopicsInLearningOrderWithinEachCourse() {
        // The seeder turns the index in TOPICS into Topic.position, so this order is what learners see.
        List<String> slugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(slugs).containsSubsequence("python-basics", "python-functions");
        assertThat(slugs).containsSubsequence("js-basics", "js-async");
        assertThat(slugs).containsSubsequence("it-vocabulary", "it-teamwork", "interview-english");
    }
}
