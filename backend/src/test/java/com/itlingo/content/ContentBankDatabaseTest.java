package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the shipped database question bank (topic java-interview-database); it needs no database or server.
class ContentBankDatabaseTest {

    private static final String SLUG = "java-interview-database";

    /**
     * Returns the database topic. StarterContent is touched first so that its class initialization completes
     * before the topic list is read (see the class javadoc of ContentJavaInterviewSections).
     */
    private static StarterTopic databaseTopic() {
        assertThat(StarterContent.TOPICS).isNotEmpty();
        return StarterContent.TOPICS.stream()
                .filter(t -> SLUG.equals(t.slug()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("topic " + SLUG + " is missing"));
    }

    @Test
    void shouldHaveAtLeast45QuestionsInTheDatabaseTopic() {
        assertThat(databaseTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestionInTheDatabaseTopic() {
        for (StarterQuestion q : databaseTopic().questions()) {
            assertThat(q.options()).as("options of %s", q.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldKeepCorrectIndexInRangeInTheDatabaseTopic() {
        for (StarterQuestion q : databaseTopic().questions()) {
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

        Set<String> distinct = prompts.stream().collect(Collectors.toSet());
        assertThat(distinct).hasSize(prompts.size());
    }
}
