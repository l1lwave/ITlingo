package com.itlingo.progress;

import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.itlingo.content.ContentService;
import com.itlingo.content.ContentService.AnswerKey;
import com.itlingo.content.Lang;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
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
        service = new ProgressService(attempts, stats, content, new AnswerRecorder(attempts, stats));
    }

    @Test
    void shouldAwardXpWhenQuestionIsAnsweredCorrectlyForTheFirstTime() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 1L)).thenReturn(false);
        when(stats.findById(USER)).thenReturn(Optional.of(new UserStats(USER)));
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
        when(stats.findById(USER)).thenReturn(Optional.of(new UserStats(USER)));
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
        when(stats.findById(USER)).thenReturn(Optional.of(new UserStats(USER)));
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));

        ProgressService.AnswerResult result = service.submitAnswer(USER, 1L, 2, Lang.RU);

        assertThat(result.explanation()).isEqualTo("Потому что C.");
        verify(content).findAnswerKey(1L, Lang.RU);
    }

    @Test
    void shouldReturnZeroStatsWithoutWritingWhenUserHasNoStatsYet() {
        when(stats.findById(USER)).thenReturn(Optional.empty());

        assertThat(service.getStats(USER)).isEqualTo(new ProgressService.StatsView(0, 0));
        verify(stats, never()).createOrLock(anyString());
        verify(stats, never()).save(any(UserStats.class));
    }

    @Test
    void shouldNotTouchStatsWhenAnswerIsRejected() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));
        when(content.findAnswerKey(99L, Lang.EN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.submitAnswer(USER, 1L, 4, Lang.EN)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.submitAnswer(USER, 99L, 0, Lang.EN)).isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(stats, attempts);
    }

    @Test
    void shouldGradeOutsideTheLockingTransaction() {
        // A transaction on a submit method would make the question the first read, before the lock (double XP).
        assertThat(ProgressService.class.isAnnotationPresent(Transactional.class)).isFalse();
        assertThat(Arrays.stream(ProgressService.class.getDeclaredMethods())
                .filter(m -> m.getName().startsWith("submit")))
                .hasSize(3)
                .noneMatch(m -> m.isAnnotationPresent(Transactional.class));
    }

    @Test
    void shouldReturnZeroProgressForEveryTopicWhenUserHasNoAttempts() {
        when(content.questionIdsByTopic()).thenReturn(topics(Map.entry("java", List.of(1L, 2L)),
                Map.entry("git", List.of(3L))));
        when(attempts.findCorrectlyAnsweredQuestionIds(USER)).thenReturn(List.of());

        List<TopicProgressView> result = service.topicProgress(USER);

        assertThat(result).containsExactly(new TopicProgressView("java", 2, 0), new TopicProgressView("git", 1, 0));
    }

    @Test
    void shouldCountOnlyCorrectlyAnsweredQuestionsOfTheTopicForPartialProgress() {
        when(content.questionIdsByTopic()).thenReturn(topics(Map.entry("java", List.of(1L, 2L, 3L))));
        when(attempts.findCorrectlyAnsweredQuestionIds(USER)).thenReturn(List.of(1L));

        assertThat(service.topicProgress(USER)).containsExactly(new TopicProgressView("java", 3, 1));
    }

    @Test
    void shouldReturnFullCorrectCountWhenEveryQuestionOfTopicIsAnsweredCorrectly() {
        when(content.questionIdsByTopic()).thenReturn(topics(Map.entry("java", List.of(1L, 2L))));
        when(attempts.findCorrectlyAnsweredQuestionIds(USER)).thenReturn(List.of(2L, 1L));

        assertThat(service.topicProgress(USER)).containsExactly(new TopicProgressView("java", 2, 2));
    }

    @Test
    void shouldReturnZeroTotalAndZeroCorrectForTopicWithoutQuestions() {
        when(content.questionIdsByTopic()).thenReturn(topics(Map.entry("git", List.of())));
        when(attempts.findCorrectlyAnsweredQuestionIds(USER)).thenReturn(List.of(5L));

        assertThat(service.topicProgress(USER)).containsExactly(new TopicProgressView("git", 0, 0));
    }

    @Test
    void shouldNotCountCorrectAnswerToQuestionOfAnotherTopic() {
        when(content.questionIdsByTopic()).thenReturn(topics(Map.entry("java", List.of(1L, 2L)),
                Map.entry("git", List.of(3L))));
        when(attempts.findCorrectlyAnsweredQuestionIds(USER)).thenReturn(List.of(3L));

        assertThat(service.topicProgress(USER)).containsExactly(
                new TopicProgressView("java", 2, 0),
                new TopicProgressView("git", 1, 1));
    }

    @SafeVarargs
    private static LinkedHashMap<String, List<Long>> topics(Map.Entry<String, List<Long>>... entries) {
        LinkedHashMap<String, List<Long>> map = new LinkedHashMap<>();
        for (Map.Entry<String, List<Long>> entry : entries) {
            map.put(entry.getKey(), entry.getValue());
        }
        return map;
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

    // --- mistakes (ADR 0006) ---

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 1, 10, 0);

    private static AttemptOutcome attempt(long id, long questionId, boolean correct, LocalDateTime at) {
        return new AttemptOutcome(id, questionId, correct, at);
    }

    /** Returns the ids that mistakes() asked ContentService to render, in order. */
    @SuppressWarnings("unchecked")
    private List<Long> requestedIds() {
        org.mockito.ArgumentCaptor<java.util.Collection<Long>> captor =
                org.mockito.ArgumentCaptor.forClass(java.util.Collection.class);
        verify(content).listQuestionsWithTopic(captor.capture(), org.mockito.ArgumentMatchers.eq(Lang.EN));
        return List.copyOf(captor.getValue());
    }

    @Test
    void shouldNotCountAQuestionAnsweredWrongThenRightAsAMistake() {
        when(content.questionIdsInScope(null)).thenReturn(Optional.of(List.of(1L)));
        when(attempts.findOutcomesByUserId(USER)).thenReturn(List.of(
                attempt(2, 1, true, T0.plusMinutes(1)),
                attempt(1, 1, false, T0)));

        service.mistakes(USER, Lang.EN, null);

        assertThat(requestedIds()).isEmpty();
    }

    @Test
    void shouldCountAQuestionAnsweredRightThenWrongAsAMistake() {
        when(content.questionIdsInScope(null)).thenReturn(Optional.of(List.of(1L)));
        when(attempts.findOutcomesByUserId(USER)).thenReturn(List.of(
                attempt(1, 1, true, T0),
                attempt(2, 1, false, T0.plusMinutes(1))));

        service.mistakes(USER, Lang.EN, null);

        assertThat(requestedIds()).containsExactly(1L);
    }

    @Test
    void shouldLetTheHigherAttemptIdWinWhenAnsweredAtIsEqual() {
        when(content.questionIdsInScope(null)).thenReturn(Optional.of(List.of(1L, 2L)));
        when(attempts.findOutcomesByUserId(USER)).thenReturn(List.of(
                attempt(11, 1, false, T0), attempt(10, 1, true, T0),   // latest wrong -> mistake
                attempt(20, 2, false, T0), attempt(21, 2, true, T0))); // latest right -> not a mistake

        service.mistakes(USER, Lang.EN, null);

        assertThat(requestedIds()).containsExactly(1L);
    }

    @Test
    void shouldOnlyReturnMistakesInTheCourseScope() {
        when(content.questionIdsInScope("java")).thenReturn(Optional.of(List.of(1L)));
        when(attempts.findOutcomesByUserId(USER)).thenReturn(List.of(
                attempt(1, 1, false, T0),
                attempt(2, 2, false, T0.plusMinutes(1))));

        service.mistakes(USER, Lang.EN, "java");

        assertThat(requestedIds()).containsExactly(1L);
    }

    @Test
    void shouldReturnOldestMistakesFirstAndAtMostTwenty() {
        List<Long> scope = new java.util.ArrayList<>();
        List<AttemptOutcome> history = new java.util.ArrayList<>();
        for (long q = 1; q <= 25; q++) {
            scope.add(q);
            // Question 25 was got wrong first, question 1 last.
            history.add(attempt(q, q, false, T0.minusMinutes(q)));
        }
        when(content.questionIdsInScope(null)).thenReturn(Optional.of(scope));
        when(attempts.findOutcomesByUserId(USER)).thenReturn(history);

        service.mistakes(USER, Lang.EN, null);

        List<Long> ids = requestedIds();
        assertThat(ids).hasSize(ProgressService.MISTAKES_LIMIT);
        assertThat(ids.get(0)).isEqualTo(25L);
        assertThat(ids.get(19)).isEqualTo(6L);
    }

    @Test
    void shouldReturnTheViewsFromContentServiceForMistakes() {
        ContentService.TopicQuestionView view =
                new ContentService.TopicQuestionView(1L, "Which keyword?", List.of("a", "b"), "java");
        when(content.questionIdsInScope(null)).thenReturn(Optional.of(List.of(1L)));
        when(attempts.findOutcomesByUserId(USER)).thenReturn(List.of(attempt(1, 1, false, T0)));
        when(content.listQuestionsWithTopic(List.of(1L), Lang.RU)).thenReturn(List.of(view));

        assertThat(service.mistakes(USER, Lang.RU, null)).containsExactly(view);
    }

    @Test
    void shouldThrow404ForMistakesOfAnUnknownCourse() {
        when(content.questionIdsInScope("cobol")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.mistakes(USER, Lang.EN, "cobol"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        verify(attempts, never()).findOutcomesByUserId(anyString());
    }

    // --- exercise types (ADR 0007) ---

    private static final AnswerKey TRANSLATE_KEY =
            new AnswerKey(-1, "Past simple.", 0, com.itlingo.content.QuestionType.TRANSLATE);

    private void givenStatsAreSaved() {
        when(stats.findById(USER)).thenReturn(Optional.of(new UserStats(USER)));
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void shouldAwardXpAndReturnScoreAndExpectedWhenTranslationPasses() {
        when(content.findAnswerKey(5L, Lang.EN)).thenReturn(Optional.of(TRANSLATE_KEY));
        when(content.gradeText(5L, "I fixed a bug"))
                .thenReturn(Optional.of(new ContentService.TextGrade(100, true, "I fixed a bug.", false)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 5L)).thenReturn(false);
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitTextAnswer(USER, 5L, "I fixed a bug", Lang.EN);

        assertThat(result).isEqualTo(new ProgressService.AnswerResult(true, -1, "Past simple.",
                ProgressService.XP_PER_CORRECT_ANSWER, ProgressService.XP_PER_CORRECT_ANSWER, 1,
                100, "I fixed a bug.", false));
        org.mockito.ArgumentCaptor<Attempt> attempt = org.mockito.ArgumentCaptor.forClass(Attempt.class);
        verify(attempts).save(attempt.capture());
        assertThat(org.springframework.test.util.ReflectionTestUtils.getField(attempt.getValue(), "selectedIndex"))
                .isEqualTo(-1);
        assertThat(org.springframework.test.util.ReflectionTestUtils.getField(attempt.getValue(), "correct"))
                .isEqualTo(true);
    }

    @Test
    void shouldPassArticleOnlyFlagFromTheGradeToTheResult() {
        when(content.findAnswerKey(5L, Lang.EN)).thenReturn(Optional.of(TRANSLATE_KEY));
        when(content.gradeText(5L, "I fixed bug"))
                .thenReturn(Optional.of(new ContentService.TextGrade(92, true, "I fixed a bug.", true)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 5L)).thenReturn(false);
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitTextAnswer(USER, 5L, "I fixed bug", Lang.EN);

        assertThat(result).isEqualTo(new ProgressService.AnswerResult(true, -1, "Past simple.",
                ProgressService.XP_PER_CORRECT_ANSWER, ProgressService.XP_PER_CORRECT_ANSWER, 1,
                92, "I fixed a bug.", true));
    }

    @Test
    void shouldRecordWrongAttemptAndKeepStreakWhenTranslationFails() {
        when(content.findAnswerKey(5L, Lang.RU)).thenReturn(Optional.of(TRANSLATE_KEY));
        when(content.gradeText(5L, "bug"))
                .thenReturn(Optional.of(new ContentService.TextGrade(25, false, "I fixed a bug.", false)));
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitTextAnswer(USER, 5L, "bug", Lang.RU);

        assertThat(result.correct()).isFalse();
        assertThat(result.correctIndex()).isEqualTo(-1);
        assertThat(result.score()).isEqualTo(25);
        assertThat(result.expected()).isEqualTo("I fixed a bug.");
        assertThat(result.xpGained()).isZero();
        // Activity counts for the streak whether or not the answer is right, as for choice questions.
        assertThat(result.streakDays()).isEqualTo(1);
        org.mockito.ArgumentCaptor<Attempt> attempt = org.mockito.ArgumentCaptor.forClass(Attempt.class);
        verify(attempts).save(attempt.capture());
        assertThat(org.springframework.test.util.ReflectionTestUtils.getField(attempt.getValue(), "correct"))
                .isEqualTo(false);
        verify(attempts, never()).existsByUserIdAndQuestionIdAndCorrectTrue(anyString(), anyLong());
    }

    @Test
    void shouldRejectBlankOrTooLongTextWithBadRequestAndTouchNothing() {
        for (String text : new String[] {null, "", "   ", "a".repeat(501)}) {
            assertThatThrownBy(() -> service.submitTextAnswer(USER, 5L, text, Lang.EN))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        }
        verify(content, never()).findAnswerKey(anyLong(), any());
        verify(attempts, never()).save(any(Attempt.class));
    }

    @Test
    void shouldAcceptTextOfExactly500Characters() {
        String text = "a".repeat(500);
        when(content.findAnswerKey(5L, Lang.EN)).thenReturn(Optional.of(TRANSLATE_KEY));
        when(content.gradeText(5L, text))
                .thenReturn(Optional.of(new ContentService.TextGrade(0, false, "I fixed a bug.", false)));
        givenStatsAreSaved();

        assertThat(service.submitTextAnswer(USER, 5L, text, Lang.EN).correct()).isFalse();
    }

    @Test
    void shouldRejectTextAnswerToAChoiceQuestionWithBadRequest() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(new AnswerKey(2, "Because C.", 4)));

        assertThatThrownBy(() -> service.submitTextAnswer(USER, 1L, "final", Lang.EN))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(content, never()).gradeText(anyLong(), anyString());
        verify(attempts, never()).save(any(Attempt.class));
    }

    @Test
    void shouldRejectOptionAnswerToATranslateQuestionWithBadRequest() {
        when(content.findAnswerKey(5L, Lang.EN)).thenReturn(Optional.of(TRANSLATE_KEY));

        assertThatThrownBy(() -> service.submitAnswer(USER, 5L, 0, Lang.EN))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(attempts, never()).save(any(Attempt.class));
    }

    @Test
    void shouldReturnNotFoundForTextAnswerToUnknownQuestion() {
        when(content.findAnswerKey(99L, Lang.EN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.submitTextAnswer(USER, 99L, "text", Lang.EN))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        ex -> assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void shouldGradeListenQuestionByIndexWithoutScore() {
        when(content.findAnswerKey(6L, Lang.EN)).thenReturn(Optional.of(
                new AnswerKey(1, "The build.", 3, com.itlingo.content.QuestionType.LISTEN)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 6L)).thenReturn(false);
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitAnswer(USER, 6L, 1, Lang.EN);

        assertThat(result.correct()).isTrue();
        assertThat(result.correctIndex()).isEqualTo(1);
        assertThat(result.score()).isNull();
        assertThat(result.expected()).isNull();
        assertThat(result.articleOnly()).isFalse();
        verify(content, never()).gradeText(anyLong(), anyString());
    }
}
