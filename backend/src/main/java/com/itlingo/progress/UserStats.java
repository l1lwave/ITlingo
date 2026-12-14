package com.itlingo.progress;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "user_stats")
public class UserStats {

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @Column(nullable = false)
    private int xp;

    @Column(name = "streak_days", nullable = false)
    private int streakDays;

    @Column(name = "last_active_date")
    private LocalDate lastActiveDate;

    protected UserStats() {
    }

    public UserStats(String userId) {
        this.userId = userId;
    }

    /** Updates the streak for activity on {@code today}. Several answers on one day count once. */
    void recordActivity(LocalDate today) {
        if (today.equals(lastActiveDate)) {
            return;
        }
        streakDays = today.minusDays(1).equals(lastActiveDate) ? streakDays + 1 : 1;
        lastActiveDate = today;
    }

    void addXp(int amount) {
        xp += amount;
    }

    public int getXp() { return xp; }
    public int getStreakDays() { return streakDays; }
}
