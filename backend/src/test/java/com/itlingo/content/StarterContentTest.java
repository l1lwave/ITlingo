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
            // A TRANSLATE prompt is the source sentence, shown as is in both languages (ADR 0007).
            if (q.type() != QuestionType.TRANSLATE) {
                assertThat(q.promptRu()).as("promptRu of %s", q.prompt()).isNotBlank();
            }
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        });
    }

    @Test
    void shouldHaveCorrectIndexInsideOptionsForEveryStarterQuestion() {
        allQuestions().filter(q -> q.type() != QuestionType.TRANSLATE).forEach(q -> assertThat(q.correctIndex())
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

    // --- exercise types (ADR 0007) ---

    @Test
    void shouldBuildAValidQuestionFromEveryStarterQuestion() {
        // Question.translate / Question.listen validate the type-specific fields; this fails on bad data
        // before the seeder would fail at startup.
        Topic topic = new Topic("t", "T", "T");
        allQuestions().forEach(q -> assertThat(ContentSeeder.newQuestion(topic, q).getType())
                .as("type of %s", q.prompt()).isEqualTo(q.type()));
    }

    @Test
    void shouldHaveTypeSpecificFieldsOnlyWhereTheyBelong() {
        allQuestions().forEach(q -> {
            switch (q.type()) {
                case TRANSLATE -> {
                    assertThat(q.direction()).as("direction of %s", q.prompt()).isNotNull();
                    assertThat(q.acceptedAnswers()).as("answers of %s", q.prompt()).hasSizeBetween(1, 5);
                    assertThat(q.options()).as("options of %s", q.prompt()).isEmpty();
                    assertThat(q.audioText()).isNull();
                }
                case LISTEN -> {
                    assertThat(q.audioText()).as("audioText of %s", q.prompt()).isNotBlank();
                    assertThat(q.direction()).isNull();
                    assertThat(q.acceptedAnswers()).isEmpty();
                }
                case CHOICE -> {
                    assertThat(q.direction()).isNull();
                    assertThat(q.audioText()).isNull();
                    assertThat(q.acceptedAnswers()).isEmpty();
                }
            }
        });
    }

    @Test
    void shouldBuildTranslateAndListenEntriesWithTheFactories() {
        StarterQuestion translate = StarterQuestion.translate(TranslationDirection.RU_EN, "Привет.", "Hi.", "Привет.",
                "Hello.", "Hi.");
        StarterQuestion listen = StarterQuestion.listen("Passage.", "What?", "Что?", 0, "E.", "Е.",
                List.of(new StarterContent.StarterOption("a", null)));

        assertThat(translate.type()).isEqualTo(QuestionType.TRANSLATE);
        assertThat(translate.promptRu()).isNull();
        assertThat(translate.correctIndex()).isEqualTo(-1);
        assertThat(translate.acceptedAnswers()).containsExactly("Hello.", "Hi.");
        assertThat(listen.type()).isEqualTo(QuestionType.LISTEN);
        assertThat(listen.audioText()).isEqualTo("Passage.");
    }
}
