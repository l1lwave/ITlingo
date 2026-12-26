package com.itlingo.theory;

import java.util.List;
import java.util.Map;

/**
 * A course loaded at startup.
 *
 * @param slug     course slug, also the folder name under {@code theory/}
 * @param title    visible course title
 * @param chapters chapters in reading order
 * @param glossary English word (lowercase) to Russian translation; empty when the file is missing
 * @param images   image bytes by path relative to {@code images/} (for example {@code SQL/image.png})
 */
public record TheoryCourse(String slug, String title, List<TheoryChapter> chapters,
                           Map<String, String> glossary, Map<String, byte[]> images) {
}
