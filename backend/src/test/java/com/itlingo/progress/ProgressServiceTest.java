package com.itlingo.progress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.content.ContentService;
import com.itlingo.content.ContentService.AnswerKey;
import com.itlingo.content.Lang;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    private static final String USER = "user-1";

    @Mock
    private AttemptRepository attempts;

    @Mock
    private UserStatsRepository stats;

    @Mock
    private ContentService content;

    private ProgressService service;

    // A new service per test; no state is shared between tests.
    @BeforeEach
    void setUp() {
        service = new ProgressService(attempts, stats, content);
    }

    @Test
    void shouldAwardXpWhenQuestionIsAnsweredCorrectlyForTheFirstTime() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 1L)).thenReturn(false);
        when(stats.findById(USER)).thenReturn(Optional.empty());
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));

        ProgressService.AnswerResult result = service.submitAnswer(USER, 1L, 2, Lang.EN);

        // New user: streak starts at 1 and XP is the per-question award.
        assertThat(result).isEqualTo(new ProgressService.AnswerResult(true, 2, "Because C.",
                ProgressService.XP_PER_CORRECT_ANSWER, ProgressService.XP_PER_CORRECT_ANSWER, 1));
        verify(attempts).save(any(Attempt.class));
    }

    @Test
    void shouldNotAwardXpWhenQuestionWasAlreadyAnsweredCorrectly() {
        UserStats existing = new UserStats(USER);
        existing.addXp(10);
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 1L)).thenReturn(true);
        when(stats.findById(USER)).thenReturn(Optional.of(existing));
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));

        ProgressService.AnswerResult result = service.submitAnswer(USER, 1L, 2, Lang.EN);

        assertThat(result.correct()).isTrue();
        assertThat(result.xpGained()).isZero();
        assertThat(result.totalXp()).isEqualTo(10);
    }

    @Test
    void shouldNotAwardXpAndNotCheckHistoryWhenAnswerIsWrong() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));
        when(stats.findById(USER)).thenReturn(Optional.empty());
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));

        ProgressService.AnswerResult result = service.submitAnswer(USER, 1L, 0, Lang.EN);

        assertThat(result.correct()).isFalse();
        assertThat(result.correctIndex()).isEqualTo(2);
        assertThat(result.explanation()).isEqualTo("Because C.");
        assertThat(result.xpGained()).isZero();
        assertThat(result.totalXp()).isZero();
        verify(attempts, never()).existsByUserIdAndQuestionIdAndCorrectTrue(anyString(), anyLong());
    }

    @Test
    void shouldRejectNegativeSelectedIndexWithBadRequestAndSaveNothing() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));

        assertThatThrownBy(() -> service.submitAnswer(USER, 1L, -1, Lang.EN))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(attempts, never()).save(any(Attempt.class));
        verify(stats, never()).save(any(UserStats.class));
    }

    @Test
    void shouldRejectSelectedIndexEqualToOptionCountWithBadRequestAndSaveNothing() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));

        assertThatThrownBy(() -> service.submitAnswer(USER, 1L, 4, Lang.EN))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(attempts, never()).save(any(Attempt.class));
    }

    @Test
    void shouldReturnNotFoundWhenQuestionDoesNotExist() {
        when(content.findAnswerKey(99L, Lang.EN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.submitAnswer(USER, 99L, 0, Lang.EN))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        verify(attempts, never()).save(any(Attempt.class));
    }

    @Test
    void shouldPassRussianLangToContentAndReturnRussianExplanation() {
        when(content.findAnswerKey(1L, Lang.RU)).thenReturn(Optional.of(new AnswerKey(2, "Потому что C.", 4)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 1L)).thenReturn(false);
        when(stats.findById(USER)).thenReturn(Optional.empty());
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));

        ProgressService.AnswerResult result = service.submitAnswer(USER, 1L, 2, Lang.RU);

        assertThat(result.explanation()).isEqualTo("Потому что C.");
        verify(content).findAnswerKey(1L, Lang.RU);
    }

    @Test
    void shouldCreateStatsRowWhenUserHasNoStatsYet() {
        when(stats.findById(USER)).thenReturn(Optional.empty());
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));

        ProgressService.StatsView view = service.getStats(USER);

        assertThat(view).isEqualTo(new ProgressService.StatsView(0, 0));
        verify(stats).save(any(UserStats.class));
    }

    @Test
    void shouldReturnStoredXpAndStreakForExistingUserWithoutCreatingStats() {
        UserStats existing = new UserStats(USER);
        existing.addXp(30);
        existing.recordActivity(LocalDate.of(2026, 12, 1));
        when(stats.findById(USER)).thenReturn(Optional.of(existing));

        ProgressService.StatsView view = service.getStats(USER);

        assertThat(view).isEqualTo(new ProgressService.StatsView(30, 1));
        verify(stats, never()).save(any(UserStats.class));
    }
}
