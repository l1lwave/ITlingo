package com.itlingo.progress;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    boolean existsByUserIdAndQuestionIdAndCorrectTrue(String userId, long questionId);

    @Query("select distinct a.questionId from Attempt a where a.userId = :userId and a.correct = true")
    List<Long> findCorrectlyAnsweredQuestionIds(@Param("userId") String userId);

    /**
     * Every attempt of the user as a small projection, in one query. ProgressService reduces it to the
     * latest attempt per question; a user's history is small (one row per answer), so this is cheaper to
     * keep correct and testable than a correlated "latest per group" subquery.
     */
    @Query("select new com.itlingo.progress.AttemptOutcome(a.id, a.questionId, a.correct, a.answeredAt) "
            + "from Attempt a where a.userId = :userId")
    List<AttemptOutcome> findOutcomesByUserId(@Param("userId") String userId);
}
