package com.itlingo.progress;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    boolean existsByUserIdAndQuestionIdAndCorrectTrue(String userId, long questionId);
}
