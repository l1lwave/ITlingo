package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterOption;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the ten mobile lessons (theme 9 of plan 2026-12-10-english-themes-100-lessons) through the registry,
// as the ContentEnglishMobile javadoc requires. Needs no database.
class ContentEnglishMobileTest {

    private static final List<String> SLUGS = List.of(
            "en-mobile-01", "en-mobile-02", "en-mobile-03", "en-mobile-04", "en-mobile-05",
            "en-mobile-06", "en-mobile-07", "en-mobile-08", "en-mobile-09", "en-mobile-10");

    private static List<StarterTopic> mobileLessons() {
        return StarterContent.TOPICS.stream().filter(t -> t.slug().startsWith("en-mobile-")).toList();
    }

    private static List<StarterQuestion> mobileQuestions() {
        return mobileLessons().stream().flatMap(t -> t.questions().stream()).toList();
    }

    @Test
    void shouldHaveTenMobileLessonsWithExpectedSlugsInOrder() {
        assertThat(mobileLessons().stream().map(StarterTopic::slug).toList()).containsExactlyElementsOf(SLUGS);
    }

    @Test
    void shouldPutEveryMobileLessonInTheEnglishItCourseWithTitlesAndDescriptions() {
        for (StarterTopic topic : mobileLessons()) {
            assertThat(topic.course()).as("course of %s", topic.slug()).isEqualTo("english-it");
            assertThat(topic.title()).as("title of %s", topic.slug()).isNotBlank();
            assertThat(topic.titleRu()).as("titleRu of %s", topic.slug()).isNotBlank();
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        }
    }

    @Test
    void shouldHaveTenQuestionsInEveryMobileLesson() {
        for (StarterTopic topic : mobileLessons()) {
            assertThat(topic.questions()).as("questions of %s", topic.slug()).hasSize(10);
        }
    }

    @Test
    void shouldHaveNonBlankExplanationsInEveryMobileQuestion() {
        for (StarterQuestion q : mobileQuestions()) {
            assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        }
    }

    @Test
    void shouldHaveOneValidCorrectIndexAndDistinctOptionsForEveryChoiceAndListenQuestion() {
        for (StarterQuestion q : mobileQuestions()) {
            if (!q.type().isOptionAnswer()) {
                continue;
            }
            List<String> texts = q.options().stream().map(StarterOption::text).toList();
            assertThat(texts).as("options of %s", q.prompt()).hasSizeBetween(3, 4).doesNotHaveDuplicates();
            assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                    .isBetween(0, q.options().size() - 1);
        }
    }

    @Test
    void shouldKeepEveryAcceptedAnswerAtFourWordsOrLessSoThatOneWrongWordFails() {
        for (StarterQuestion q : mobileQuestions()) {
            if (q.type() != QuestionType.TRANSLATE && q.type() != QuestionType.WORD_BANK
                    && q.type() != QuestionType.TRANSCRIBE) {
                continue;
            }
            assertThat(q.acceptedAnswers()).as("accepted answers of %s", q.prompt()).isNotEmpty();
            for (String accepted : q.acceptedAnswers()) {
                assertThat(AnswerGrader.words(accepted)).as("words of '%s'", accepted)
                        .isNotEmpty()
                        .hasSizeLessThanOrEqualTo(4);
            }
        }
    }

    @Test
    void shouldKeepWordBankDecoysOutOfTheCorrectAnswer() {
        for (StarterQuestion q : mobileQuestions()) {
            if (q.type() != QuestionType.WORD_BANK) {
                continue;
            }
            List<String> correctWords = AnswerGrader.words(q.acceptedAnswers().get(0));
            for (String decoy : q.decoys()) {
                assertThat(correctWords).as("decoy '%s' of %s", decoy, q.prompt())
                        .doesNotContain(AnswerGrader.normalize(decoy));
            }
        }
    }
}
