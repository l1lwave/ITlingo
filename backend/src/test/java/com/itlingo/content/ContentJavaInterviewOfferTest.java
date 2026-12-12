package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterOption;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the second mock-interview Java topics (J3). Needs no database.
class ContentJavaInterviewOfferTest {

    @Test
    void shouldHaveJavaCourseAndUniqueSlugsForEveryTopic() {
        List<StarterTopic> topics = offerTopics();

        assertThat(topics).isNotEmpty();
        assertThat(topics).allSatisfy(topic -> assertThat(topic.course()).as("course of %s", topic.slug()).isEqualTo("java"));
        assertThat(topics.stream().map(StarterTopic::slug).toList()).doesNotHaveDuplicates();
        for (StarterTopic topic : topics) {
            assertThat(topic.questions()).as("questions of %s", topic.slug()).isNotEmpty();
        }
    }

    @Test
    void shouldHaveFourOptionsAndOneCorrectIndexInRangeForEveryChoiceQuestion() {
        for (StarterQuestion question : allQuestions(offerTopics())) {
            assertThat(question.type()).as("type of %s", question.prompt()).isEqualTo(QuestionType.CHOICE);
            assertThat(question.options()).as("options of %s", question.prompt()).hasSize(4);
            assertThat(question.correctIndex()).as("correct index of %s", question.prompt())
                    .isBetween(0, question.options().size() - 1);
        }
    }

    @Test
    void shouldHaveNonEmptyEnglishAndRussianTexts() {
        for (StarterQuestion question : allQuestions(offerTopics())) {
            assertThat(question.prompt()).as("prompt").isNotBlank();
            assertThat(question.promptRu()).as("promptRu of %s", question.prompt()).isNotBlank();
            assertThat(question.explanation()).as("explanation of %s", question.prompt()).isNotBlank();
            assertThat(question.explanationRu()).as("explanationRu of %s", question.prompt()).isNotBlank();
            for (StarterOption option : question.options()) {
                assertThat(option.text()).as("option of %s", question.prompt()).isNotBlank();
                // A null Russian text means the option reads the same in Russian (code or a term).
                String ru = option.textRu() == null ? option.text() : option.textRu();
                assertThat(ru).as("ru option of %s", question.prompt()).isNotBlank();
            }
        }
    }

    @Test
    void shouldHaveNoDuplicatePromptInsideTheFile() {
        List<String> prompts = allQuestions(offerTopics()).stream().map(StarterQuestion::prompt).toList();

        assertThat(prompts).doesNotHaveDuplicates();
    }

    @Test
    void shouldHaveNoDuplicatePromptAcrossTheJavaInterviewLists() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> initFirst = StarterContent.TOPICS;
        assertThat(initFirst).isNotNull();
        List<String> prompts = new ArrayList<>();
        for (List<StarterTopic> list : List.of(
                ContentJavaInterview.TOPICS,
                ContentJavaInterviewSections.TOPICS,
                ContentJavaInterviewVideo.TOPICS,
                ContentJavaInterviewOffer.TOPICS)) {
            allQuestions(list).forEach(question -> prompts.add(question.prompt()));
        }

        Set<String> unique = prompts.stream().collect(Collectors.toSet());
        assertThat(unique).hasSize(prompts.size());
    }

    private static List<StarterTopic> offerTopics() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> initFirst = StarterContent.TOPICS;
        assertThat(initFirst).isNotNull();
        return ContentJavaInterviewOffer.TOPICS;
    }

    private static List<StarterQuestion> allQuestions(List<StarterTopic> topics) {
        return topics.stream().flatMap(topic -> topic.questions().stream()).toList();
    }
}
