package com.itlingo.progress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.content.ContentService;
import com.itlingo.content.ContentService.AnswerKey;
import com.itlingo.content.ContentService.IndexPair;
import com.itlingo.content.ContentService.PairGrade;
import com.itlingo.content.Lang;
import com.itlingo.content.QuestionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

// ADR 0008 answer paths: WORD_BANK and TRANSCRIBE text answers, MATCH pair answers.
@ExtendWith(MockitoExtension.class)
class ProgressServiceExerciseTypesTest {

    private static final String USER = "user-1";

    private static final AnswerKey MATCH_KEY = new AnswerKey(-1, "Verbs.", 0, QuestionType.MATCH, 4);
    private static final AnswerKey WORD_BANK_KEY = new AnswerKey(-1, "Past simple.", 0, QuestionType.WORD_BANK);
    private static final AnswerKey TRANSCRIBE_KEY = new AnswerKey(-1, "Green.", 0, QuestionType.TRANSCRIBE);
    private static final AnswerKey CHOICE_KEY = new AnswerKey(1, "B.", 3);

    private static final List<IndexPair> FOUR_PAIRS = List.of(
            new IndexPair(0, 2), new IndexPair(1, 0), new IndexPair(2, 3), new IndexPair(3, 1));

    @Mock
    private AttemptRepository attempts;

    @Mock
    private UserStatsRepository stats;

    @Mock
    private ContentService content;

    private ProgressService service;

    @BeforeEach
    void setUp() {
        service = new ProgressService(attempts, stats, content, new AnswerRecorder(attempts, stats));
    }

    private void givenStatsAreSaved() {
        when(stats.findById(USER)).thenReturn(Optional.of(new UserStats(USER)));
        when(stats.save(any(UserStats.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Attempt savedAttempt() {
        ArgumentCaptor<Attempt> attempt = ArgumentCaptor.forClass(Attempt.class);
        verify(attempts).save(attempt.capture());
        return attempt.getValue();
    }

    private void assertBadRequestAndNothingSaved(Runnable call) {
        assertThatThrownBy(call::run)
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        verify(attempts, never()).save(any());
        verify(stats, never()).save(any());
    }

    // --- MATCH ---

    @Test
    void shouldRecordACorrectPairAnswerWithIndexMinusOneAndAwardXp() {
        when(content.findAnswerKey(13L, Lang.EN)).thenReturn(Optional.of(MATCH_KEY));
        when(content.gradePairs(13L, FOUR_PAIRS)).thenReturn(Optional.of(new PairGrade(100, true)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 13L)).thenReturn(false);
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitPairAnswer(USER, 13L, FOUR_PAIRS, Lang.EN);

        assertThat(result).isEqualTo(new ProgressService.AnswerResult(true, -1, "Verbs.",
                ProgressService.XP_PER_CORRECT_ANSWER, ProgressService.XP_PER_CORRECT_ANSWER, 1, 100, null, false));
        Attempt attempt = savedAttempt();
        assertThat(ReflectionTestUtils.getField(attempt, "selectedIndex")).isEqualTo(-1);
        assertThat(ReflectionTestUtils.getField(attempt, "correct")).isEqualTo(true);
    }

    @Test
    void shouldRecordAWrongPairAnswerWithScoreAndNoXpSoItBecomesAMistake() {
        List<IndexPair> threePairs = FOUR_PAIRS.subList(0, 3);
        when(content.findAnswerKey(13L, Lang.RU)).thenReturn(Optional.of(MATCH_KEY));
        when(content.gradePairs(13L, threePairs)).thenReturn(Optional.of(new PairGrade(75, false)));
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitPairAnswer(USER, 13L, threePairs, Lang.RU);

        assertThat(result.correct()).isFalse();
        assertThat(result.correctIndex()).isEqualTo(-1);
        assertThat(result.score()).isEqualTo(75);
        assertThat(result.expected()).isNull();
        assertThat(result.xpGained()).isZero();
        assertThat(result.streakDays()).isEqualTo(1);
        assertThat(ReflectionTestUtils.getField(savedAttempt(), "correct")).isEqualTo(false);
        verify(attempts, never()).existsByUserIdAndQuestionIdAndCorrectTrue(anyString(), anyLong());
    }

    @Test
    void shouldRejectAPairIndexOutOfRange() {
        when(content.findAnswerKey(13L, Lang.EN)).thenReturn(Optional.of(MATCH_KEY));

        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L,
                List.of(new IndexPair(0, 4)), Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L,
                List.of(new IndexPair(4, 0)), Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L,
                List.of(new IndexPair(-1, 0)), Lang.EN));
        verify(content, never()).gradePairs(anyLong(), anyList());
    }

    @Test
    void shouldRejectTheSameIndexTwiceOnEitherSide() {
        when(content.findAnswerKey(13L, Lang.EN)).thenReturn(Optional.of(MATCH_KEY));

        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L,
                List.of(new IndexPair(0, 1), new IndexPair(0, 2)), Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L,
                List.of(new IndexPair(0, 1), new IndexPair(2, 1)), Lang.EN));
        verify(content, never()).gradePairs(anyLong(), anyList());
    }

