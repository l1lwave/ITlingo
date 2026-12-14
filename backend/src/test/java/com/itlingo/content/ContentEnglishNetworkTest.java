package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.junit.jupiter.api.Test;

// Checks the ten English network lessons (theme 4 of plan 2026-12-10-english-themes-100-lessons). Needs no database.
class ContentEnglishNetworkTest {

    @Test
    void shouldAddTheTenNetworkLessonsInOrderForTheEnglishCourse() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> network = ContentEnglishNetwork.TOPICS;

        assertThat(all).containsSubsequence(network.toArray(new StarterTopic[0]));
        assertThat(network).extracting(StarterTopic::slug)
                .containsExactly("en-network-01", "en-network-02", "en-network-03", "en-network-04", "en-network-05",
                        "en-network-06", "en-network-07", "en-network-08", "en-network-09", "en-network-10");
        assertThat(network).allSatisfy(topic -> assertThat(topic.course()).isEqualTo("english-it"));
    }

    @Test
    void shouldUseTheExpectedTitlesInEnglishAndRussian() {
        assertThat(ContentEnglishNetwork.TOPICS).extracting(StarterTopic::title)
                .containsExactly("Router and modem", "Wi-Fi vs Ethernet", "IP address and DNS", "Ports and firewalls",
                        "VPN basics", "Troubleshooting a slow connection", "Network cables and devices",
                        "Shared folders and printers", "Latency and bandwidth", "Reporting a network outage");
        assertThat(ContentEnglishNetwork.TOPICS).extracting(StarterTopic::titleRu)
                .containsExactly("Роутер и модем", "Wi-Fi и кабель", "IP-адрес и DNS", "Порты и файрволы",
                        "Основы VPN", "Медленное соединение", "Сетевые кабели и устройства",
                        "Общие папки и принтеры", "Задержка и пропускная способность", "Сообщение о сбое сети");
    }

    @Test
    void shouldHaveTenQuestionsInEachLesson() {
        ContentEnglishNetwork.TOPICS.forEach(topic -> assertThat(topic.questions())
                .as("questions of %s", topic.slug())
                .hasSize(10));
    }

    @Test
    void shouldHaveThreeToFourOptionsAndOneValidCorrectIndexForEveryChoiceQuestion() {
        ContentEnglishNetwork.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type().isOptionAnswer())
                .forEach(q -> {
                    assertThat(q.options()).as("options of %s", q.prompt()).hasSizeBetween(3, 4);
                    assertThat(q.correctIndex()).as("correctIndex of %s", q.prompt())
                            .isBetween(0, q.options().size() - 1);
                }));
    }

    @Test
    void shouldHaveNonBlankExplanationsInEnglishAndRussianForEveryQuestion() {
        ContentEnglishNetwork.TOPICS.forEach(topic -> topic.questions().forEach(q -> {
            assertThat(q.explanation()).as("explanation of %s", q.prompt()).isNotBlank();
            assertThat(q.explanationRu()).as("explanationRu of %s", q.prompt()).isNotBlank();
        }));
    }

    @Test
    void shouldHaveNonBlankDescriptionsForEveryLesson() {
        ContentEnglishNetwork.TOPICS.forEach(topic -> {
            assertThat(topic.description()).as("description of %s", topic.slug()).isNotBlank();
            assertThat(topic.descriptionRu()).as("descriptionRu of %s", topic.slug()).isNotBlank();
        });
    }

    @Test
    void shouldAcceptTheItsVariantButRejectAWrongSentenceForTheSlowSpeedTranslation() {
        StarterQuestion question = ContentEnglishNetwork.TOPICS.stream()
                .filter(t -> t.slug().equals("en-network-06"))
                .flatMap(t -> t.questions().stream())
                .filter(q -> q.prompt().equals("Я проверил скорость, и она низкая."))
                .findFirst()
                .orElseThrow();

        // "it's" and "its" are the same word after normalization, so the variant with an apostrophe passes.
        assertThat(AnswerGrader.grade("I checked the speed and it's low.", question.acceptedAnswers()).passed())
                .isTrue();
        // A clearly unrelated sentence must fail.
        assertThat(AnswerGrader.grade("Yesterday I bought a new laptop.", question.acceptedAnswers()).passed())
                .isFalse();
    }

    @Test
    void shouldHaveNonEmptyAcceptedAnswersForTranslateAndWordBankQuestions() {
        ContentEnglishNetwork.TOPICS.forEach(topic -> topic.questions().stream()
                .filter(q -> q.type() == QuestionType.TRANSLATE || q.type() == QuestionType.WORD_BANK)
                .forEach(q -> assertThat(q.acceptedAnswers())
                        .as("acceptedAnswers of %s in %s", q.prompt(), topic.slug())
                        .isNotEmpty()
                        .allSatisfy(answer -> assertThat(answer).isNotBlank())));
    }

    @Test
    void shouldHaveUniqueSlugsAmongAllStarterTopics() {
        List<String> allSlugs = StarterContent.TOPICS.stream().map(StarterTopic::slug).toList();

        assertThat(allSlugs).doesNotHaveDuplicates();
    }

    @Test
    void shouldKeepTheOriginalQuestionFieldsValidForEveryQuestion() {
        ContentEnglishNetwork.TOPICS.forEach(topic -> topic.questions().forEach(q -> {
            assertThat(q.prompt()).as("prompt of %s", topic.slug()).isNotBlank();
            assertThat(q.type()).as("type of %s", q.prompt()).isNotNull();
            if (q.type() == QuestionType.LISTEN || q.type() == QuestionType.TRANSCRIBE) {
                assertThat(q.audioText()).as("audioText of %s", q.prompt()).isNotBlank();
            }
            if (q.type() == QuestionType.MATCH) {
                assertThat(q.pairs()).as("pairs of %s", q.prompt()).hasSizeBetween(2, 10);
            }
        }));
    }
}
