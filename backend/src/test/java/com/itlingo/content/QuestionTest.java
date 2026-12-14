package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuestionTest {

    private static Topic topic() {
        return new Topic("java", "Java Basics", "Core concepts");
    }

    private static Question questionWithRussian() {
        return new Question(topic(), "Which keyword?", "Какое ключевое слово?", 1,
                "Because B.", "Потому что B.",
                List.of(new QuestionOption("static", "статический"),
                        new QuestionOption("final", "финальный"),
                        new QuestionOption("abstract", null)));
    }

    private static Question questionWithoutRussian() {
        return new Question(topic(), "Which keyword?", 1, "Because B.", List.of("static", "final", "abstract"));
    }

    @Test
    void shouldReturnRussianPromptExplanationAndOptionsWhenLangIsRu() {
        Question question = questionWithRussian();

        assertThat(question.prompt(Lang.RU)).isEqualTo("Какое ключевое слово?");
        assertThat(question.explanation(Lang.RU)).isEqualTo("Потому что B.");
        assertThat(question.optionTexts(Lang.RU)).containsExactly("статический", "финальный", "abstract");
    }

    @Test
    void shouldReturnEnglishPromptExplanationAndOptionsWhenLangIsEn() {
        Question question = questionWithRussian();

        assertThat(question.prompt(Lang.EN)).isEqualTo("Which keyword?");
        assertThat(question.explanation(Lang.EN)).isEqualTo("Because B.");
        assertThat(question.optionTexts(Lang.EN)).containsExactly("static", "final", "abstract");
    }

    @Test
    void shouldFallBackToEnglishPromptInRussianWhenPromptRuIsNull() {
        Question question = questionWithoutRussian();

        assertThat(question.prompt(Lang.RU)).isEqualTo("Which keyword?");
    }

    @Test
    void shouldFallBackToEnglishExplanationInRussianWhenExplanationRuIsNull() {
        Question question = questionWithoutRussian();

        assertThat(question.explanation(Lang.RU)).isEqualTo("Because B.");
    }

    @Test
    void shouldReturnEnglishOptionTextInRussianWhenOptionTextRuIsNull() {
        Question question = questionWithRussian();

        // Third option has no Russian translation (a technical term), so English is returned in RU.
        assertThat(question.optionTexts(Lang.RU).get(2)).isEqualTo("abstract");
    }

    @Test
    void shouldKeepOptionOrderInBothLanguages() {
        Question question = questionWithRussian();

        assertThat(question.optionTexts(Lang.RU)).hasSize(question.optionTexts(Lang.EN).size());
        assertThat(question.getOptions()).hasSize(3);
    }

    @Test
    void shouldFillEveryMissingRussianFieldAndReturnTheCount() {
        Question question = questionWithoutRussian();

        int filled = question.fillMissingRussian("Какое слово?", "Потому что B.",
                List.of("статический", "финальный", "абстрактный"));

        // prompt + explanation + three options
        assertThat(filled).isEqualTo(5);
        assertThat(question.getPromptRu()).isEqualTo("Какое слово?");
        assertThat(question.getExplanationRu()).isEqualTo("Потому что B.");
        assertThat(question.optionTexts(Lang.RU)).containsExactly("статический", "финальный", "абстрактный");
    }

    @Test
    void shouldSkipNullOptionTranslationsWhenFilling() {
        Question question = questionWithoutRussian();

        // List.of rejects nulls, so Arrays.asList is used for the null entries.
        int filled = question.fillMissingRussian(null, null, Arrays.asList("статический", null, null));

        assertThat(filled).isEqualTo(1);
        assertThat(question.optionTexts(Lang.RU)).containsExactly("статический", "final", "abstract");
    }

    @Test
    void shouldNeverOverwriteExistingRussianFieldsOrOptionTranslations() {
        Question question = questionWithRussian();

        int filled = question.fillMissingRussian("Новый вопрос", "Новое объяснение",
                List.of("новый1", "новый2", "новый3"));

        // Only the third option had no Russian text, so it is the only field filled.
        assertThat(filled).isEqualTo(1);
        assertThat(question.getPromptRu()).isEqualTo("Какое ключевое слово?");
        assertThat(question.getExplanationRu()).isEqualTo("Потому что B.");
        assertThat(question.optionTexts(Lang.RU)).containsExactly("статический", "финальный", "новый3");
    }

    @Test
    void shouldNeverChangeEnglishTextWhenFillingRussian() {
        Question question = questionWithoutRussian();

        question.fillMissingRussian("Какое слово?", "Потому что B.", List.of("а", "б", "в"));

        assertThat(question.getPrompt()).isEqualTo("Which keyword?");
        assertThat(question.getExplanation()).isEqualTo("Because B.");
        assertThat(question.optionTexts(Lang.EN)).containsExactly("static", "final", "abstract");
        assertThat(question.getCorrectIndex()).isEqualTo(1);
    }

    @Test
    void shouldReturnZeroWhenFillingIsRepeatedWithTheSameValues() {
        Question question = questionWithoutRussian();
        List<String> ru = List.of("статический", "финальный", "абстрактный");
        question.fillMissingRussian("Какое слово?", "Потому что B.", ru);

        int secondRun = question.fillMissingRussian("Какое слово?", "Потому что B.", ru);

        assertThat(secondRun).isZero();
    }

    @Test
    void shouldRejectFillingWhenOptionCountDiffersAndChangeNothing() {
        Question question = questionWithoutRussian();

        assertThatThrownBy(() -> question.fillMissingRussian("Какое слово?", "Потому что B.", List.of("а", "б")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Option count mismatch");
        assertThat(question.getPromptRu()).isNull();
        assertThat(question.getExplanationRu()).isNull();
    }

    // --- exercise types (ADR 0007) ---

    @Test
    void shouldTreatNullTypeOfAnOldRowAsChoiceAndHideTypeSpecificFields() {
        Question question = questionWithRussian();
        // Rows created before ADR 0007 have a null type column.
        org.springframework.test.util.ReflectionTestUtils.setField(question, "type", null);

        assertThat(question.getType()).isEqualTo(QuestionType.CHOICE);
        assertThat(question.getDirection()).isNull();
        assertThat(question.getAudioText()).isNull();
        assertThat(question.getAcceptedAnswers()).isEmpty();
    }

    @Test
    void shouldCreateTranslateQuestionWithoutOptionsAndWithAcceptedAnswers() {
        Question question = Question.translate(topic(), "Я исправил баг.", null, TranslationDirection.RU_EN,
                "Past simple.", "Прошедшее время.", List.of("I fixed a bug.", "I fixed the bug."));

        assertThat(question.getType()).isEqualTo(QuestionType.TRANSLATE);
        assertThat(question.getDirection()).isEqualTo(TranslationDirection.RU_EN);
        assertThat(question.getAudioText()).isNull();
        assertThat(question.getOptions()).isEmpty();
        assertThat(question.getCorrectIndex()).isEqualTo(-1);
        assertThat(question.getAcceptedAnswers()).containsExactly("I fixed a bug.", "I fixed the bug.");
        // The source sentence has no Russian prompt and is shown as is in both languages.
        assertThat(question.prompt(Lang.RU)).isEqualTo("Я исправил баг.");
        assertThat(question.explanation(Lang.RU)).isEqualTo("Прошедшее время.");
    }

    @Test
    void shouldRejectTranslateQuestionWithoutDirectionOrWithWrongNumberOfAnswers() {
        assertThatThrownBy(() -> Question.translate(topic(), "x", null, null, "e", null, List.of("a")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.translate(topic(), "x", null, TranslationDirection.EN_RU, "e", null,
                List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.translate(topic(), "x", null, TranslationDirection.EN_RU, "e", null,
                List.of("a", "b", "c", "d", "e", "f"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.translate(topic(), "x", null, TranslationDirection.EN_RU, "e", null,
                List.of(" "))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.translate(topic(), "x", null, TranslationDirection.EN_RU, "e", null,
                List.of("a".repeat(Question.MAX_ANSWER_LENGTH + 1)))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldCreateListenQuestionWithAudioTextAndOptions() {
        Question question = Question.listen(topic(), "What is blocked?", "Что заблокировано?",
                "Yesterday I fixed the build.", 0, "Because.", "Потому что.",
                List.of(new QuestionOption("The build", "Сборка"), new QuestionOption("Nothing", "Ничего")));

        assertThat(question.getType()).isEqualTo(QuestionType.LISTEN);
        assertThat(question.getAudioText()).isEqualTo("Yesterday I fixed the build.");
        assertThat(question.getDirection()).isNull();
        assertThat(question.optionTexts(Lang.RU)).containsExactly("Сборка", "Ничего");
        assertThat(question.getCorrectIndex()).isZero();
    }

    @Test
    void shouldRejectListenQuestionWithoutAudioTextOrWithIndexOutsideOptions() {
        List<QuestionOption> options = List.of(new QuestionOption("a", null), new QuestionOption("b", null));
        assertThatThrownBy(() -> Question.listen(topic(), "q", null, " ", 0, "e", null, options))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.listen(topic(), "q", null, "text", 2, "e", null, options))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
