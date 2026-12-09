package com.itlingo.content;

import java.util.List;

/**
 * Expansion starter topics for the {@code java} course or the shared programming topics (PROGRAMMING).
 * Topics are added by the content branches listed in {@code docs/plan/2026-12-09-content-expansion.md},
 * ordered from basic to hard; the course argument of each topic is {@code "java"} or
 * {@link StarterContent#SHARED}.
 *
 * <p>{@link StarterContent#TOPICS} appends this list after the original topics. Read the list only through
 * {@link StarterContent#TOPICS}, never directly: StarterContent must be initialized first, otherwise the
 * class-initialization cycle between the two classes leaves this list null while TOPICS is built.
 */
final class ContentJavaBooks {

    static final List<StarterContent.StarterTopic> TOPICS = List.of();

    private ContentJavaBooks() {
    }
}
