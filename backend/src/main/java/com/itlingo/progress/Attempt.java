package com.itlingo.progress;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "attempts")
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "question_id", nullable = false)
    private long questionId;

    @Column(name = "selected_index", nullable = false)
    private int selectedIndex;

    @Column(nullable = false)
    private boolean correct;

    @Column(name = "answered_at", nullable = false)
    private LocalDateTime answeredAt;

    protected Attempt() {
    }

    public Attempt(String userId, long questionId, int selectedIndex, boolean correct, LocalDateTime answeredAt) {
        this.userId = userId;
        this.questionId = questionId;
        this.selectedIndex = selectedIndex;
        this.correct = correct;
        this.answeredAt = answeredAt;
    }
}
