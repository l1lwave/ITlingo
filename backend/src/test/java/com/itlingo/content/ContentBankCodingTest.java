package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the coding question bank of the java-interview-coding-offer topic (P10). Needs no database.
class ContentBankCodingTest {

    private static final String CODING_SLUG = "java-interview-coding-offer";

    @Test
    void shouldHaveAtLeast45QuestionsInTheCodingTopic() {
        assertThat(codingTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestionOfTheCodingTopic() {
        for (StarterQuestion question : codingTopic().questions()) {
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryQuestionOfTheCodingTopic() {
        for (StarterQuestion question : codingTopic().questions()) {
            assertThat(question.correctIndex()).as("correct index of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaTopics() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<String> prompts = all.stream()
                .filter(topic -> "java".equals(topic.course()))
                .flatMap(topic -> topic.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts).doesNotHaveDuplicates();
    }

    private static StarterTopic codingTopic() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> initFirst = StarterContent.TOPICS;
        assertThat(initFirst).isNotNull();
        return ContentJavaInterviewOffer.TOPICS.stream()
                .filter(topic -> CODING_SLUG.equals(topic.slug()))
                .findFirst()
                .orElseThrow();
    }
}
