package com.itlingo.content;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String prompt;

    @Column(name = "prompt_ru", columnDefinition = "TEXT")
    private String promptRu;

    @Column(name = "correct_index", nullable = false)
    private int correctIndex;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "explanation_ru", columnDefinition = "TEXT")
    private String explanationRu;

    // Same table, join column and order column as the former List<String> mapping, so existing rows
    // (question_id, position, option_text) stay valid; option_text_ru is added as a nullable column.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_options", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    private List<QuestionOption> options = new ArrayList<>();

    // ADR 0007. All three columns are nullable so rows created before them stay valid with ddl-auto update;
    // a null type means CHOICE (see getType()). The enums are stored as plain VARCHAR: by default Hibernate 6
    // creates a native MySQL ENUM column, which ddl-auto update never alters, so adding a type later would
    // make inserts fail.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "type", length = 16)
    private QuestionType type;

    /** TRANSLATE only. */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "direction", length = 8)
    private TranslationDirection direction;

    /** LISTEN only: the English passage the client reads aloud. */
    @Column(name = "audio_text", columnDefinition = "TEXT")
    private String audioText;

    // TRANSLATE only: accepted translations in a separate table. Lazy because only grading needs them;
    // they must never be sent to clients.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "question_answers", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    @Column(name = "text", nullable = false, length = MAX_ANSWER_LENGTH)
    private List<String> acceptedAnswers = new ArrayList<>();

    /** Maximum length of an accepted answer and of a learner's text answer. */
    public static final int MAX_ANSWER_LENGTH = 500;

    /** Maximum number of accepted answers of a TRANSLATE question. */
    static final int MAX_ACCEPTED_ANSWERS = 5;

    protected Question() {
    }

    public Question(Topic topic, String prompt, int correctIndex, String explanation, List<String> options) {
        this(topic, prompt, null, correctIndex, explanation, null,
                options.stream().map(text -> new QuestionOption(text, null)).toList());
    }

    public Question(Topic topic, String prompt, String promptRu, int correctIndex,
                    String explanation, String explanationRu, List<QuestionOption> options) {
        this.topic = topic;
        this.prompt = prompt;
        this.promptRu = promptRu;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
        this.explanationRu = explanationRu;
        this.options = new ArrayList<>(options);
        this.type = QuestionType.CHOICE;
    }

    /**
     * A LISTEN question: a choice question about {@code audioText} (ADR 0007).
     *
     * @throws IllegalArgumentException when audioText is blank or the correct index is outside the options
     */
    static Question listen(Topic topic, String prompt, String promptRu, String audioText, int correctIndex,
                           String explanation, String explanationRu, List<QuestionOption> options) {
        if (audioText == null || audioText.isBlank()) {
            throw new IllegalArgumentException("A LISTEN question needs an audio text");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("Correct index is outside the options");
        }
        Question q = new Question(topic, prompt, promptRu, correctIndex, explanation, explanationRu, options);
        q.type = QuestionType.LISTEN;
        q.audioText = audioText;
        return q;
    }

    /**
     * A TRANSLATE question (ADR 0007): {@code prompt} is the source sentence, there are no options and the
     * correct index is -1.
     *
     * @throws IllegalArgumentException when the direction is missing or there are not 1 to 5 non-blank
     *                                  accepted answers of at most {@link #MAX_ANSWER_LENGTH} characters
     */
    static Question translate(Topic topic, String prompt, String promptRu, TranslationDirection direction,
                              String explanation, String explanationRu, List<String> acceptedAnswers) {
        if (direction == null) {
            throw new IllegalArgumentException("A TRANSLATE question needs a direction");
        }
        if (acceptedAnswers.isEmpty() || acceptedAnswers.size() > MAX_ACCEPTED_ANSWERS) {
            throw new IllegalArgumentException("A TRANSLATE question needs 1 to " + MAX_ACCEPTED_ANSWERS
                    + " accepted answers");
        }
        for (String answer : acceptedAnswers) {
            if (answer == null || answer.isBlank() || answer.length() > MAX_ANSWER_LENGTH) {
                throw new IllegalArgumentException("Accepted answers must be non-blank and at most "
                        + MAX_ANSWER_LENGTH + " characters");
            }
        }
        Question q = new Question(topic, prompt, promptRu, -1, explanation, explanationRu, List.of());
        q.type = QuestionType.TRANSLATE;
        q.direction = direction;
        q.acceptedAnswers = new ArrayList<>(acceptedAnswers);
        return q;
    }

    public Long getId() { return id; }
    /** Lazy: use inside a transaction. */
    public Topic getTopic() { return topic; }
    public String getPrompt() { return prompt; }
    public String getPromptRu() { return promptRu; }
    public int getCorrectIndex() { return correctIndex; }
    public String getExplanation() { return explanation; }
    public String getExplanationRu() { return explanationRu; }
    public List<QuestionOption> getOptions() { return Collections.unmodifiableList(options); }
    /** Never null: rows from before ADR 0007 have a null column and are CHOICE questions. */
    public QuestionType getType() { return type == null ? QuestionType.CHOICE : type; }
    /** Null unless the type is TRANSLATE. */
    public TranslationDirection getDirection() { return getType() == QuestionType.TRANSLATE ? direction : null; }
    /** Null unless the type is LISTEN. */
    public String getAudioText() { return getType() == QuestionType.LISTEN ? audioText : null; }
    /** Lazy: use inside a transaction. Contains the correct answers, so it must never be sent to clients. */
    public List<String> getAcceptedAnswers() { return Collections.unmodifiableList(acceptedAnswers); }

    public String prompt(Lang lang) {
        return lang.pick(prompt, promptRu);
    }

    public String explanation(Lang lang) {
        return lang.pick(explanation, explanationRu);
    }

    /** Option texts in their stored order (the order defines the correct index in every language). */
    public List<String> optionTexts(Lang lang) {
        return options.stream().map(o -> o.text(lang)).toList();
    }

    /**
     * Sets the Russian fields that are still null; existing values and English text are never changed.
     * {@code optionTextsRu} must have the same size as the options; null entries are skipped.
     *
     * @return the number of fields that were filled
     */
    int fillMissingRussian(String newPromptRu, String newExplanationRu, List<String> optionTextsRu) {
        if (optionTextsRu.size() != options.size()) {
            throw new IllegalArgumentException("Option count mismatch");
        }
        int filled = 0;
        if (promptRu == null && newPromptRu != null) {
            promptRu = newPromptRu;
            filled++;
        }
        if (explanationRu == null && newExplanationRu != null) {
            explanationRu = newExplanationRu;
            filled++;
        }
        for (int i = 0; i < options.size(); i++) {
            QuestionOption current = options.get(i);
            String ru = optionTextsRu.get(i);
            if (current.getTextRu() == null && ru != null) {
                // Embeddables are value objects: replace the element so Hibernate sees the change.
                options.set(i, new QuestionOption(current.getText(), ru));
                filled++;
            }
        }
        return filled;
    }
}
