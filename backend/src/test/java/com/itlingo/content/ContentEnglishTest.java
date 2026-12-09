package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the first three English topics (plan 2026-12-09-content-expansion, wave 1). Needs no database.
class ContentEnglishTest {

    @Test
    void shouldAddTheThreeEnglishTopicsInLearningOrderForTheEnglishCourse() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> english = ContentEnglish.TOPICS;

        assertThat(all).containsSubsequence(english.toArray(new StarterTopic[0]));
        assertThat(english).extracting(StarterTopic::slug)
                .containsExactly("en-basics", "en-tenses", "en-modals", "en-work-talk", "en-conditionals",
                        "en-interview-stories", "en-listening-hard");
        assertThat(english).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldHaveTenQuestionsWithTheExpectedTypesInEachTopic() {
        List<StarterTopic> english = ContentEnglish.TOPICS;

        assertThat(countByType(topicBySlug(english, "en-basics")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 3, QuestionType.WORD_BANK, 1));
        assertThat(countByType(topicBySlug(english, "en-tenses")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 5, QuestionType.TRANSLATE, 4, QuestionType.MATCH, 1));
        assertThat(countByType(topicBySlug(english, "en-modals")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 5, QuestionType.TRANSLATE, 3,
                        QuestionType.TRANSCRIBE, 1, QuestionType.LISTEN, 1));
    }

    @Test
    void shouldHaveThreeOrFourOptionsAndAValidCorrectIndexForChoiceQuestions() {
        ContentEnglish.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type().isOptionAnswer())
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                            .isBetween(0, q.options().size() - 1);
                }));
    }

    @Test
    void shouldHaveNonBlankExplanationsInEnglishAndRussianForEveryQuestion() {
        ContentEnglish.TOPICS.forEach(topic -> topic.questions().forEach(q -> {
            assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        }));
    }

    @Test
    void shouldHaveNonEmptyAcceptedAnswersForEveryTranslateAndWordBankQuestion() {
        ContentEnglish.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .isNotEmpty()
                        .allSatisfy(answer -> assertThat(answer).isNotBlank())));
    }

    @Test
    void shouldHaveTheExpectedTypesInEachAdvancedTopic() {
        List<StarterTopic> english = ContentEnglish.TOPICS;

        assertThat(countByType(topicBySlug(english, "en-work-talk")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 5, QuestionType.TRANSLATE, 4, QuestionType.WORD_BANK, 1));
        assertThat(countByType(topicBySlug(english, "en-conditionals")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 7, QuestionType.TRANSLATE, 2, QuestionType.MATCH, 1));
        assertThat(countByType(topicBySlug(english, "en-interview-stories")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 6, QuestionType.TRANSLATE, 3, QuestionType.TRANSCRIBE, 1));
        assertThat(countByType(topicBySlug(english, "en-listening-hard")))
                .isEqualTo(Map.of(QuestionType.CHOICE, 5, QuestionType.LISTEN, 3, QuestionType.TRANSCRIBE, 1,
                        QuestionType.MATCH, 1));
    }

    @Test
    void shouldGiveTheThreeListeningQuestionsOfTheAdvancedPassageTheSameAudioText() {
        StarterTopic listening = topicBySlug(ContentEnglish.TOPICS, "en-listening-hard");
        List<StarterQuestion> listen = listening.questions().stream()
                .filter(q -> q.type() == QuestionType.LISTEN)
                .toList();

        assertThat(listen).hasSize(3);
        String passage = listen.get(0).audioText();
        assertThat(listen).allSatisfy(q -> assertThat(q.audioText()).isEqualTo(passage));
        // About 70 words of plain English; the bounds leave room for small edits.
        int words = passage.trim().split("\\s+").length;
        assertThat(words).isBetween(60, 80);
    }

    @Test
    void shouldHaveUniqueSlugsForEveryEnglishTopicAmongAllStarterTopics() {
        List<String> allSlugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();
        List<String> englishSlugs = ContentEnglish.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(allSlugs).doesNotHaveDuplicates();
        assertThat(englishSlugs).doesNotHaveDuplicates();
        assertThat(englishSlugs).allSatisfy(slug -> assertThat(slug).matches("[a-z0-9]+(-[a-z0-9]+)*"));
    }

    @Test
    void shouldHaveNonBlankDescriptionsForEveryEnglishTopic() {
        ContentEnglish.TOPICS.forEach(topic -> {
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        });
    }

    private static StarterTopic topicBySlug(List<StarterTopic> topics, String slug) {
        return topics.stream().filter(t -> t.slug().equals(slug)).findFirst().orElseThrow();
    }

    private static Map<QuestionType, Integer> countByType(StarterTopic topic) {
        return topic.questions().stream()
                .map(StarterQuestion::type)
                .collect(Collectors.toMap(type -> type, type -> 1, Integer::sum));
    }
}
