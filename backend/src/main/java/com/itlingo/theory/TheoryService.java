package com.itlingo.theory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Public API of the theory module (ADR 0013). The content is read-only and loaded once at startup by
 * {@link TheoryContentLoader}. Unknown courses, chapters and images give {@link Optional#empty()}; the
 * controller turns them into 404.
 */
@Service
public class TheoryService {

    /** A course in the course picker. */
    public record CourseView(String slug, String title) {
    }

    /** A chapter in the chapter list. {@code questionCount} is the number of {@code ##} headings. */
    public record ChapterSummary(String slug, String title, int questionCount) {
    }

    /** A chapter for the reader: its blocks in order. */
    public record ChapterView(String slug, String title, List<TheoryBlock> blocks) {
    }

    private final List<CourseView> courses;
    private final Map<String, TheoryCourse> coursesBySlug;

    public TheoryService(TheoryContentLoader loader) {
        List<TheoryCourse> loaded = loader.load();
        Map<String, TheoryCourse> bySlug = new LinkedHashMap<>();
        List<CourseView> views = new ArrayList<>();
        for (TheoryCourse course : loaded) {
            bySlug.put(course.slug(), course);
            views.add(new CourseView(course.slug(), course.title()));
        }
        this.courses = List.copyOf(views);
        this.coursesBySlug = Collections.unmodifiableMap(bySlug);
    }

    /** All courses, in picker order. */
    public List<CourseView> courses() {
        return courses;
    }

    /** The chapters of a course in reading order, or empty when the course is unknown. */
    public Optional<List<ChapterSummary>> chapters(String course) {
        TheoryCourse loaded = coursesBySlug.get(course);
        if (loaded == null) {
            return Optional.empty();
        }
        return Optional.of(loaded.chapters().stream()
                .map(chapter -> new ChapterSummary(chapter.slug(), chapter.title(), questionCount(chapter)))
                .toList());
    }

    /** One chapter with its blocks, or empty when the course or the chapter is unknown. */
    public Optional<ChapterView> chapter(String course, String chapterSlug) {
        TheoryCourse loaded = coursesBySlug.get(course);
        if (loaded == null) {
            return Optional.empty();
        }
        return loaded.chapters().stream()
                .filter(chapter -> chapter.slug().equals(chapterSlug))
                .findFirst()
                .map(chapter -> new ChapterView(chapter.slug(), chapter.title(), chapter.blocks()));
    }

    /** The translations of a course (English word to Russian), or empty when the course is unknown. */
    public Optional<Map<String, String>> glossary(String course) {
        TheoryCourse loaded = coursesBySlug.get(course);
        if (loaded == null) {
            return Optional.empty();
        }
        return Optional.of(Collections.unmodifiableMap(loaded.glossary()));
    }

    /**
     * The bytes of an image of a course. {@code path} is relative to {@code images/}. Paths with {@code ..} and
     * paths that are not among the images loaded at startup give empty.
     */
    public Optional<byte[]> image(String course, String path) {
        TheoryCourse loaded = coursesBySlug.get(course);
        if (loaded == null || path == null || path.isEmpty() || path.contains("..")) {
            return Optional.empty();
        }
        return Optional.ofNullable(loaded.images().get(path)).map(byte[]::clone);
    }

    /** Number of {@code ##} headings in a chapter. */
    static int questionCount(TheoryChapter chapter) {
        int count = 0;
        for (TheoryBlock block : chapter.blocks()) {
            if (block instanceof TheoryBlock.Heading heading && heading.level() == 2) {
                count++;
            }
        }
        return count;
    }
}
