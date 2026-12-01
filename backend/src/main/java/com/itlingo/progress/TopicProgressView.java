package com.itlingo.progress;

/**
 * Progress of one topic. {@code total} is the number of questions in the topic, {@code correct} is the
 * number of distinct questions the user has answered correctly at least once.
 */
public record TopicProgressView(String slug, int total, int correct) {
}
