package com.itlingo.content;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * One tile of a {@link QuestionType#WORD_BANK} question, stored in {@code question_bank_words}. {@code correct}
 * is false for a decoy. Immutable value object; the flag never leaves the server.
 */
@Embeddable
public class BankWord {

    /** Maximum length of one tile. */
    static final int MAX_LENGTH = 100;

    @Column(name = "word", nullable = false, length = MAX_LENGTH)
    private String word;

    @Column(name = "correct", nullable = false)
    private boolean correct;

    protected BankWord() {
    }

    public BankWord(String word, boolean correct) {
        this.word = word;
        this.correct = correct;
    }

    public String getWord() { return word; }
    public boolean isCorrect() { return correct; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BankWord other)) {
            return false;
        }
        return correct == other.correct && Objects.equals(word, other.word);
    }

    @Override
    public int hashCode() {
        return Objects.hash(word, correct);
    }
}
