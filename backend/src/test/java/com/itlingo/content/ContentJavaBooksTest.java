package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

// Checks the shipped Java book-inspired starter topics themselves; it needs no database.
class ContentJavaBooksTest {

    private static final List<String> NEW_SLUGS = List.of(
            "java-first-steps", "java-clean-names", "java-clean-functions");

    /** Text of the correct option of each CHOICE question, in question order. */
    private static final List<List<String>> EXPECTED_CORRECT_OPTIONS = List.of(
            // java-first-steps
            List.of("A class is a blueprint, and an object is an instance created from it",
                    "Instance fields",
                    "A special method that runs when new creates an object",
                    "int",
                    "5",
                    "small",
                    "10",
                    "It can be called as ClassName.method(...) without creating an object",
                    "10",
                    "public static void main(String[] args)"),
            // java-clean-names (the two TRANSLATE questions have no options)
            List.of("daysSinceLastPayment",
                    "The name suggests a List while the type is a Map, which misleads readers",
                    "isAccountLocked",
                    "// Retry limit is 3 because the payment gateway locks the card after 3 failed calls",
                    "Delete it, because version control keeps the history",
                    "Replace 2 with a named constant such as ADMIN_ROLE and remove the comment",
                    "Readers cannot tell whether the three words mean the same concept",
                    "computeTotalPriceWithTax"),
            // java-clean-functions
            List.of("It has more than one reason to change, so it should be split",
                    "createUser(NewUserRequest request)",
                    "Split it into renderCompact() and renderFull()",
                    "String nextTicket()",
                    "An empty list",
                    "Throw specific exceptions, such as a missing-file and a locked-file exception",
                    "Keep them separate, because the duplication is accidental",
                    "Extract parsing, validation and printing into small, well-named methods",
                    "A call to validate(order), then price(order), then save(order)",
                    "Move the try body and the error handling into their own small functions"));

    private static StarterTopic topic(String slug) {
        return StarterContent.TOPICS.stream()
                .filter(t -> t.slug().equals(slug))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing starter topic " + slug));
    }

    @Test
    void shouldAddThreeJavaTopicsAfterTheOriginalJavaTopicInLearningOrder() {
        List<String> javaSlugs = StarterContent.TOPICS.stream()
                .filter(t -> "java".equals(t.course()))
                .map(StarterTopic::slug)
                .toList();

        assertThat(javaSlugs).containsSubsequence("java", "java-first-steps", "java-clean-names",
                "java-clean-functions");
    }

    @Test
    void shouldHaveUniqueSlugsAcrossAllTopics() {
        List<String> slugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(slugs).doesNotHaveDuplicates();
        assertThat(Set.copyOf(slugs)).containsAll(NEW_SLUGS);
    }

    @Test
    void shouldAssignTheJavaCourseToEveryNewTopic() {
        for (String slug : NEW_SLUGS) {
            assertThat(topic(slug).course()).as("course of %s", slug).isEqualTo("java");
        }
    }

    @Test
    void shouldHaveExpectedQuestionCountsAndTypesInEachTopic() {
        List<StarterQuestion> first = topic("java-first-steps").questions();
        assertThat(first).hasSize(10);
        assertThat(first).filteredOn(q -> q.type() == QuestionType.CHOICE).hasSize(10);

        List<StarterQuestion> names = topic("java-clean-names").questions();
        assertThat(names).hasSize(10);
        assertThat(names).filteredOn(q -> q.type() == QuestionType.CHOICE).hasSize(8);
        assertThat(names).filteredOn(q -> q.type() == QuestionType.TRANSLATE).hasSize(2);

        List<StarterQuestion> functions = topic("java-clean-functions").questions();
        assertThat(functions).hasSize(10);
        assertThat(functions).filteredOn(q -> q.type() == QuestionType.CHOICE).hasSize(10);
    }

    @Test
    void shouldHaveOneCorrectIndexInsideRangeInEveryChoiceQuestion() {
        for (String slug : NEW_SLUGS) {
            for (StarterQuestion q : topic(slug).questions()) {
                if (q.type() != QuestionType.CHOICE) {
                    continue;
                }
                assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                        .isBetween(0, q.options().size() - 1);
                List<String> texts = q.options().stream().map(StarterContent.StarterOption::text).toList();
                assertThat(texts).as("distinct options of %s", q.prompt()).doesNotHaveDuplicates();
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
    void shouldHaveNonBlankExplanationsAndRussianTextsForEveryQuestion() {
        for (String slug : NEW_SLUGS) {
            for (StarterQuestion q : topic(slug).questions()) {
                assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
                assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
                assertThat(q.prompt()).isNotBlank();
            }
        }
    }

    @Test
    void shouldHaveDirectionAndAcceptedAnswersForEveryTranslateQuestion() {
        List<StarterQuestion> translate = topic("java-clean-names").questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE)
                .toList();

        assertThat(translate).hasSize(2);
        for (StarterQuestion q : translate) {
            assertThat(q.direction()).as("direction of %s", q.prompt()).isNotNull();
            assertThat(q.acceptedAnswers()).as("acceptedAnswers of %s", q.prompt()).hasSizeBetween(1, 5);
            assertThat(q.acceptedAnswers()).doesNotContainNull();
        }
    }

    @Test
    void shouldHaveRussianTitleAndDescriptionForEachNewTopic() {
        for (String slug : NEW_SLUGS) {
            StarterTopic t = topic(slug);

            assertThat(t.title()).isNotBlank();
            assertThat(t.titleRu()).isNotBlank();
            assertThat(t.description()).isNotBlank();
            assertThat(t.descriptionRu()).isNotBlank();
        }
    }
}
