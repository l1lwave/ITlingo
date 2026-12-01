package com.itlingo.progress;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    boolean existsByUserIdAndQuestionIdAndCorrectTrue(String userId, long questionId);

    @Query("select distinct a.questionId from Attempt a where a.userId = :userId and a.correct = true")
    List<Long> findCorrectlyAnsweredQuestionIds(@Param("userId") String userId);
}
