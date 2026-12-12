package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the HTTP question bank of the java-interview-http-offer topic (P9). Needs no database.
class ContentBankHttpTest {

    private static final String HTTP_SLUG = "java-interview-http-offer";

    private static final String JAVA_COURSE = "java";

    @Test
    void shouldHaveAtLeastFortyFiveQuestionsInHttpTopic() {
        assertThat(httpTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestionInHttpTopic() {
        for (StarterQuestion question : httpTopic().questions()) {
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryQuestionInHttpTopic() {
        for (StarterQuestion question : httpTopic().questions()) {
            assertThat(question.correctIndex()).as("correct index of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaTopics() {
        List<String> prompts = javaCourseQuestions().stream().map(StarterQuestion::prompt).toList();

        assertThat(prompts).doesNotHaveDuplicates();
    }

    private static StarterTopic httpTopic() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> topics = StarterContent.TOPICS;
        return topics.stream()
                .filter(topic -> HTTP_SLUG.equals(topic.slug()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("topic " + HTTP_SLUG + " is missing"));
    }

    private static List<StarterQuestion> javaCourseQuestions() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> topics = StarterContent.TOPICS;
        return topics.stream()
                .filter(topic -> JAVA_COURSE.equals(topic.course()))
                .flatMap(topic -> topic.questions().stream())
                .toList();
    }
}
