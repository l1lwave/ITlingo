package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the java-interview-immutability question bank (P4). Needs no database.
class ContentBankImmutabilityTest {

    private static final String COURSE = "java";
    private static final String SLUG = "java-interview-immutability";
    private static final int MIN_QUESTIONS = 45;

    @Test
    void shouldHaveAtLeastFortyFiveQuestionsInTheTopic() {
        assertThat(immutabilityQuestions()).hasSizeGreaterThanOrEqualTo(MIN_QUESTIONS);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestion() {
        for (StarterQuestion question : immutabilityQuestions()) {
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryQuestion() {
        for (StarterQuestion question : immutabilityQuestions()) {
            assertThat(question.correctIndex()).as("correct index of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaTopics() {
        // Touch StarterContent through TOPICS, which initializes it before the area classes (see their javadoc).
        List<String> prompts = StarterContent.TOPICS.stream()
                .filter(topic -> COURSE.equals(topic.course()))
                .flatMap(topic -> topic.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts).doesNotHaveDuplicates();
    }

    private static List<StarterQuestion> immutabilityQuestions() {
        List<StarterTopic> topics = StarterContent.TOPICS.stream()
                .filter(topic -> COURSE.equals(topic.course()) && SLUG.equals(topic.slug()))
                .toList();
        assertThat(topics).hasSize(1);
        return topics.get(0).questions();
    }
}
