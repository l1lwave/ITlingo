package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterOption;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the shipped Java interview section topics themselves; it needs no database.
class ContentJavaInterviewSectionsTest {

    /**
     * Returns the section topics. StarterContent is touched first so that its class initialization completes
     * before this list is read (see the class javadoc of ContentJavaInterviewSections).
     */
    private static List<StarterTopic> topics() {
        assertThat(StarterContent.TOPICS).isNotEmpty();
        return ContentJavaInterviewSections.TOPICS;
    }

    @Test
    void shouldUseTheJavaCourseForEveryTopic() {
        for (StarterTopic t : topics()) {
            assertThat(t.course()).as("course of %s", t.slug()).isEqualTo("java");
        }
    }

    @Test
    void shouldHaveUniqueTopicSlugs() {
        List<String> slugs = topics().stream().map(StarterTopic::slug).toList();

        assertThat(slugs.stream().collect(Collectors.toSet())).hasSize(slugs.size());
    }

    @Test
    void shouldHaveAtLeastOneQuestionPerTopic() {
        for (StarterTopic t : topics()) {
            assertThat(t.questions()).as("questions of %s", t.slug()).isNotEmpty();
        }
    }

    @Test
    void shouldHaveFourOptionsAndOneCorrectIndexPerChoiceQuestion() {
        for (StarterTopic t : topics()) {
            for (StarterQuestion q : t.questions()) {
                assertThat(q.type()).as("type of %s", q.prompt()).isEqualTo(QuestionType.CHOICE);
                assertThat(q.options()).as("options of %s", q.prompt()).hasSize(4);
                assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                        .isBetween(0, q.options().size() - 1);

                // Exactly one correct option: no distractor may repeat the correct text.
                List<String> texts = q.options().stream().map(StarterOption::text).toList();
                assertThat(texts.stream().collect(Collectors.toSet())).as("distinct options of %s", q.prompt())
                        .hasSize(texts.size());
            }
        }
    }

    @Test
    void shouldPlaceTheCorrectOptionAtVaryingIndexes() {
        List<Integer> indexes = topics().stream()
                .flatMap(t -> t.questions().stream())
                .map(StarterQuestion::correctIndex)
                .distinct()
                .toList();

        assertThat(indexes.size()).isGreaterThan(1);
    }

    @Test
    void shouldHaveNonBlankTextsInBothLanguages() {
        for (StarterTopic t : topics()) {
            assertThat(t.title()).as("title of %s", t.slug()).isNotBlank();
            assertThat(t.titleRu()).as("titleRu of %s", t.slug()).isNotBlank();
            assertThat(t.description()).as("description of %s", t.slug()).isNotBlank();
            assertThat(t.descriptionRu()).as("descriptionRu of %s", t.slug()).isNotBlank();

            for (StarterQuestion q : t.questions()) {
                assertThat(q.prompt()).as("prompt in %s", t.slug()).isNotBlank();
                assertThat(q.promptRu()).as("promptRu of %s", q.prompt()).isNotBlank();
                assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
                assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
                for (StarterOption o : q.options()) {
                    assertThat(o.text()).as("option of %s", q.prompt()).isNotBlank();
                    // textRu is null only for technical terms that read the same in both languages.
                    if (o.textRu() != null) {
                        assertThat(o.textRu()).as("option RU of %s", q.prompt()).isNotBlank();
                    }
                }
            }
        }
    }

    @Test
    void shouldHaveNoDuplicateQuestionPromptsInTheFile() {
        List<String> prompts = topics().stream()
                .flatMap(t -> t.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts.stream().collect(Collectors.toSet())).hasSize(prompts.size());
    }

    @Test
    void shouldHaveAtLeastFortyFiveQuestionsInTheExceptionsTopic() {
        assertThat(exceptionsTopic().questions()).hasSizeGreaterThanOrEqualTo(45);
    }

    @Test
    void shouldHaveFourOptionsAndValidCorrectIndexInTheExceptionsTopic() {
        for (StarterQuestion q : exceptionsTopic().questions()) {
            assertThat(q.options()).as("options of %s", q.prompt()).hasSize(4);
            assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                    .isBetween(0, q.options().size() - 1);
        }
    }

    @Test
    void shouldHaveNoDuplicateQuestionPromptsAcrossJavaInterviewTopics() {
        // Covers every java-interview topic: the sections file and ContentJavaInterview alike.
        List<String> prompts = StarterContent.TOPICS.stream()
                .filter(t -> t.slug().startsWith("java-interview"))
                .flatMap(t -> t.questions().stream())
                .map(StarterQuestion::prompt)
                .toList();

        assertThat(prompts).isNotEmpty();
        assertThat(prompts.stream().collect(Collectors.toSet())).hasSize(prompts.size());
    }

    /** Returns the exceptions topic from the section topics, read through the same entry point as the other tests. */
    private static StarterTopic exceptionsTopic() {
        return topics().stream()
                .filter(t -> t.slug().equals("java-interview-exceptions"))
                .findFirst()
                .orElseThrow();
    }
}
