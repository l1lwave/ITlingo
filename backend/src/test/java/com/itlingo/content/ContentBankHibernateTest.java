package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the Hibernate and Spring Data question bank of the second Java offer batch (P8). Needs no database or server.
class ContentBankHibernateTest {

    private static final String SLUG = "java-interview-hibernate-offer";

    /** The question bank must keep at least this many questions. */
    private static final int MIN_QUESTIONS = 45;

    @Test
    void shouldKeepAtLeastFortyFiveQuestionsInTheHibernateTopic() {
        assertThat(hibernateTopic().questions()).hasSizeGreaterThanOrEqualTo(MIN_QUESTIONS);
    }

    @Test
    void shouldHaveFourOptionsForEveryHibernateQuestion() {
        for (StarterQuestion question : hibernateTopic().questions()) {
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryHibernateQuestion() {
        for (StarterQuestion question : hibernateTopic().questions()) {
            assertThat(question.correctIndex()).as("correctIndex of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaTopics() {
        // Reads through StarterContent.TOPICS, which initializes the Java area classes in the right order.
        List<String> prompts = StarterContent.TOPICS.stream()
                .filter(topic -> "java".equals(topic.course()))
                .flatMap(topic -> topic.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        Set<String> unique = prompts.stream().collect(Collectors.toSet());
        assertThat(unique).hasSize(prompts.size());
    }

    private static StarterTopic hibernateTopic() {
        return StarterContent.TOPICS.stream()
                .filter(topic -> SLUG.equals(topic.slug()))
                .findFirst()
                .orElseThrow();
    }
}
