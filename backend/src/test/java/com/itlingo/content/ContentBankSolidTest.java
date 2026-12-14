package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the SOLID and architecture question bank (P6). Needs no database.
class ContentBankSolidTest {

    private static final String SOLID_SLUG = "java-interview-solid";

    @Test
    void shouldHaveAtLeastFortyFiveQuestionsInSolidTopic() {
        assertThat(solidQuestions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsForEveryQuestionInSolidTopic() {
        for (StarterQuestion question : solidQuestions()) {
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
        }
    }

    @Test
    void shouldHaveCorrectIndexInRangeForEveryQuestionInSolidTopic() {
        for (StarterQuestion question : solidQuestions()) {
            assertThat(question.correctIndex()).as("correct index of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveUniquePromptsAcrossAllJavaCourseTopics() {
        List<String> prompts = StarterContent.TOPICS.stream()
                .filter(topic -> "java".equals(topic.course()))
                .flatMap(topic -> topic.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        Set<String> unique = prompts.stream().collect(Collectors.toSet());
        assertThat(unique).hasSize(prompts.size());
    }

    private static List<StarterQuestion> solidQuestions() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        assertThat(StarterContent.TOPICS).isNotNull();
        return ContentJavaInterviewVideo.TOPICS.stream()
                .filter(topic -> SOLID_SLUG.equals(topic.slug()))
                .flatMap(topic -> topic.questions().stream())
                .toList();
    }
}
