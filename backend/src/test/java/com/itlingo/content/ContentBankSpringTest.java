package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

// Checks the shipped Spring question bank of the Java interview course; it needs no database.
class ContentBankSpringTest {

    private static final String SPRING_SLUG = "java-interview-spring";

    private static StarterTopic springTopic() {
        return StarterContent.TOPICS.stream()
                .filter(t -> t.slug().equals(SPRING_SLUG))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing starter topic " + SPRING_SLUG));
    }

    @Test
    void shouldHaveAtLeast45QuestionsInTheSpringTopic() {
        assertThat(springTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsInEveryChoiceQuestionOfTheSpringTopic() {
        for (StarterQuestion q : springTopic().questions()) {
            if (q.type() != QuestionType.CHOICE) {
                // TRANSLATE entries have no options; they are covered by the other tests.
                continue;
            }
            assertThat(q.options()).as("options of %s", q.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryChoiceQuestionOfTheSpringTopic() {
        for (StarterQuestion q : springTopic().questions()) {
            if (q.type() != QuestionType.CHOICE) {
                continue;
            }
            assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt()).isBetween(0, 3);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaCourseTopics() {
        List<String> prompts = StarterContent.TOPICS.stream()
                .filter(t -> "java".equals(t.course()))
                .flatMap(t -> t.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(Set.copyOf(prompts)).hasSize(prompts.size());
    }
}
