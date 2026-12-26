package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TheoryServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G'};

    private TheoryService service;

    @BeforeEach
    void setUp() {
        LinkTargets targets = LinkTargets.NONE;
        List<TheoryChapter> chapters = List.of(
                new TheoryChapter("oop", "OOP", new MarkdownParser("oop", targets)
                        .parse("# OOP\n## What is OOP?\ntext\n## Name the principles\n### Detail")),
                new TheoryChapter("core", "Java Core", new MarkdownParser("core", targets)
                        .parse("# Java Core\nplain words")));
        Map<String, String> glossary = new LinkedHashMap<>();
        glossary.put("java", "Джава");
        Map<String, byte[]> images = Map.of("SQL/image.png", PNG);
        TheoryContentLoader loader = mock(TheoryContentLoader.class);
        when(loader.load()).thenReturn(List.of(new TheoryCourse("java", "Java", chapters, glossary, images)));
        service = new TheoryService(loader);
    }

    @Test
    void shouldListCoursesInPickerOrder() {
        assertThat(service.courses()).containsExactly(new TheoryService.CourseView("java", "Java"));
    }

    @Test
    void shouldCountLevelTwoHeadingsAsQuestionsInChapterList() {
        Optional<List<TheoryService.ChapterSummary>> chapters = service.chapters("java");

        assertThat(chapters).isPresent();
        assertThat(chapters.get()).containsExactly(
                new TheoryService.ChapterSummary("oop", "OOP", 2),
                new TheoryService.ChapterSummary("core", "Java Core", 0));
    }

    @Test
    void shouldReturnEmptyChaptersForUnknownCourse() {
        assertThat(service.chapters("python")).isEmpty();
    }

    @Test
    void shouldReturnChapterBlocksAndEmptyForUnknownChapter() {
        Optional<TheoryService.ChapterView> chapter = service.chapter("java", "oop");

        assertThat(chapter).isPresent();
        assertThat(chapter.get().title()).isEqualTo("OOP");
        assertThat(chapter.get().blocks()).hasSize(5);
        assertThat(service.chapter("java", "missing")).isEmpty();
        assertThat(service.chapter("python", "oop")).isEmpty();
    }

    @Test
    void shouldReturnGlossaryOfKnownCourseOnly() {
        assertThat(service.glossary("java")).contains(Map.of("java", "Джава"));
        assertThat(service.glossary("python")).isEmpty();
    }

    @Test
    void shouldReturnImageBytesForWhitelistedPath() {
        Optional<byte[]> image = service.image("java", "SQL/image.png");

        assertThat(image).isPresent();
        assertThat(image.get()).containsExactly(PNG);
    }

    @Test
    void shouldRejectImagePathsWithDotDotAndPathsNotInWhitelist() {
        assertThat(service.image("java", "../application.yml")).isEmpty();
        assertThat(service.image("java", "SQL/../SQL/image.png")).isEmpty();
        assertThat(service.image("java", "SQL/other.png")).isEmpty();
        assertThat(service.image("java", "")).isEmpty();
        assertThat(service.image("python", "SQL/image.png")).isEmpty();
    }

    @Test
    void shouldCountOnlyLevelTwoHeadingsInQuestionCount() {
        TheoryChapter chapter = new TheoryChapter("x", "X", new MarkdownParser("x", LinkTargets.NONE)
                .parse("# A\n## B\n### C\n## D"));

        assertThat(TheoryService.questionCount(chapter)).isEqualTo(2);
    }
}
