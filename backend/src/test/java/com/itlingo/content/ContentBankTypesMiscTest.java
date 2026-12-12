package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the java-interview-types-misc question bank itself; it needs no database.
class ContentBankTypesMiscTest {

    private static final String SLUG = "java-interview-types-misc";

    /**
     * Returns the types and misc topic. StarterContent is touched first so that its class initialization completes
     * before the section list is read (see the class javadoc of ContentJavaInterviewSections).
     */
    private static StarterTopic typesMiscTopic() {
        assertThat(StarterContent.TOPICS).isNotEmpty();
        return ContentJavaInterviewSections.TOPICS.stream()
                .filter(t -> t.slug().equals(SLUG))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void shouldHaveAtLeastFortyFiveQuestions() {
        assertThat(typesMiscTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestion() {
        for (StarterQuestion q : typesMiscTopic().questions()) {
            assertThat(q.options()).as("options of %s", q.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryQuestion() {
        for (StarterQuestion q : typesMiscTopic().questions()) {
            assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                    .isBetween(0, q.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaTopics() {
        // Prompts must be unique across every topic of the java course, not only inside this topic.
        List<String> prompts = StarterContent.TOPICS.stream()
                .filter(t -> "java".equals(t.course()))
                .flatMap(t -> t.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts).isNotEmpty();
        assertThat(prompts.stream().collect(Collectors.toSet())).hasSize(prompts.size());
    }
}
