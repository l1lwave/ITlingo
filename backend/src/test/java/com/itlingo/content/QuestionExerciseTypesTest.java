package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

// Factories and getters of the ADR 0008 types; no database needed.
class QuestionExerciseTypesTest {

    private static final Topic TOPIC = new Topic("english", "English", "Words");

    private static Question wordBank(List<String> decoys, String... accepted) {
        return Question.wordBank(TOPIC, "Я исправил баг.", TranslationDirection.RU_EN, "Past simple.",
                "Прошедшее время.", List.of(accepted), decoys);
    }

    private static List<QuestionPair> pairs(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> new QuestionPair("left" + i, "right" + i))
                .toList();
    }

    // --- WORD_BANK ---

    @Test
    void shouldBuildTheBankFromTheFirstAcceptedAnswerAndTheDecoys() {
        Question q = wordBank(List.of("fix", "bugs"), "I fixed the bug.", "I fixed a bug.");

        assertThat(q.getType()).isEqualTo(QuestionType.WORD_BANK);
        assertThat(q.getDirection()).isEqualTo(TranslationDirection.RU_EN);
        assertThat(q.getCorrectIndex()).isEqualTo(-1);
        assertThat(q.getOptions()).isEmpty();
        assertThat(q.getAudioText()).isNull();
        assertThat(q.getPairs()).isEmpty();
        assertThat(q.getAcceptedAnswers()).containsExactly("I fixed the bug.", "I fixed a bug.");
        assertThat(q.getBankWords()).containsExactly(new BankWord("I", true), new BankWord("fixed", true),
                new BankWord("the", true), new BankWord("bug", true), new BankWord("fix", false),
                new BankWord("bugs", false));
    }

    @Test
    void shouldStripEdgePunctuationButKeepApostrophesAndInnerDots() {
        assertThat(Question.tiles("  \"Don't\" deploy Node.js, please!  "))
                .containsExactly("Don't", "deploy", "Node.js", "please");
        assertThat(Question.tiles("Wait — what?")).containsExactly("Wait", "what");
    }

    @Test
    void shouldRejectAWordBankWithoutDecoysOrWithTooMany() {
        assertThatThrownBy(() -> wordBank(List.of(), "I fixed the bug."))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wordBank(List.of("a1", "b1", "c1"), "I fixed the bug."))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectADecoyThatIsACorrectWordOrNotOneWord() {
        assertThatThrownBy(() -> wordBank(List.of("Bug"), "I fixed the bug."))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wordBank(List.of("two words"), "I fixed the bug."))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wordBank(List.of(" "), "I fixed the bug."))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectAWordBankWithoutDirectionOrAnswers() {
        assertThatThrownBy(() -> Question.wordBank(TOPIC, "x", null, "e", "е", List.of("a"), List.of("b")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wordBank(List.of("x")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wordBank(List.of("x"), "?!"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // --- TRANSCRIBE ---

    @Test
    void shouldBuildATranscribeQuestionWithAudioTextAndAcceptedAnswers() {
        Question q = Question.transcribe(TOPIC, "Type what you hear", "Напишите, что услышали",
                "The build is green.", "Green means passing.", "Зелёный — значит, проходит.",
                List.of("The build is green.", "The build's green."));

        assertThat(q.getType()).isEqualTo(QuestionType.TRANSCRIBE);
        assertThat(q.getAudioText()).isEqualTo("The build is green.");
        assertThat(q.getAcceptedAnswers()).containsExactly("The build is green.", "The build's green.");
        assertThat(q.getDirection()).isNull();
        assertThat(q.getBankWords()).isEmpty();
        assertThat(q.getCorrectIndex()).isEqualTo(-1);
    }

    @Test
    void shouldRejectATranscribeQuestionWithoutAudioTextOrAnswers() {
        assertThatThrownBy(() -> Question.transcribe(TOPIC, "p", "п", " ", "e", "е", List.of("a")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.transcribe(TOPIC, "p", "п", "a", "e", "е", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // --- MATCH ---

    @Test
    void shouldBuildAMatchQuestionWithItsPairs() {
        Question q = Question.match(TOPIC, "Match the pairs", "Сопоставьте пары", "e", "е", pairs(3));

        assertThat(q.getType()).isEqualTo(QuestionType.MATCH);
        assertThat(q.getPairs()).isEqualTo(pairs(3));
        assertThat(q.getCorrectIndex()).isEqualTo(-1);
        assertThat(q.getOptions()).isEmpty();
        assertThat(q.getAcceptedAnswers()).isEmpty();
        assertThat(q.getAudioText()).isNull();
    }

    @Test
    void shouldRejectAMatchQuestionWithTooFewOrTooManyPairs() {
        assertThatThrownBy(() -> Question.match(TOPIC, "p", "п", "e", "е", pairs(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.match(TOPIC, "p", "п", "e", "е", pairs(Question.MAX_PAIRS + 1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(Question.match(TOPIC, "p", "п", "e", "е", pairs(Question.MAX_PAIRS)).getPairs())
                .hasSize(Question.MAX_PAIRS);
    }

    @Test
    void shouldRejectAMatchQuestionWithDuplicateOrBlankSides() {
        assertThatThrownBy(() -> Question.match(TOPIC, "p", "п", "e", "е",
                List.of(new QuestionPair("a", "1"), new QuestionPair("a", "2"))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.match(TOPIC, "p", "п", "e", "е",
                List.of(new QuestionPair("a", "1"), new QuestionPair("b", "1"))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Question.match(TOPIC, "p", "п", "e", "е",
                List.of(new QuestionPair("a", "1"), new QuestionPair("b", " "))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldReturnNoBankAndNoPairsForOlderTypes() {
        Question choice = new Question(TOPIC, "Q?", 0, "E.", List.of("a", "b"));

        assertThat(choice.getBankWords()).isEmpty();
        assertThat(choice.getPairs()).isEmpty();
        assertThat(choice.getType().isOptionAnswer()).isTrue();
        assertThat(QuestionType.WORD_BANK.isTextAnswer()).isTrue();
        assertThat(QuestionType.TRANSCRIBE.isTextAnswer()).isTrue();
        assertThat(QuestionType.MATCH.isTextAnswer()).isFalse();
        assertThat(QuestionType.MATCH.isOptionAnswer()).isFalse();
    }
}
