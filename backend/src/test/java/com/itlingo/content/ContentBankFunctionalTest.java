package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the shipped java-interview-functional question bank itself; it needs no database or server.
class ContentBankFunctionalTest {

    private static final String SLUG = "java-interview-functional";

    /**
     * Returns the functional topic. StarterContent is read first so that its class initialization completes
     * before the list is used (see the class javadoc of ContentJavaInterviewSections).
     */
    private static StarterTopic functionalTopic() {
        assertThat(StarterContent.TOPICS).isNotEmpty();
        return StarterContent.TOPICS.stream()
                .filter(t -> SLUG.equals(t.slug()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("topic " + SLUG + " not found"));
    }

    @Test
    void shouldHaveAtLeastFortyFiveQuestionsInTheFunctionalTopic() {
        assertThat(functionalTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsInEveryFunctionalQuestion() {
        for (StarterQuestion q : functionalTopic().questions()) {
            assertThat(q.options()).as("options of %s", q.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldKeepTheCorrectIndexInRangeForEveryFunctionalQuestion() {
        for (StarterQuestion q : functionalTopic().questions()) {
            assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                    .isBetween(0, q.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossTheJavaCourse() {
        List<String> prompts = StarterContent.TOPICS.stream()
                .filter(t -> "java".equals(t.course()))
                .flatMap(t -> t.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts.stream().collect(Collectors.toSet())).hasSize(prompts.size());
    }
}
