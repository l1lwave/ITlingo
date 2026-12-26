package com.itlingo.theory;

import java.util.List;

/** A chapter loaded at startup: its slug, its visible title and its parsed blocks. */
public record TheoryChapter(String slug, String title, List<TheoryBlock> blocks) {
}
