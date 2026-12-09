package com.itlingo.content;

import java.util.List;

/**
 * English theme 10 of plan {@code docs/plan/2026-12-10-english-themes-100-lessons.md}: IT support and team communication
 * (theme code {@code support}). Holds the ten lessons of this theme for the {@code english-it} course (LANGUAGE);
 * the course argument of each topic is {@code "english-it"}.
 *
 * <p>{@link StarterContent#TOPICS} appends this list after the expansion area classes. Read the list only
 * through {@link StarterContent#TOPICS}, never directly: StarterContent must be initialized first, otherwise
 * the class-initialization cycle between the two classes leaves this list null while TOPICS is built. For the
 * same reason this class must not reference any static field of {@link StarterContent} (for example
 * {@code StarterContent.SHARED}) while it is being built; nested types and factories are safe to use.
 */
final class ContentEnglishSupport {

    static final List<StarterContent.StarterTopic> TOPICS = List.of();

    private ContentEnglishSupport() {
    }
}
