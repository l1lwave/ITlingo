package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

// Checks the shipped starter data itself; it needs no database.
class StarterContentTest {

    private static Stream<StarterQuestion> allQuestions() {
        return StarterContent.TOPICS.stream().flatMap(t -> t.questions().stream());
    }

    @Test
    void shouldHaveUniqueTopicSlugs() {
        List<String> slugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(slugs).doesNotHaveDuplicates();
    }

    @Test
    void shouldHaveRussianTopicTitleAndDescriptionForEveryStarterTopic() {
        for (StarterTopic topic : StarterContent.TOPICS) {
            assertThat(topic.titleRu()).as("titleRu of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        }
    }

    @Test
    void shouldHaveRussianPromptAndExplanationForEveryStarterQuestion() {
        allQuestions().forEach(q -> {
            assertThat(q.promptRu()).as("promptRu of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        });
    }

    @Test
    void shouldHaveCorrectIndexInsideOptionsForEveryStarterQuestion() {
        allQuestions().forEach(q -> assertThat(q.correctIndex())
                .as("correctIndex of %s", q.prompt())
                .isBetween(0, q.options().size() - 1));
    }

    @Test
    void shouldHaveEnglishTextForEveryOption() {
        List<String> blank = allQuestions()
                .flatMap(q -> q.options().stream())
                .filter(o -> o.text() == null || o.text().isBlank())
                .map(o -> o.text())
                .collect(Collectors.toList());

        assertThat(blank).isEmpty();
    }
}
