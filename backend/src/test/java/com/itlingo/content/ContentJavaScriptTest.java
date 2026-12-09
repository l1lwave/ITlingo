package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// Checks the shipped JavaScript starter topics themselves; it needs no database.
class ContentJavaScriptTest {

    private static final List<String> NEW_SLUGS = List.of(
            "javascript-basics", "javascript-functions", "javascript-async");

    /** Text of the correct option of each CHOICE question, in question order. */
    private static final List<List<String>> EXPECTED_CORRECT_OPTIONS = List.of(
            // javascript-basics
            List.of("A TypeError is thrown at runtime: Assignment to constant variable", "'string'",
                    "3 + 3 = 6", "NaN", "234", "75", "0", "undefined"),
            // javascript-functions
            List.of("hi", "It throws TypeError: sayHi is not a function", "{ id: 1 }", "3", "2",
                    "Hi, guest Hi, null", "6",
                    "It throws ReferenceError: Cannot access 'x' before initialization"),
            // javascript-async
            List.of("[20, 30]", "30", "'guest' and { age: 31, city: 'Oslo' }", "2 2", "recovered",
                    "It stays rejected and its state never changes again", "0 1 3 2", "3 3 3"));

    private static StarterTopic topic(String slug) {
        return StarterContent.TOPICS.stream()
                .filter(t -> t.slug().equals(slug))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing starter topic " + slug));
    }

    @Test
    void shouldAddThreeJavaScriptTopicsInLearningOrder() {
        List<String> javascriptSlugs = StarterContent.TOPICS.stream()
                .filter(t -> "javascript".equals(t.course()))
                .map(StarterTopic::slug)
                .toList();

        assertThat(javascriptSlugs).containsSubsequence(NEW_SLUGS);
    }

    @Test
    void shouldUseCourseJavascriptForEveryNewTopic() {
        for (String slug : NEW_SLUGS) {
            assertThat(topic(slug).course()).as("course of %s", slug).isEqualTo("javascript");
        }
    }

    @Test
    void shouldHaveUniqueSlugsAcrossAllStarterTopics() {
        List<String> slugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(slugs).doesNotHaveDuplicates();
        for (String slug : NEW_SLUGS) {
            assertThat(slugs.stream().filter(slug::equals).count()).as("occurrences of %s", slug).isEqualTo(1);
        }
    }

    @Test
    void shouldHaveTitlesDescriptionsAndRussianTextForEveryNewTopic() {
        for (String slug : NEW_SLUGS) {
            StarterTopic t = topic(slug);

            assertThat(t.title()).as("title of %s", slug).isNotBlank();
            assertThat(t.titleRu()).as("titleRu of %s", slug).isNotBlank();
            assertThat(t.description()).as("description of %s", slug).isNotBlank();
            assertThat(t.descriptionRu()).as("descriptionRu of %s", slug).isNotBlank();
        }
    }

    @Test
    void shouldHaveTenQuestionsWithEightChoiceAndTwoTranslateInEachNewTopic() {
        for (String slug : NEW_SLUGS) {
            List<StarterQuestion> questions = topic(slug).questions();

            assertThat(questions).as("question count of %s", slug).hasSize(10);
            assertThat(questions).as("CHOICE count of %s", slug)
                    .filteredOn(q -> q.type() == QuestionType.CHOICE).hasSize(8);
            assertThat(questions).as("TRANSLATE count of %s", slug)
                    .filteredOn(q -> q.type() == QuestionType.TRANSLATE).hasSize(2);
        }
    }

    @Test
    void shouldHaveExactlyOneValidCorrectIndexInEveryChoiceQuestion() {
        for (String slug : NEW_SLUGS) {
            for (StarterQuestion q : topic(slug).questions()) {
                if (q.type() != QuestionType.CHOICE) {
                    continue;
                }
                assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                        .isBetween(0, q.options().size() - 1);
                assertThat(q.options().stream().map(o -> o.text()).distinct().count())
                        .as("distinct option texts of %s", q.prompt())
                        .isEqualTo(q.options().size());
            }
        }
    }

    @Test
    void shouldHaveNonBlankExplanationsForEveryQuestion() {
        for (String slug : NEW_SLUGS) {
            for (StarterQuestion q : topic(slug).questions()) {
                assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
                assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
            }
        }
    }

    @Test
    void shouldHaveAcceptedAnswersForEveryTranslateQuestion() {
        for (String slug : NEW_SLUGS) {
            List<StarterQuestion> translate = topic(slug).questions().stream()
                    .filter(q -> q.type() == QuestionType.TRANSLATE)
                    .collect(Collectors.toList());

            for (StarterQuestion q : translate) {
                assertThat(q.direction()).as("direction of %s", q.prompt()).isNotNull();
                assertThat(q.acceptedAnswers()).as("accepted answers of %s", q.prompt())
                        .hasSizeBetween(1, 5);
                assertThat(q.acceptedAnswers()).as("blank accepted answer of %s", q.prompt())
                        .noneMatch(String::isBlank);
            }
        }
    }

    @Test
    void shouldPointCorrectIndexToTheExpectedOptionInEveryChoiceQuestion() {
        for (int i = 0; i < NEW_SLUGS.size(); i++) {
            List<StarterQuestion> choice = topic(NEW_SLUGS.get(i)).questions().stream()
                    .filter(q -> q.type() == QuestionType.CHOICE)
                    .toList();
            List<String> correctTexts = choice.stream()
                    .map(q -> q.options().get(q.correctIndex()).text())
                    .toList();

            assertThat(correctTexts).as("correct options of %s", NEW_SLUGS.get(i))
                    .isEqualTo(EXPECTED_CORRECT_OPTIONS.get(i));
        }
    }
}
