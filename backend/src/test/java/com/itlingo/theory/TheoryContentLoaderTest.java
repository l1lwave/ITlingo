package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Loads the real theory resources from the classpath, as the application does at startup. */
class TheoryContentLoaderTest {

    private static final List<String> CHAPTER_SLUGS = List.of(
            "oop", "jvm", "core", "jcf", "java8", "io", "serialization", "concurrency", "reactive", "servlets",
            "db", "sql", "jdbc", "test", "log", "uml", "xml", "patterns", "html", "css", "web", "kafka",
            "jms", "json", "jpa-1", "jpa-2", "jsf-1", "jsf-2", "maven-1", "mongodb", "orm-hibernate-2",
            "spring-1", "spring-2", "spring-3", "web-services", "additional-materials");

    @Test
    void shouldLoadJavaCourseWithAllChaptersInReadmeOrder() {
        List<TheoryCourse> courses = new TheoryContentLoader().load();

        assertThat(courses).hasSize(1);
        TheoryCourse java = courses.get(0);
        assertThat(java.slug()).isEqualTo("java");
        assertThat(java.title()).isEqualTo("Java");
        assertThat(java.chapters()).extracting(TheoryChapter::slug).containsExactlyElementsOf(CHAPTER_SLUGS);
        assertThat(java.chapters()).allSatisfy(chapter -> assertThat(chapter.blocks()).isNotEmpty());
    }

    @Test
    void shouldUseReadmeSectionTitlesForChapters() {
        TheoryCourse java = new TheoryContentLoader().load().get(0);

        assertThat(java.chapters().get(2).title()).isEqualTo("Java Core");
        assertThat(java.chapters().get(5).title()).isEqualTo("Input/output streams in Java");
        assertThat(java.chapters().get(35).title()).isEqualTo("Additional materials");
    }

    @Test
    void shouldLoadEveryImageAsPngUnderItsPathRelativeToImagesFolder() {
        TheoryCourse java = new TheoryContentLoader().load().get(0);

        assertThat(java.images()).containsKey("SQL/image.png");
        assertThat(java.images()).hasSize(12);
        assertThat(java.images().get("SQL/image.png")).startsWith((byte) 0x89, (byte) 'P', (byte) 'N', (byte) 'G');
    }

    /**
     * Guards against silent loss: the counts were taken from the source files with a separate scan (494 fence
     * lines = 247 code blocks; 6 pipe tables; 2 rules; 1000 level-2 headings in the 35 chapters).
     */
    @Test
    void shouldKeepEveryCodeBlockTableRuleAndQuestionOfTheSourceFiles() {
        List<TheoryBlock> all = new TheoryContentLoader().load().get(0).chapters().stream()
                .flatMap(chapter -> chapter.blocks().stream())
                .toList();

        assertThat(all.stream().filter(TheoryBlock.Code.class::isInstance)).hasSize(247);
        assertThat(all.stream().filter(TheoryBlock.Table.class::isInstance)).hasSize(6);
        assertThat(all.stream().filter(TheoryBlock.Rule.class::isInstance)).hasSize(2);
        assertThat(all.stream().filter(TheoryBlock.Image.class::isInstance)).hasSize(12);
        assertThat(all.stream()
                .filter(block -> block instanceof TheoryBlock.Heading heading && heading.level() == 2)
                .count()).isEqualTo(1000);
    }

    @Test
    void shouldFindLevelTwoHeadingsAsQuestions() {
        TheoryCourse java = new TheoryContentLoader().load().get(0);

        TheoryChapter oop = java.chapters().get(0);
        assertThat(TheoryService.questionCount(oop)).isPositive();
        assertThat(TheoryService.questionCount(java.chapters().get(35))).isZero();
    }
}
