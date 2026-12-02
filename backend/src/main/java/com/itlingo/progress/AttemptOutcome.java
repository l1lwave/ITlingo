package com.itlingo.progress;

import java.time.LocalDateTime;

/**
 * The fields of an attempt needed to find the latest answer per question. Boxed types match the JPQL
 * constructor expression in {@link AttemptRepository#findOutcomesByUserId} exactly.
 */
public record AttemptOutcome(Long id, Long questionId, Boolean correct, LocalDateTime answeredAt) {
}
