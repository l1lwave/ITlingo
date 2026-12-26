package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Checks the internal links of the real chapter files. The parser turns a link to an unknown chapter or anchor
 * into plain text, so a broken link does not fail anything at runtime. These tests read the markdown source
 * directly to catch such links, and also check the parsed link tokens.
 */
class TheoryContentLinksTest {

    private static final String BASE = "theory/java/";
    /** The course index of the source material; links to it are plain text on purpose (ADR 0013, contract). */
    private static final String README_FILE = "README.md";
    /** A markdown link, not an image: the opening bracket must not follow a {@code !}. */
    // The link text may contain one level of nested brackets, for example `Object[] elementData` or `[1, 2, ...]`.
    private static final Pattern LINK =
            Pattern.compile("(?<!!)\\[(?:[^\\[\\]]|\\[[^\\[\\]]*])*]\\(([^)\\s]+)(?:\\s+\"[^\"]*\")?\\)");

    @Test
    void shouldPointEveryInternalLinkOfAllChaptersToExistingChapterAndHeadingId() throws IOException {
        TheoryCourse java = new TheoryContentLoader().load().get(0);
        Map<String, String> slugByFile = new HashMap<>();
        Map<String, String> fileBySlug = new HashMap<>();
        for (JsonNode entry : readJsonArray(BASE + "chapters.json")) {
            slugByFile.put(entry.get("file").asString(), entry.get("slug").asString());
            fileBySlug.put(entry.get("slug").asString(), entry.get("file").asString());
        }
        Map<String, Set<String>> idsBySlug = headingIdsBySlug(java);

        List<String> broken = new ArrayList<>();
        int checked = 0;
        for (Map.Entry<String, String> chapter : fileBySlug.entrySet()) {
            String slug = chapter.getKey();
            String markdown = readText(BASE + "chapters/" + chapter.getValue());
            for (String target : internalTargets(markdown)) {
                checked++;
                int hash = target.indexOf('#');
                String file = hash < 0 ? target : target.substring(0, hash);
                String anchor = hash < 0 ? "" : target.substring(hash + 1);
                if (file.equals(README_FILE)) {
                    // Not a defect: the contract says an unknown internal target becomes plain text, and
                    // README.md is the course index, not a chapter, so such links are plain text by design.
                    continue;
                }
                // An empty file part means the same chapter (#anchor).
                String targetSlug = file.isEmpty() ? slug : slugByFile.get(file);
                if (targetSlug == null) {
                    broken.add(slug + " -> " + target + " (no chapter with this file)");
                } else if (!anchor.isEmpty() && !idsBySlug.getOrDefault(targetSlug, Set.of()).contains(anchor)) {
                    broken.add(slug + " -> " + target + " (no heading with this id in " + targetSlug + ")");
                }
            }
        }

        assertThat(checked).as("internal links found in the chapter sources").isPositive();
        assertThat(broken).as("broken internal links").isEmpty();
    }

    /** Guards the link scan: these four links have brackets inside their text and must not be skipped. */
    @Test
    void shouldScanLinksWhoseTextContainsNestedBrackets() throws IOException {
        assertThat(internalTargets(readText(BASE + "chapters/concurrency.md")))
                .contains("#write-a-thread-safe-implementation-of-a-class-with-a-non-blocking-method-biginteger-next"
                        + "-that-returns-the-elements-of-the-sequence-1-2-4-8-16-");
        assertThat(internalTargets(readText(BASE + "chapters/core.md")))
                .contains("#why-is-char-preferable-to-string-for-storing-a-password");
        assertThat(internalTargets(readText(BASE + "chapters/jcf.md")))
                .contains("#the-arraylist-class-has-the-fields-object-elementdata-and-int-size-why-store-size-separately"
                        + "-if-elementdatalength-is-always-available")
                .contains("#why-cant-byte-be-used-as-a-key-in-hashmap");
    }

