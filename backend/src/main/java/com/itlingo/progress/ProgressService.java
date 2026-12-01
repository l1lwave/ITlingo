package com.itlingo.progress;

import com.itlingo.content.ContentService;
import com.itlingo.content.ContentService.AnswerKey;
import com.itlingo.content.Lang;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProgressService {

    static final int XP_PER_CORRECT_ANSWER = 10;

    private final AttemptRepository attempts;
    private final UserStatsRepository stats;
    private final ContentService content;

    public ProgressService(AttemptRepository attempts, UserStatsRepository stats, ContentService content) {
        this.attempts = attempts;
        this.stats = stats;
        this.content = content;
    }

    @Transactional
    public AnswerResult submitAnswer(String userId, long questionId, int selectedIndex, Lang lang) {
        AnswerKey key = content.findAnswerKey(questionId, lang)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        if (selectedIndex < 0 || selectedIndex >= key.optionCount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected option is out of range");
        }

        boolean correct = selectedIndex == key.correctIndex();
        // XP is awarded only the first time a question is answered correctly.
        boolean firstCorrect = correct && !attempts.existsByUserIdAndQuestionIdAndCorrectTrue(userId, questionId);

        attempts.save(new Attempt(userId, questionId, selectedIndex, correct, LocalDateTime.now()));

        UserStats userStats = loadOrCreate(userId);
        if (firstCorrect) {
            userStats.addXp(XP_PER_CORRECT_ANSWER);
        }
        userStats.recordActivity(LocalDate.now());
        stats.save(userStats);

        return new AnswerResult(correct, key.correctIndex(), key.explanation(),
                firstCorrect ? XP_PER_CORRECT_ANSWER : 0, userStats.getXp(), userStats.getStreakDays());
    }

    @Transactional
    public StatsView getStats(String userId) {
        UserStats userStats = loadOrCreate(userId);
        return new StatsView(userStats.getXp(), userStats.getStreakDays());
    }

    /**
     * Per-topic progress for every topic, in the order of the topic list. {@code correct} counts the
     * distinct questions of the topic that the user has answered correctly at least once.
     */
    @Transactional(readOnly = true)
    public List<TopicProgressView> topicProgress(String userId) {
        Set<Long> correctIds = new HashSet<>(attempts.findCorrectlyAnsweredQuestionIds(userId));
        return content.questionIdsByTopic().entrySet().stream()
                .map(topic -> {
                    List<Long> questionIds = topic.getValue();
                    int correct = (int) questionIds.stream().filter(correctIds::contains).count();
                    return new TopicProgressView(topic.getKey(), questionIds.size(), correct);
                })
                .toList();
    }

    private UserStats loadOrCreate(String userId) {
        return stats.findById(userId).orElseGet(() -> stats.save(new UserStats(userId)));
    }

    public record AnswerResult(boolean correct, int correctIndex, String explanation,
                               int xpGained, int totalXp, int streakDays) {
    }

    public record StatsView(int xp, int streakDays) {
    }
}
