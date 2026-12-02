package com.itlingo.content;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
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
