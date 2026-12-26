package com.itlingo.theory;

import java.util.Map;
import java.util.Set;

/**
 * What a chapter link may point to: chapter file names mapped to chapter slugs, and the heading anchors of
 * every chapter. A target that is not in here is not a link; it stays plain text.
 *
 * @param slugByFile  file name (for example {@code oop.md}) to chapter slug
 * @param anchorsBySlug chapter slug to the set of heading ids of that chapter
 */
public record LinkTargets(Map<String, String> slugByFile, Map<String, Set<String>> anchorsBySlug) {

    /** No targets known yet: every internal link is plain text. Used by the first loading pass. */
    public static final LinkTargets NONE = new LinkTargets(Map.of(), Map.of());

    /** Heading ids of a chapter, empty when the chapter is unknown. */
    public Set<String> anchorsOf(String chapterSlug) {
        return anchorsBySlug.getOrDefault(chapterSlug, Set.of());
    }
}
