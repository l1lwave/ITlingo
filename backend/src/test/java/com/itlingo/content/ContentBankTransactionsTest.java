package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the transaction question bank of the java-interview-transactions topic (P7). Needs no database.
class ContentBankTransactionsTest {

    private static final String TOPIC_SLUG = "java-interview-transactions";

    @Test
    void shouldHaveAtLeastFortyFiveQuestionsInTheTransactionsTopic() {
        assertThat(transactionsTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestionOfTheTransactionsTopic() {
        for (StarterQuestion question : transactionsTopic().questions()) {
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryQuestionOfTheTransactionsTopic() {
        for (StarterQuestion question : transactionsTopic().questions()) {
            assertThat(question.correctIndex()).as("correct index of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaTopics() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> topics = StarterContent.TOPICS;
        List<String> prompts = topics.stream()
                .filter(topic -> "java".equals(topic.course()))
                .flatMap(topic -> topic.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts).isNotEmpty();
        assertThat(prompts.stream().collect(Collectors.toSet())).hasSize(prompts.size());
    }

    private static StarterTopic transactionsTopic() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> topics = StarterContent.TOPICS;
        return topics.stream()
                .filter(topic -> TOPIC_SLUG.equals(topic.slug()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("topic " + TOPIC_SLUG + " not found"));
    }
}
