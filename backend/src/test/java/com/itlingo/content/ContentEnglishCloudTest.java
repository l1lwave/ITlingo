package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the ten cloud lessons of the english-it course (plan 2026-12-10-english-themes-100-lessons). Needs no database.
class ContentEnglishCloudTest {

    @Test
    void shouldAddTenCloudLessonsInOrderForTheEnglishCourse() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> cloud = ContentEnglishCloud.TOPICS;

        assertThat(all).containsSubsequence(cloud.toArray(new StarterTopic[0]));
        assertThat(cloud).extracting(StarterTopic::slug)
                .containsExactly("en-cloud-01", "en-cloud-02", "en-cloud-03", "en-cloud-04", "en-cloud-05",
                        "en-cloud-06", "en-cloud-07", "en-cloud-08", "en-cloud-09", "en-cloud-10");
        assertThat(cloud).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldHaveTenQuestionsInEachLesson() {
        assertThat(ContentEnglishCloud.TOPICS).allSatisfy(topic ->
                assertThat(topic.questions()).as("questions of %s", topic.slug()).hasSize(10));
    }

    @Test
    void shouldHaveNonBlankTitlesAndDescriptionsForEveryLesson() {
        assertThat(ContentEnglishCloud.TOPICS).allSatisfy(topic -> {
            assertThat(topic.title()).as("title of %s", topic.slug()).isNotBlank();
            assertThat(topic.titleRu()).as("titleRu of %s", topic.slug()).isNotBlank();
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        });
    }

    @Test
    void shouldHaveNonBlankExplanationsInEnglishAndRussianForEveryQuestion() {
        ContentEnglishCloud.TOPICS.forEach(topic -> topic.questions().forEach(q -> {
            assertThat(q.explanation()).as("explanation of %s in %s", q.prompt(), topic.slug()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s in %s", q.prompt(), topic.slug()).isNotBlank();
        }));
    }

    @Test
    void shouldHaveOneValidCorrectIndexForEveryChoiceAndListenQuestion() {
        ContentEnglishCloud.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type().isOptionAnswer())
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s in %s", q.prompt(), topic.slug()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s in %s", q.prompt(), topic.slug())
                            .isBetween(0, q.options().size() - 1);
                    assertThat(q.options()).as("option texts of %s", q.prompt())
                            .allSatisfy(option -> assertThat(option.text()).isNotBlank());
                    assertThat(q.options().stream().map(option -> option.text()).distinct().count())
                            .as("distinct options of %s", q.prompt())
                            .isEqualTo(q.options().size());
                }));
    }

    @Test
    void shouldHaveAtMostFourWordsInEveryAcceptedAnswer() {
        ContentEnglishCloud.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE
                        || q.type() == QuestionType.WORD_BANK
                        || q.type() == QuestionType.TRANSCRIBE)
                .forEach(q -> {
                    assertThat(q.acceptedAnswers()).as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                            .isNotEmpty();
                    q.acceptedAnswers().forEach(answer -> assertThat(AnswerGrader.words(answer))
                            .as("words in accepted answer '%s' of %s", answer, topic.slug())
                            .hasSizeLessThanOrEqualTo(4));
                }));
    }

    @Test
    void shouldHaveNonBlankAcceptedAnswersForTranslateAndWordBankQuestions() {
        ContentEnglishCloud.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .allSatisfy(answer -> assertThat(answer).isNotBlank())));
    }

    @Test
    void shouldUseOnlyTheCourseQuestionTypesInEachLesson() {
        ContentEnglishCloud.TOPICS.forEach(topic -> assertThat(topic.questions())
                .extracting(StarterQuestion::type)
                .allSatisfy(type -> assertThat(type).isIn(QuestionType.CHOICE, QuestionType.TRANSLATE,
                        QuestionType.WORD_BANK, QuestionType.TRANSCRIBE, QuestionType.MATCH,
                        QuestionType.LISTEN)));
    }
}
