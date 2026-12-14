package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the design-patterns question bank of the Java course (P5). Needs no database.
class ContentBankDesignPatternsTest {

    private static final String TOPIC_SLUG = "java-interview-design-patterns";

    @Test
    void shouldHaveAtLeastFortyFiveQuestionsInTheDesignPatternsTopic() {
        assertThat(designPatternsTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestionOfTheTopic() {
        for (StarterQuestion question : designPatternsTopic().questions()) {
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryQuestionOfTheTopic() {
        for (StarterQuestion question : designPatternsTopic().questions()) {
            assertThat(question.correctIndex()).as("correct index of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaCourseTopics() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> topics = StarterContent.TOPICS;
        assertThat(topics).isNotNull();
        List<String> prompts = topics.stream()
                .filter(topic -> "java".equals(topic.course()))
                .flatMap(topic -> topic.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts).isNotEmpty();
        assertThat(prompts.stream().collect(Collectors.toSet())).hasSize(prompts.size());
    }

    private static StarterTopic designPatternsTopic() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> initFirst = StarterContent.TOPICS;
        assertThat(initFirst).isNotNull();
        return ContentJavaInterviewVideo.TOPICS.stream()
                .filter(topic -> TOPIC_SLUG.equals(topic.slug()))
                .findFirst()
                .orElseThrow();
    }
}
