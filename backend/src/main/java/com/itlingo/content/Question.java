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

    @Column(name = "correct_index", nullable = false)
    private int correctIndex;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_options", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    @Column(name = "option_text", nullable = false, length = 500)
    private List<String> options = new ArrayList<>();

    protected Question() {
    }

    public Question(Topic topic, String prompt, int correctIndex, String explanation, List<String> options) {
        this.topic = topic;
        this.prompt = prompt;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
        this.options = new ArrayList<>(options);
    }

    public Long getId() { return id; }
    public String getPrompt() { return prompt; }
    public int getCorrectIndex() { return correctIndex; }
    public String getExplanation() { return explanation; }
    public List<String> getOptions() { return options; }
}