    @Test
    void shouldRejectNoPairsTooManyPairsOrANullPairBeforeLoadingTheQuestion() {
        List<IndexPair> eleven = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            eleven.add(new IndexPair(i, i));
        }

        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L, List.of(), Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L, null, Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L, eleven, Lang.EN));
        verify(content, never()).findAnswerKey(anyLong(), any());

        when(content.findAnswerKey(13L, Lang.EN)).thenReturn(Optional.of(MATCH_KEY));
        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 13L,
                Collections.singletonList(null), Lang.EN));
    }

    @Test
    void shouldRejectPairsForAnotherTypeAndOtherAnswersForMatch() {
        when(content.findAnswerKey(1L, Lang.EN)).thenReturn(Optional.of(CHOICE_KEY));
        when(content.findAnswerKey(13L, Lang.EN)).thenReturn(Optional.of(MATCH_KEY));

        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 1L, FOUR_PAIRS, Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitAnswer(USER, 13L, 0, Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitTextAnswer(USER, 13L, "deploy", Lang.EN));
        verify(content, never()).gradeText(anyLong(), anyString());
        verify(content, never()).gradePairs(anyLong(), anyList());
    }

    @Test
    void shouldReturn404ForPairsToAnUnknownQuestion() {
        when(content.findAnswerKey(99L, Lang.EN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.submitPairAnswer(USER, 99L, FOUR_PAIRS, Lang.EN))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    // --- WORD_BANK and TRANSCRIBE ---

    @Test
    void shouldGradeAWordBankAnswerAsTextAndRecordAnAttempt() {
        when(content.findAnswerKey(11L, Lang.EN)).thenReturn(Optional.of(WORD_BANK_KEY));
        when(content.gradeText(11L, "I fixed the bug"))
                .thenReturn(Optional.of(new ContentService.TextGrade(100, true, "I fixed the bug.", false)));
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 11L)).thenReturn(false);
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitTextAnswer(USER, 11L, "I fixed the bug", Lang.EN);

        assertThat(result.correct()).isTrue();
        assertThat(result.correctIndex()).isEqualTo(-1);
        assertThat(result.score()).isEqualTo(100);
        assertThat(result.expected()).isEqualTo("I fixed the bug.");
        assertThat(result.xpGained()).isEqualTo(ProgressService.XP_PER_CORRECT_ANSWER);
        assertThat(ReflectionTestUtils.getField(savedAttempt(), "selectedIndex")).isEqualTo(-1);
    }

    @Test
    void shouldRecordAWrongTranscriptionAsAWrongAttempt() {
        when(content.findAnswerKey(12L, Lang.EN)).thenReturn(Optional.of(TRANSCRIBE_KEY));
        when(content.gradeText(12L, "the bill"))
                .thenReturn(Optional.of(new ContentService.TextGrade(25, false, "The build is green.", false)));
        givenStatsAreSaved();

        ProgressService.AnswerResult result = service.submitTextAnswer(USER, 12L, "the bill", Lang.EN);

        assertThat(result.correct()).isFalse();
        assertThat(result.score()).isEqualTo(25);
        Attempt attempt = savedAttempt();
        assertThat(ReflectionTestUtils.getField(attempt, "selectedIndex")).isEqualTo(-1);
        assertThat(ReflectionTestUtils.getField(attempt, "correct")).isEqualTo(false);
    }

    @Test
    void shouldRejectAnOptionIndexForWordBankAndTranscribe() {
        when(content.findAnswerKey(11L, Lang.EN)).thenReturn(Optional.of(WORD_BANK_KEY));
        when(content.findAnswerKey(12L, Lang.EN)).thenReturn(Optional.of(TRANSCRIBE_KEY));

        assertBadRequestAndNothingSaved(() -> service.submitAnswer(USER, 11L, 0, Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitAnswer(USER, 12L, 0, Lang.EN));
        assertBadRequestAndNothingSaved(() -> service.submitPairAnswer(USER, 11L, FOUR_PAIRS, Lang.EN));
    }
}
