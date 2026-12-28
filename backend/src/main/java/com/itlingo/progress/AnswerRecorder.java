package com.itlingo.progress;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stores graded answers and applies the XP and streak rules, one answer of a user at a time (T52). A separate
 * bean, because {@code @Transactional} does not work on calls inside {@link ProgressService}.
 */
@Component
class AnswerRecorder {

    private final AttemptRepository attempts;
    private final UserStatsRepository stats;

    AnswerRecorder(AttemptRepository attempts, UserStatsRepository stats) {
        this.attempts = attempts;
        this.stats = stats;
    }

    /**
     * Must start its own transaction, so do not call it from another one: under REPEATABLE READ the first plain
     * read fixes the snapshot, and a read before the lock would hide an attempt that a parallel request has just
     * committed (double XP).
     */
    @Transactional
    public Recorded record(String userId, long questionId, int selectedIndex, boolean correct) {
        // Must stay the first statement: everything below runs serially per user.
        stats.createOrLock(userId);

        // XP is awarded only the first time a question is answered correctly.
        boolean firstCorrect = correct && !attempts.existsByUserIdAndQuestionIdAndCorrectTrue(userId, questionId);

        attempts.save(new Attempt(userId, questionId, selectedIndex, correct, LocalDateTime.now()));

        UserStats userStats = stats.findById(userId)
                .orElseThrow(() -> new IllegalStateException("user_stats row is missing after createOrLock"));
        int xpGained = firstCorrect ? ProgressService.XP_PER_CORRECT_ANSWER : 0;
        userStats.addXp(xpGained);
        userStats.recordActivity(LocalDate.now());
        stats.save(userStats);

        return new Recorded(xpGained, userStats.getXp(), userStats.getStreakDays());
    }

    /** XP gained by this answer, and the user's totals after it. */
    record Recorded(int xpGained, int totalXp, int streakDays) {
    }
}