    @Test
    void shouldResolveEveryParsedLinkTokenToExistingChapterAndHeadingId() {
        TheoryCourse java = new TheoryContentLoader().load().get(0);
        Set<String> slugs = new HashSet<>();
        java.chapters().forEach(chapter -> slugs.add(chapter.slug()));
        Map<String, Set<String>> idsBySlug = headingIdsBySlug(java);

        List<TheoryInline.Link> links = new ArrayList<>();
        for (TheoryChapter chapter : java.chapters()) {
            for (TheoryBlock block : chapter.blocks()) {
                collectLinks(block, links);
            }
        }

        assertThat(links).as("parsed internal links").isNotEmpty();
        for (TheoryInline.Link link : links) {
            if (link.href() != null) {
                continue;
            }
            assertThat(slugs).as("chapter of link %s", link).contains(link.chapter());
            if (link.anchor() != null) {
                assertThat(idsBySlug.get(link.chapter())).as("anchor of link %s", link).contains(link.anchor());
            }
        }
    }

    @Test
    void shouldGiveEveryHeadingOfAChapterADifferentId() {
        for (TheoryChapter chapter : new TheoryContentLoader().load().get(0).chapters()) {
            List<String> ids = chapter.blocks().stream()
                    .filter(TheoryBlock.Heading.class::isInstance)
                    .map(block -> ((TheoryBlock.Heading) block).id())
                    .toList();

            assertThat(ids).as("heading ids of chapter %s", chapter.slug()).doesNotHaveDuplicates();
        }
    }

    /** Targets of the links in a chapter source, without fenced code (code is never a link). */
    private static List<String> internalTargets(String markdown) {
        StringBuilder prose = new StringBuilder();
        boolean inFence = false;
        for (String line : markdown.split("\n", -1)) {
            if (line.stripLeading().startsWith("```")) {
                inFence = !inFence;
                continue;
            }
            if (!inFence) {
                prose.append(line).append('\n');
            }
        }
        List<String> targets = new ArrayList<>();
        Matcher matcher = LINK.matcher(prose);
        while (matcher.find()) {
            String target = matcher.group(1);
            if (!target.startsWith("http://") && !target.startsWith("https://")) {
                targets.add(target);
            }
        }
        return targets;
    }

    private static Map<String, Set<String>> headingIdsBySlug(TheoryCourse course) {
        Map<String, Set<String>> ids = new HashMap<>();
        for (TheoryChapter chapter : course.chapters()) {
            Set<String> own = new HashSet<>();
            for (TheoryBlock block : chapter.blocks()) {
                if (block instanceof TheoryBlock.Heading heading) {
                    own.add(heading.id());
                }
            }
            ids.put(chapter.slug(), own);
        }
        return ids;
    }

    /** Collects every link token of a block, including links nested in emphasis or other links. */
    private static void collectLinks(TheoryBlock block, List<TheoryInline.Link> out) {
        if (block instanceof TheoryBlock.Heading heading) {
            collectLinks(heading.inlines(), out);
        } else if (block instanceof TheoryBlock.Paragraph paragraph) {
            collectLinks(paragraph.inlines(), out);
        } else if (block instanceof TheoryBlock.Quote quote) {
            collectLinks(quote.inlines(), out);
        } else if (block instanceof TheoryBlock.ListBlock list) {
            list.items().forEach(item -> collectLinks(item.inlines(), out));
        } else if (block instanceof TheoryBlock.Table table) {
            table.head().forEach(cell -> collectLinks(cell, out));
            table.rows().forEach(row -> row.forEach(cell -> collectLinks(cell, out)));
        }
    }

    private static void collectLinks(List<TheoryInline> inlines, List<TheoryInline.Link> out) {
        for (TheoryInline inline : inlines) {
            if (inline instanceof TheoryInline.Link link) {
                out.add(link);
                collectLinks(link.inlines(), out);
            } else if (inline instanceof TheoryInline.Strong strong) {
                collectLinks(strong.inlines(), out);
            } else if (inline instanceof TheoryInline.Em em) {
                collectLinks(em.inlines(), out);
            }
        }
    }

    private static JsonNode readJsonArray(String path) throws IOException {
        return new JsonMapper().readTree(readText(path));
    }

    private static String readText(String path) throws IOException {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream in = resource.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
