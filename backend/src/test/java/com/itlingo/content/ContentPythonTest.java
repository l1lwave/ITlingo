package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the shipped Python starter topics themselves; it needs no database.
class ContentPythonTest {

    private static final List<String> NEW_SLUGS = List.of(
            "python-variables", "python-collections", "python-files", "python-comprehensions");

    /** Text of the correct option of each CHOICE question, in question order. */
    private static final List<List<String>> EXPECTED_CORRECT_OPTIONS = List.of(
            // python-variables
            List.of("7", "float", "False", "-4", "3", "a-b", "int(age) + 1", "<class 'bool'>"),
            // python-collections
            List.of("3", "items.pop()", "t[0] = 9 raises TypeError", "0", "3", "['b', 'c', 'd']",
                    "[3, 2, 1]", "[1, 2, 3]"),
            // python-files
            List.of("None", "Hello, Ann", "UnboundLocalError is raised", "'r' (read text)", "'a'",
                    "with open(path) as f:", "f.read()", "ValueError"),
            // python-comprehensions
            List.of("[0, 4, 8]", "{'go': 2, 'python': 6}", "['odd' if n % 2 else 'even' for n in [1, 2, 3]]",
                    "['fig', 'pear', 'banana']", "('b', 1)", "TypeError", "IndexError", "KeyError"));

    private static final String AUTOMATION_SLUG = "python-automation";

    /** Text of the correct option of each CHOICE question of python-automation, in question order. */
    private static final List<String> AUTOMATION_CORRECT_OPTIONS = List.of(
            "'.gz'", "'exports'", "os.listdir(folder)", "['alpha', 'beta', '']", "line.rstrip('\\n')",
            "[['name', 'age'], ['Ann', '30']]", "'a,b c,\"d,e\"\\r\\n'",
            "It lets csv control the line endings, so text mode does not add an extra carriage return",
            "if not dst.exists(): src.rename(dst)", "3");

    private static StarterTopic topic(String slug) {
        return StarterContent.TOPICS.stream()
                .filter(t -> t.slug().equals(slug))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing starter topic " + slug));
    }

    @Test
    void shouldAddFourPythonTopicsAfterTheOriginalOnesInLearningOrder() {
        List<String> pythonSlugs = StarterContent.TOPICS.stream()
                .filter(t -> "python".equals(t.course()))
                .map(StarterTopic::slug)
                .toList();

        assertThat(pythonSlugs).containsSubsequence("python-basics", "python-functions");
        assertThat(pythonSlugs).containsSubsequence(NEW_SLUGS);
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
    void shouldHaveValidChoiceQuestionsWithExplanations() {
        for (String slug : NEW_SLUGS) {
            for (StarterQuestion q : topic(slug).questions()) {
                if (q.type() != QuestionType.CHOICE) {
                    continue;
                }
                assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                        .isBetween(0, q.options().size() - 1);
                assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
                assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
            }
        }
    }

    @Test
    void shouldPointCorrectIndexToTheExpectedOptionInEveryChoiceQuestion() {
        for (int i = 0; i < NEW_SLUGS.size(); i++) {
            List<StarterQuestion> choice = topic(NEW_SLUGS.get(i)).questions().stream()
                    .filter(q -> q.type() == QuestionType.CHOICE)
                    .toList();
            List<String> expected = EXPECTED_CORRECT_OPTIONS.get(i);

            assertThat(choice).hasSameSizeAs(expected);
            for (int j = 0; j < choice.size(); j++) {
                StarterQuestion q = choice.get(j);
                String correct = q.options().get(q.correctIndex()).text();
                assertThat(correct).as("correct option of %s", q.prompt()).isEqualTo(expected.get(j));
            }
        }
    }

    @Test
    void shouldHaveDirectionAndAcceptedAnswersForEveryTranslateQuestion() {
        for (String slug : NEW_SLUGS) {
            for (StarterQuestion q : topic(slug).questions()) {
                if (q.type() != QuestionType.TRANSLATE) {
                    continue;
                }
                assertThat(q.direction()).as("direction of %s", q.prompt()).isNotNull();
                assertThat(q.acceptedAnswers()).as("acceptedAnswers of %s", q.prompt()).hasSizeBetween(1, 5);
                assertThat(q.acceptedAnswers()).doesNotContainNull();
                assertThat(q.explanation()).isNotBlank();
                assertThat(q.explanationRu()).isNotBlank();
            }
        }
    }

    @Test
    void shouldHaveRussianTitleAndDescriptionForEachNewTopic() {
        for (String slug : NEW_SLUGS) {
            StarterTopic t = topic(slug);

            assertThat(t.course()).isEqualTo("python");
            assertThat(t.titleRu()).isNotBlank();
            assertThat(t.descriptionRu()).isNotBlank();
        }
    }

    @Test
    void shouldAddAutomationTopicAfterComprehensions() {
        List<String> pythonSlugs = StarterContent.TOPICS.stream()
                .filter(t -> "python".equals(t.course()))
                .map(StarterTopic::slug)
                .toList();

        assertThat(pythonSlugs).containsSubsequence("python-comprehensions", AUTOMATION_SLUG);
    }

    @Test
    void shouldHaveTwelveQuestionsWithTenChoiceAndTwoTranslateInAutomationTopic() {
        List<StarterQuestion> questions = topic(AUTOMATION_SLUG).questions();

        assertThat(questions).hasSize(12);
        assertThat(questions).filteredOn(q -> q.type() == QuestionType.CHOICE).hasSize(10);
        assertThat(questions).filteredOn(q -> q.type() == QuestionType.TRANSLATE).hasSize(2);
    }

    @Test
    void shouldHaveValidChoiceQuestionsWithExplanationsInAutomationTopic() {
        for (StarterQuestion q : topic(AUTOMATION_SLUG).questions()) {
            assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
            if (q.type() != QuestionType.CHOICE) {
                continue;
            }
            assertThat(q.promptRu()).as("promptRu of %s", q.prompt()).isNotBlank();
            assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
            assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                    .isBetween(0, q.options().size() - 1);
        }
    }

    @Test
    void shouldPointCorrectIndexToTheExpectedOptionInAutomationTopic() {
        List<StarterQuestion> choice = topic(AUTOMATION_SLUG).questions().stream()
                .filter(q -> q.type() == QuestionType.CHOICE)
                .toList();

        assertThat(choice).hasSameSizeAs(AUTOMATION_CORRECT_OPTIONS);
        for (int j = 0; j < choice.size(); j++) {
            StarterQuestion q = choice.get(j);
            String correct = q.options().get(q.correctIndex()).text();
            assertThat(correct).as("correct option of %s", q.prompt()).isEqualTo(AUTOMATION_CORRECT_OPTIONS.get(j));
        }
    }

    @Test
    void shouldHaveDirectionAndAcceptedAnswersForAutomationTranslateQuestions() {
        for (StarterQuestion q : topic(AUTOMATION_SLUG).questions()) {
            if (q.type() != QuestionType.TRANSLATE) {
                continue;
            }
            assertThat(q.direction()).as("direction of %s", q.prompt()).isNotNull();
            assertThat(q.acceptedAnswers()).as("acceptedAnswers of %s", q.prompt()).hasSizeBetween(1, 5);
            assertThat(q.acceptedAnswers()).doesNotContainNull();
        }
    }

    @Test
    void shouldHaveRussianTitleAndDescriptionForAutomationTopic() {
        StarterTopic t = topic(AUTOMATION_SLUG);

        assertThat(t.course()).isEqualTo("python");
        assertThat(t.titleRu()).isNotBlank();
        assertThat(t.descriptionRu()).isNotBlank();
    }
}
