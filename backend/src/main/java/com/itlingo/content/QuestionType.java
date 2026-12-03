package com.itlingo.content;

/**
 * Exercise type of a question (ADR 0007). Stored as a string in {@code questions.type}; a null column
 * (rows created before ADR 0007) means {@link #CHOICE}.
 */
public enum QuestionType {
    /** Multiple choice: pick one option, graded by index. */
    CHOICE,
    /** Free-text translation of the prompt, graded against accepted answers (see {@link AnswerGrader}). */
    TRANSLATE,
    /** Multiple choice about an English passage ({@code audioText}) that the client reads aloud. */
    LISTEN
}
