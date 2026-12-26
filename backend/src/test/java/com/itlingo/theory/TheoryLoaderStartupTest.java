package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Startup failures of {@link TheoryContentLoader}. Each test writes its own theory folder under a temporary
 * directory and makes it the only classpath root for the loader (through the thread context class loader),
 * so the real resources are not touched. The previous context class loader is restored in every test.
 */
class TheoryLoaderStartupTest {

    private static final String CHAPTER_OK = "# OOP\n\n## What is OOP?\n\nText.\n";

    @TempDir
    Path root;

    @Test
    void shouldFailStartupWhenChaptersIndexIsMissing() {
        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("theory/java/chapters.json");
    }

    @Test
    void shouldFailStartupWhenChaptersIndexIsNotValidJson() throws IOException {
        writeResource("chapters.json", "[{");

        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("is not valid JSON");
    }

    @Test
    void shouldFailStartupWhenChaptersIndexHasUnknownField() throws IOException {
        writeResource("chapters.json", "[{\"slug\":\"oop\",\"title\":\"OOP\",\"file\":\"oop.md\",\"extra\":1}]");
        writeResource("chapters/oop.md", CHAPTER_OK);

        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("is not valid JSON")
                .hasMessageContaining("theory/java/chapters.json");
    }

    @Test
    void shouldFailStartupWhenIndexEntryHasNoFileName() throws IOException {
        writeResource("chapters.json", "[{\"slug\":\"oop\",\"title\":\"OOP\"}]");

        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid or duplicate entry");
    }

    @Test
    void shouldFailStartupWhenChapterFileListedInIndexIsMissing() throws IOException {
        writeResource("chapters.json", "[{\"slug\":\"oop\",\"title\":\"OOP\",\"file\":\"missing-chapter.md\"}]");

        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("theory/java/chapters/missing-chapter.md");
    }

    @Test
    void shouldFailStartupWhenTwoIndexEntriesPointToTheSameChapterFile() throws IOException {
        writeResource("chapters.json", "[{\"slug\":\"oop\",\"title\":\"OOP\",\"file\":\"oop.md\"},"
                + "{\"slug\":\"oop-again\",\"title\":\"OOP again\",\"file\":\"oop.md\"}]");
        writeResource("chapters/oop.md", CHAPTER_OK);

        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate theory chapter file")
                .hasMessageContaining("oop.md");
    }

    @Test
    void shouldFailStartupWhenImageReferencedByChapterIsMissing() throws IOException {
        writeResource("chapters.json", "[{\"slug\":\"oop\",\"title\":\"OOP\",\"file\":\"oop.md\"}]");
        writeResource("chapters/oop.md", CHAPTER_OK + "\n![Diagram](images/SQL/absent.png)\n");

        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("images/SQL/absent.png");
    }

    @Test
    void shouldFailStartupWhenImagePathDoesNotStartWithImagesFolder() throws IOException {
        writeResource("chapters.json", "[{\"slug\":\"oop\",\"title\":\"OOP\",\"file\":\"oop.md\"}]");
        writeResource("chapters/oop.md", CHAPTER_OK + "\n![Diagram](pictures/a.png)\n");

        assertThatThrownBy(() -> loadFrom(root))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must start with images/")
                .hasMessageContaining("pictures/a.png");
    }

    @Test
    void shouldLoadCourseWithEmptyGlossaryWhenGlossaryFileIsMissing() throws IOException {
        writeResource("chapters.json", "[{\"slug\":\"oop\",\"title\":\"OOP\",\"file\":\"oop.md\"}]");
        writeResource("chapters/oop.md", CHAPTER_OK);

        List<TheoryCourse> courses = loadFrom(root);

        assertThat(courses).hasSize(1);
        assertThat(courses.get(0).chapters()).extracting(TheoryChapter::slug).containsExactly("oop");
        assertThat(courses.get(0).glossary()).isEmpty();
        assertThat(courses.get(0).images()).isEmpty();
    }

    /**
     * Runs the loader with {@code resources} as the only classpath root. The parent is null, so a resource that
     * exists in the real application does not hide a missing one here.
     */
    private static List<TheoryCourse> loadFrom(Path resources) throws IOException {
        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        try (URLClassLoader loader = new URLClassLoader(new URL[] {resources.toUri().toURL()}, null)) {
            thread.setContextClassLoader(loader);
            return new TheoryContentLoader().load();
        } finally {
            thread.setContextClassLoader(previous);
        }
    }

    /** Writes a file under {@code <root>/theory/java/}. */
    private void writeResource(String relative, String content) throws IOException {
        Path file = root.resolve("theory/java").resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }
}
