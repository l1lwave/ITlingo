package com.itlingo.content;

/**
 * Exercise type of a question (ADR 0007, ADR 0008). Stored as a string in {@code questions.type}; a null
 * column (rows created before ADR 0007) means {@link #CHOICE}.
 */
public enum QuestionType {
    /** Multiple choice: pick one option, graded by index. */
    CHOICE,
    /** Free-text translation of the prompt, graded against accepted answers (see {@link AnswerGrader}). */
    TRANSLATE,
    /** Multiple choice about an English passage ({@code audioText}) that the client reads aloud. */
    LISTEN,
    /**
     * Translation of the prompt built from shuffled word tiles (correct words plus 1–2 decoys). The client
     * joins the chosen tiles with spaces and sends them as text; graded like {@link #TRANSLATE} (ADR 0008).
     */
    WORD_BANK,
    /**
     * The client reads {@code audioText} aloud and the learner types what was heard; graded like
     * {@link #TRANSLATE} against the accepted answers (ADR 0008).
     */
    TRANSCRIBE,
    /** Pairs of left and right items, sent shuffled; the answer is a list of index pairs (ADR 0008). */
    MATCH;

    /** True for types answered with an option index (CHOICE, LISTEN). */
    public boolean isOptionAnswer() {
        return this == CHOICE || this == LISTEN;
    }

    /** True for types answered with a text and graded by {@link AnswerGrader}. */
    public boolean isTextAnswer() {
        return this == TRANSLATE || this == WORD_BANK || this == TRANSCRIBE;
    }
}
