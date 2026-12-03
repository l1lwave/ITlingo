package com.itlingo.progress;

import com.itlingo.content.ContentService;
import com.itlingo.content.ContentService.AnswerKey;
import com.itlingo.content.ContentService.TextGrade;
import com.itlingo.content.ContentService.TopicQuestionView;
import com.itlingo.content.Lang;
import com.itlingo.content.Question;
import com.itlingo.content.QuestionType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProgressService {

    static final int XP_PER_CORRECT_ANSWER = 10;

    /** Selected and correct index of a TRANSLATE answer, which has no options. */
    static final int NO_OPTION = -1;

    /** Maximum number of questions returned by {@link #mistakes} (ADR 0006). */
    static final int MISTAKES_LIMIT = 20;

    /** Chronological order of attempts: answered_at, ties broken by the higher (later inserted) id. */
    static final Comparator<AttemptOutcome> CHRONOLOGICAL = Comparator
            .comparing(AttemptOutcome::answeredAt)
            .thenComparing(AttemptOutcome::id);

    private final AttemptRepository attempts;
    private final UserStatsRepository stats;
    private final ContentService content;

    public ProgressService(AttemptRepository attempts, UserStatsRepository stats, ContentService content) {
        this.attempts = attempts;
        this.stats = stats;
        this.content = content;
    }

    /**
     * Grades an option answer to a CHOICE or LISTEN question.
     *
     * @throws ResponseStatusException 404 for an unknown question; 400 for a TRANSLATE question (it needs
     *                                 a text) or an index outside the options
     */
    @Transactional
    public AnswerResult submitAnswer(String userId, long questionId, int selectedIndex, Lang lang) {
        AnswerKey key = content.findAnswerKey(questionId, lang)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        if (key.type() == QuestionType.TRANSLATE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This question needs a text answer");
        }
        if (selectedIndex < 0 || selectedIndex >= key.optionCount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected option is out of range");
        }

        boolean correct = selectedIndex == key.correctIndex();
        return record(userId, questionId, selectedIndex, correct, key.correctIndex(), key.explanation(),
                null, null, false);
    }

    /**
     * Grades a text answer to a TRANSLATE question (ADR 0007). The text itself is not stored; the attempt
     * is recorded with selected index -1 so progress and mistakes (ADR 0006) work as for choice questions.
     *
     * @throws ResponseStatusException 404 for an unknown question; 400 for a CHOICE or LISTEN question (it
     *                                 needs an option index) or a blank text or one longer than
     *                                 {@link Question#MAX_ANSWER_LENGTH}
     */
    @Transactional
    public AnswerResult submitTextAnswer(String userId, long questionId, String text, Lang lang) {
        // Re-checked here although the controller validates it too: the service never trusts its caller.
        if (text == null || text.isBlank() || text.length() > Question.MAX_ANSWER_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Text must be 1 to " + Question.MAX_ANSWER_LENGTH + " characters");
        }
        AnswerKey key = content.findAnswerKey(questionId, lang)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
        if (key.type() != QuestionType.TRANSLATE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This question needs an option index");
        }
        TextGrade grade = content.gradeText(questionId, text)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));

        return record(userId, questionId, NO_OPTION, grade.passed(), NO_OPTION, key.explanation(),
                grade.score(), grade.expected(), grade.articleOnly());
    }

    /** Saves the attempt, applies the XP and streak rules (same for every question type) and builds the result. */
    private AnswerResult record(String userId, long questionId, int selectedIndex, boolean correct,
                                int correctIndex, String explanation, Integer score, String expected,
                                boolean articleOnly) {
        // XP is awarded only the first time a question is answered correctly.
        boolean firstCorrect = correct && !attempts.existsByUserIdAndQuestionIdAndCorrectTrue(userId, questionId);

        attempts.save(new Attempt(userId, questionId, selectedIndex, correct, LocalDateTime.now()));

        UserStats userStats = loadOrCreate(userId);
        if (firstCorrect) {
            userStats.addXp(XP_PER_CORRECT_ANSWER);
        }
        userStats.recordActivity(LocalDate.now());
        stats.save(userStats);

        return new AnswerResult(correct, correctIndex, explanation,
                firstCorrect ? XP_PER_CORRECT_ANSWER : 0, userStats.getXp(), userStats.getStreakDays(),
                score, expected, articleOnly);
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

    /**
     * The user's mistakes (ADR 0006): questions whose latest attempt by this user is wrong, so answering one
     * correctly anywhere removes it. Scope is the topics of {@code courseSlug}'s path (the same set as
     * {@code /api/topics?course=}), or every topic when it is null. Oldest latest-wrong attempt first, at most
     * {@link #MISTAKES_LIMIT}. The views never contain the correct answer.
     *
     * @throws ResponseStatusException 404 when no course has this slug
     */
    @Transactional(readOnly = true)
    public List<TopicQuestionView> mistakes(String userId, Lang lang, String courseSlug) {
        Set<Long> scope = new HashSet<>(content.questionIdsInScope(courseSlug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found")));

        Map<Long, AttemptOutcome> latestByQuestion = new HashMap<>();
        for (AttemptOutcome attempt : attempts.findOutcomesByUserId(userId)) {
            latestByQuestion.merge(attempt.questionId(), attempt,
                    (a, b) -> CHRONOLOGICAL.compare(a, b) >= 0 ? a : b);
        }

        List<Long> questionIds = latestByQuestion.values().stream()
                .filter(attempt -> !attempt.correct())
                .filter(attempt -> scope.contains(attempt.questionId()))
                .sorted(CHRONOLOGICAL)
                .limit(MISTAKES_LIMIT)
                .map(AttemptOutcome::questionId)
                .toList();
        return content.listQuestionsWithTopic(questionIds, lang);
    }

    private UserStats loadOrCreate(String userId) {
        return stats.findById(userId).orElseGet(() -> stats.save(new UserStats(userId)));
    }

    /**
     * {@code correctIndex} is -1 for TRANSLATE. {@code score} (0..100) and {@code expected} (the closest
     * accepted answer) are set only for TRANSLATE and are null otherwise. {@code articleOnly} is true only
     * for a TRANSLATE answer that differs from {@code expected} in nothing but articles (E4).
     */
    public record AnswerResult(boolean correct, int correctIndex, String explanation,
                               int xpGained, int totalXp, int streakDays, Integer score, String expected,
                               boolean articleOnly) {

        /** Result of a CHOICE or LISTEN answer. */
        public AnswerResult(boolean correct, int correctIndex, String explanation,
                            int xpGained, int totalXp, int streakDays) {
            this(correct, correctIndex, explanation, xpGained, totalXp, streakDays, null, null, false);
        }
    }

    public record StatsView(int xp, int streakDays) {
    }
}
