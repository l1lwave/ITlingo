package com.itlingo.progress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

// Pins the order of statements only. That MySQL really serialises parallel answers is checked on a live server.
@ExtendWith(MockitoExtension.class)
class AnswerRecorderTest {

    private static final String USER = "user-1";

    @Mock
    private AttemptRepository attempts;

    @Mock
    private UserStatsRepository stats;

    @InjectMocks
    private AnswerRecorder recorder;

    @Test
    void shouldLockTheStatsRowBeforeAnyRead() {
        when(attempts.existsByUserIdAndQuestionIdAndCorrectTrue(USER, 1L)).thenReturn(false);
        when(stats.findById(USER)).thenReturn(Optional.of(new UserStats(USER)));

        AnswerRecorder.Recorded recorded = recorder.record(USER, 1L, 2, true);

        assertThat(recorded).isEqualTo(new AnswerRecorder.Recorded(10, 10, 1));
        InOrder order = inOrder(stats, attempts);
        order.verify(stats).createOrLock(USER);
        order.verify(attempts).existsByUserIdAndQuestionIdAndCorrectTrue(USER, 1L);
        order.verify(attempts).save(any(Attempt.class));
        order.verify(stats).findById(USER);
        order.verify(stats).save(any(UserStats.class));
        order.verifyNoMoreInteractions();
    }

    @Test
    void shouldLockTheStatsRowFirstForAWrongAnswerToo() {
        when(stats.findById(USER)).thenReturn(Optional.of(new UserStats(USER)));

        AnswerRecorder.Recorded recorded = recorder.record(USER, 1L, 0, false);

        assertThat(recorded).isEqualTo(new AnswerRecorder.Recorded(0, 0, 1));
        InOrder order = inOrder(stats, attempts);
        order.verify(stats).createOrLock(USER);
        order.verify(attempts).save(any(Attempt.class));
        order.verify(stats).findById(USER);
    }

    @Test
    void shouldFailWhenTheRowIsMissingAfterTheLock() {
        when(stats.findById(USER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recorder.record(USER, 1L, 0, false)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldHoldTheLockInATransactionAndLoadEntitiesFreshAfterIt() throws NoSuchMethodException {
        assertThat(AnswerRecorder.class.getMethod("record", String.class, long.class, int.class, boolean.class)
                .isAnnotationPresent(Transactional.class)).isTrue();
        assertThat(UserStatsRepository.class.getMethod("createOrLock", String.class)
                .getAnnotation(Modifying.class).clearAutomatically()).isTrue();
    }
}
