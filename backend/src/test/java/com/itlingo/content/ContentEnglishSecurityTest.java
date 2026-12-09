package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

// Checks the ten security lessons of the English course (theme 7). Needs no database.
class ContentEnglishSecurityTest {

    @Test
    void shouldAddTheTenSecurityLessonsInOrderForTheEnglishCourse() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> security = ContentEnglishSecurity.TOPICS;

        assertThat(all).containsSubsequence(security.toArray(new StarterTopic[0]));
        assertThat(security).extracting(StarterTopic::slug)
                .containsExactly("en-security-01", "en-security-02", "en-security-03", "en-security-04",
                        "en-security-05", "en-security-06", "en-security-07", "en-security-08",
                        "en-security-09", "en-security-10");
        assertThat(security).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldUseTheExpectedEnglishAndRussianTitles() {
        assertThat(ContentEnglishSecurity.TOPICS).extracting(StarterTopic::title).containsExactly(
                "Passwords and accounts", "Two-factor authentication", "Phishing emails", "Malware and viruses",
                "Encryption basics", "Access rights", "Security updates", "Data leaks",
                "Reporting a security incident", "Security policy talk");
        assertThat(ContentEnglishSecurity.TOPICS).extracting(StarterTopic::titleRu).containsExactly(
                "Пароли и аккаунты", "Двухфакторная аутентификация", "Фишинговые письма", "Вредоносное ПО",
                "Основы шифрования", "Права доступа", "Обновления безопасности", "Утечки данных",
                "Сообщение об инциденте безопасности", "Разговор о политике безопасности");
    }

    @Test
    void shouldHaveTenQuestionsInEachLesson() {
        assertThat(ContentEnglishSecurity.TOPICS).allSatisfy(topic ->
                assertThat(topic.questions()).as("questions of %s", topic.slug()).hasSize(10));
    }

    @Test
    void shouldHaveThreeOrFourOptionsAndOneValidCorrectIndexForEveryChoiceQuestion() {
        ContentEnglishSecurity.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type().isOptionAnswer())
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                            .isBetween(0, q.options().size() - 1);
                    assertThat(q.options()).as("option texts of %s", q.prompt())
                            .allSatisfy(option -> assertThat(option.text()).isNotBlank());
                }));
    }

    @Test
    void shouldHaveNonBlankExplanationsInEnglishAndRussianForEveryQuestion() {
        ContentEnglishSecurity.TOPICS.forEach(topic -> topic.questions().forEach(q -> {
            assertThat(q.explanation()).as("explanation of %s in %s", q.prompt(), topic.slug()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s in %s", q.prompt(), topic.slug()).isNotBlank();
        }));
    }

    @Test
    void shouldHaveNonBlankDescriptionsInEnglishAndRussianForEveryLesson() {
        ContentEnglishSecurity.TOPICS.forEach(topic -> {
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        });
    }

    @Test
    void shouldHaveNonEmptyAcceptedAnswersForEveryTranslateWordBankAndTranscribeQuestion() {
        ContentEnglishSecurity.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(ContentEnglishSecurityTest::isTypedAnswer)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .isNotEmpty()
                        .allSatisfy(answer -> assertThat(answer).isNotBlank())));
    }

    @Test
    void shouldKeepEveryAcceptedAnswerAtMostFourWords() {
        ContentEnglishSecurity.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(ContentEnglishSecurityTest::isTypedAnswer)
                .forEach(q -> q.acceptedAnswers().forEach(answer ->
                        assertThat(wordCount(answer))
                                .as("words in accepted answer '%s' of %s in %s", answer, q.prompt(), topic.slug())
                                .isLessThanOrEqualTo(4))));
    }

    @Test
    void shouldKeepWordBankDecoysOutOfTheFirstAcceptedAnswer() {
        ContentEnglishSecurity.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.WORD_BANK)
                .forEach(q -> {
                    List<String> answerWords = List.of(normalizedWords(q.acceptedAnswers().get(0)));
                    assertThat(q.decoys()).as("decoys of %s in %s", q.prompt(), topic.slug())
                            .isNotEmpty()
                            .doesNotContainAnyElementsOf(answerWords);
                }));
    }

    // TRANSLATE, WORD_BANK and TRANSCRIBE questions have typed answers; the grader compares them as text.
    private static boolean isTypedAnswer(StarterQuestion q) {
        return q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK
                || q.type() == QuestionType.TRANSCRIBE;
    }

    // Counts words the way the grader does: apostrophes are dropped, every other non-letter splits words.
    private static int wordCount(String text) {
        return normalizedWords(text).length;
    }

    private static String[] normalizedWords(String text) {
        String normalized = text.toLowerCase(Locale.ROOT)
                .replaceAll("['’‘`´]", "")
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim();
        return normalized.isEmpty() ? new String[0] : normalized.split(" ");
    }
}
