package com.itlingo.progress;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserStatsRepository extends JpaRepository<UserStats, String> {

    /**
     * Locks the user's row until the transaction ends, creating it with zero values if it is missing. One MySQL
     * upsert, so parallel first answers cannot both insert the row, and it does not fix the transaction's
     * snapshot: a plain read after it sees everything committed before the lock was granted. The persistence
     * context is cleared, so entities are loaded fresh after the lock.
     */
    @Modifying(clearAutomatically = true)
    @Query(nativeQuery = true, value = "insert into user_stats (user_id, xp, streak_days) values (:userId, 0, 0) "
            + "on duplicate key update user_id = user_id")
    void createOrLock(@Param("userId") String userId);
}
