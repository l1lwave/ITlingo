package com.itlingo.content;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * One pair of a {@link QuestionType#MATCH} question, stored in {@code question_pairs}. The pairing itself is
 * the answer, so it never leaves the server. Immutable value object.
 */
@Embeddable
public class QuestionPair {

    /** Maximum length of one side of a pair. */
    static final int MAX_LENGTH = 200;

    // left_text / right_text instead of left / right: LEFT and RIGHT are reserved words in MySQL.
    @Column(name = "left_text", nullable = false, length = MAX_LENGTH)
    private String left;

    @Column(name = "right_text", nullable = false, length = MAX_LENGTH)
    private String right;

    protected QuestionPair() {
    }

    public QuestionPair(String left, String right) {
        this.left = left;
        this.right = right;
    }

    public String getLeft() { return left; }
    public String getRight() { return right; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof QuestionPair other)) {
            return false;
        }
        return Objects.equals(left, other.left) && Objects.equals(right, other.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right);
    }
}
