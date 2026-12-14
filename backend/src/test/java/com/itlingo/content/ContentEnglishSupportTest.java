package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the ten English lessons of theme 10 (support). Pure data checks, no database needed.
class ContentEnglishSupportTest {

    @Test
    void shouldHaveTenLessonsWithTheExpectedSlugsAndTitlesInOrder() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> support = ContentEnglishSupport.TOPICS;

        assertThat(all).containsSubsequence(support.toArray(new StarterTopic[0]));
        assertThat(support).extracting(StarterTopic::slug).containsExactly(
                "en-support-01", "en-support-02", "en-support-03", "en-support-04", "en-support-05",
                "en-support-06", "en-support-07", "en-support-08", "en-support-09", "en-support-10");
        assertThat(support).extracting(StarterTopic::title).containsExactly(
                "Ticket system basics", "Describing a problem clearly", "Asking for help politely",
                "Email to the IT team", "Meetings and status updates", "Escalating a problem",
                "Onboarding a new colleague", "Writing documentation", "Complaints about IT", "Closing a ticket");
        assertThat(support).extracting(StarterTopic::titleRu).containsExactly(
                "Основы системы заявок", "Ясное описание проблемы", "Вежливая просьба о помощи",
                "Письмо в IT-отдел", "Встречи и статусы", "Эскалация проблемы",
                "Знакомство с новым коллегой", "Написание документации", "Жалобы на IT", "Закрытие заявки");
        assertThat(support).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldHaveExactlyTenQuestionsInEachLesson() {
        ContentEnglishSupport.TOPICS.forEach(topic -> assertThat(topic.questions())
                .as("questions of %s", topic.slug())
                .hasSize(10));
    }

    @Test
    void shouldHaveThreeOrFourOptionsAndExactlyOneValidCorrectIndexForEveryChoice() {
        ContentEnglishSupport.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.CHOICE)
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                            .isBetween(0, q.options().size() - 1);
                    assertThat(q.options()).as("option texts of %s", q.prompt())
                            .allSatisfy(option -> assertThat(option.text()).isNotBlank());
                }));
    }

    @Test
    void shouldHaveValidOptionsAndCorrectIndexForEveryListenQuestion() {
        ContentEnglishSupport.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.LISTEN)
                .forEach(q -> {
                    assertThat(q.audioText()).as("audioText of %s", q.prompt()).isNotBlank();
                    assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                            .isBetween(0, q.options().size() - 1);
                }));
    }

    @Test
    void shouldHaveNonBlankDescriptionsAndExplanationsInBothLanguages() {
        ContentEnglishSupport.TOPICS.forEach(topic -> {
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
            topic.questions().forEach(q -> {
                assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
                assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
            });
        });
    }

    @Test
    void shouldKeepEveryAcceptedAnswerOfTypedExercisesAtMostFourWords() {
        // The grader needs natural answers of at most four words; longer ones must be shortened in the prompt.
        ContentEnglishSupport.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE
                        || q.type() == QuestionType.WORD_BANK
                        || q.type() == QuestionType.TRANSCRIBE)
                .forEach(q -> {
                    assertThat(q.acceptedAnswers()).as("answers of %s", q.prompt()).isNotEmpty();
                    assertThat(q.acceptedAnswers()).allSatisfy(answer -> assertThat(AnswerGrader.words(answer))
                            .as("words of accepted answer '%s' in %s", answer, topic.slug())
                            .isNotEmpty()
                            .hasSizeLessThanOrEqualTo(4));
                }));
    }

    @Test
    void shouldUseDecoysThatAreNotWordsOfTheFirstAcceptedAnswer() {
        ContentEnglishSupport.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.WORD_BANK)
                .forEach(q -> {
                    List<String> answerWords = AnswerGrader.words(q.acceptedAnswers().get(0));
                    assertThat(q.decoys()).as("decoys of %s", q.prompt())
                            .hasSizeBetween(1, 2)
                            .doesNotContainAnyElementsOf(answerWords);
                }));
    }

    @Test
    void shouldHaveSupportTypesInEachLesson() {
        // Every lesson mixes CHOICE with at least one typed exercise.
        ContentEnglishSupport.TOPICS.forEach(topic -> {
            List<QuestionType> types = topic.questions().stream().map(StarterQuestion::type).toList();
            assertThat(types).as("types of %s", topic.slug()).contains(QuestionType.CHOICE);
            assertThat(types).as("typed exercises of %s", topic.slug())
                    .anyMatch(type -> type != QuestionType.CHOICE);
        });
    }
}
