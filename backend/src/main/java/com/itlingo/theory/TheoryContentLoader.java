package com.itlingo.theory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reads the theory resources from the classpath once, at startup (ADR 0013). A missing or broken chapter file,
 * image or {@code chapters.json} fails the startup with a message that names the file. A missing
 * {@code glossary.json} is not fatal: the course gets an empty glossary and a WARN is logged.
 */
@Component
public class TheoryContentLoader {

    private static final Logger log = LoggerFactory.getLogger(TheoryContentLoader.class);
    private static final String ROOT = "theory/";
    private static final String IMAGES_PREFIX = "images/";
    /** Courses shipped with the backend. The slug is the folder name under {@code theory/}. */
    private static final List<CourseSource> COURSES = List.of(new CourseSource("java", "Java"));

    // Jackson 3 ignores unknown properties by default; fail fast so a typo in a theory JSON file stops the startup.
    private final JsonMapper jsonMapper = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    /**
     * Loads every course.
     *
     * @return the courses in the order of {@link #COURSES}
     * @throws IllegalStateException when a required resource is missing or invalid
     */
    public List<TheoryCourse> load() {
        List<TheoryCourse> courses = new ArrayList<>();
        for (CourseSource source : COURSES) {
            courses.add(loadCourse(source));
        }
        return List.copyOf(courses);
    }

    private TheoryCourse loadCourse(CourseSource source) {
        String base = ROOT + source.slug() + "/";
        List<ChapterEntry> index = readIndex(base + "chapters.json");

        Map<String, String> slugByFile = new HashMap<>();
        Map<String, String> markdownBySlug = new LinkedHashMap<>();
        for (ChapterEntry entry : index) {
            if (slugByFile.put(entry.file(), entry.slug()) != null) {
                throw new IllegalStateException("Duplicate theory chapter file in " + base + "chapters.json: "
                        + entry.file());
            }
            markdownBySlug.put(entry.slug(), readText(base + "chapters/" + entry.file()));
        }

        // Pass 1: the heading anchors of every chapter, so that pass 2 can resolve links between chapters.
        Map<String, Set<String>> anchors = new HashMap<>();
        for (ChapterEntry entry : index) {
            List<TheoryBlock> blocks = new MarkdownParser(entry.slug(), LinkTargets.NONE)
                    .parse(markdownBySlug.get(entry.slug()));
            anchors.put(entry.slug(), headingIds(blocks));
        }

        // Pass 2: the real parse with the link targets.
        LinkTargets targets = new LinkTargets(slugByFile, anchors);
        List<TheoryChapter> chapters = new ArrayList<>();
        for (ChapterEntry entry : index) {
            List<TheoryBlock> blocks = new MarkdownParser(entry.slug(), targets)
                    .parse(markdownBySlug.get(entry.slug()));
            chapters.add(new TheoryChapter(entry.slug(), entry.title(), blocks));
        }

        Map<String, byte[]> images = loadImages(chapters, base);
        Map<String, String> glossary = loadGlossary(base + "glossary.json", source.slug());
        return new TheoryCourse(source.slug(), source.title(), chapters, glossary, images);
    }

    private List<ChapterEntry> readIndex(String path) {
        String json = readText(path);
        try {
            List<ChapterEntry> index = jsonMapper.readValue(json, new TypeReference<List<ChapterEntry>>() {
            });
            Set<String> slugs = new HashSet<>();
            for (ChapterEntry entry : index) {
                if (entry.slug() == null || entry.file() == null || !slugs.add(entry.slug())) {
                    throw new IllegalStateException("Invalid or duplicate entry in " + path + ": " + entry);
                }
            }
            return index;
        } catch (JacksonException e) {
            throw new IllegalStateException(path + " is not valid JSON: " + e.getMessage(), e);
        }
    }

    private Map<String, byte[]> loadImages(List<TheoryChapter> chapters, String base) {
        Map<String, byte[]> images = new LinkedHashMap<>();
        for (TheoryChapter chapter : chapters) {
            for (TheoryBlock block : chapter.blocks()) {
                if (!(block instanceof TheoryBlock.Image image)) {
                    continue;
                }
                if (!image.src().startsWith(IMAGES_PREFIX)) {
                    throw new IllegalStateException("Theory image path must start with images/: " + image.src());
                }
                String key = image.src().substring(IMAGES_PREFIX.length());
                if (!images.containsKey(key)) {
                    images.put(key, readBytes(base + image.src()));
                }
            }
        }
        return images;
    }

    private Map<String, String> loadGlossary(String path, String course) {
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            log.warn("Theory glossary {} not found; the translations of course {} are empty", path, course);
            return Map.of();
        }
        try (InputStream in = resource.getInputStream()) {
            return new LinkedHashMap<>(jsonMapper.readValue(in, new TypeReference<Map<String, String>>() {
            }));
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Theory glossary is not valid JSON: " + path + ": "
                    + e.getMessage(), e);
        }
    }

    private static Set<String> headingIds(List<TheoryBlock> blocks) {
        Set<String> ids = new HashSet<>();
        for (TheoryBlock block : blocks) {
            if (block instanceof TheoryBlock.Heading heading) {
                ids.add(heading.id());
            }
        }
        return ids;
    }

    private static String readText(String path) {
        return new String(readBytes(path), StandardCharsets.UTF_8);
    }

    private static byte[] readBytes(String path) {
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            throw new IllegalStateException("Theory resource missing from the classpath: " + path
                    + " (see backend/src/main/resources/theory/)");
        }
        try (InputStream in = resource.getInputStream()) {
            return in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("Theory resource cannot be read: " + path, e);
        }
    }

    /** One course to load: slug (folder name) and visible title. */
    record CourseSource(String slug, String title) {
    }

    /** One entry of chapters.json. */
    record ChapterEntry(String slug, String title, String file) {
    }
}
