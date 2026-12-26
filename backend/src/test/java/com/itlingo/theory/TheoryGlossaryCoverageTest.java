package com.itlingo.theory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Checks that the Java theory glossary translates every word of every chapter (ADR 0013). Uses the public
 * {@link TheoryService} on the real resources, so no database or server is needed.
 */
class TheoryGlossaryCoverageTest {

    private static final String COURSE = "java";
    private static final Pattern CYRILLIC = Pattern.compile("\\p{IsCyrillic}");

    /**
     * Terms kept in Latin letters on purpose: acronyms, product and brand names and code words that have no
     * common Russian form (the existing IT dictionary keeps them). The test accepts a Latin value only for these keys.
     */
    private static final Set<String> LATIN_BY_CONVENTION = Set.of(
            "adobe",
            "api",
            "bios",
            "blob",
            "camelcase",
            "cd",
            "chrome",
            "dba",
            "ddr",
            "dns",
            "docker",
            "dockerfile",
            "ethernet",
            "faq",
            "float",
            "ftp",
            "git",
            "google",
            "hdmi",
            "html",
            "http",
            "https",
            "hyper-threading",
            "iaas",
            "id",
            "ide",
            "ip",
            "ipv",
            "java",
            "javadoc",
            "javascript",
            "json",
            "linux",
            "localhost",
            "mac",
            "microsoft",
            "null",
            "paas",
            "pascalcase",
            "pcie",
            "pdf",
            "photoshop",
            "pr",
            "readme",
            "rebase",
            "root",
            "rpo",
            "rss",
            "rto",
            "sata",
            "sigkill",
            "sms",
            "sql",
            "ssh",
            "traceroute",
            "usb",
            "usb-a",
            "usb-c",
            "varchar",
            "vpn",
            "wi-fi");

    private final TheoryService service = new TheoryService(new TheoryContentLoader());

    @Test
    void shouldTranslateEveryWordTokenOfEveryChapter() {
        Map<String, String> glossary = service.glossary(COURSE).orElseThrow();
        Set<String> wordKeys = new TreeSet<>();
        for (TheoryService.ChapterSummary summary : service.chapters(COURSE).orElseThrow()) {
            TheoryService.ChapterView chapter = service.chapter(COURSE, summary.slug()).orElseThrow();
            for (TheoryBlock block : chapter.blocks()) {
                collectWordKeys(block, wordKeys);
            }
        }
        Set<String> missing = new TreeSet<>();
        for (String key : wordKeys) {
            if (!glossary.containsKey(key)) {
                missing.add(key);
            }
        }

        assertThat(wordKeys).as("the chapters contain word tokens").isNotEmpty();
        assertThat(missing).as("words without a translation in glossary.json (%d): %s", missing.size(), missing)
                .isEmpty();
    }

    @Test
    void shouldHaveLowercaseKeysAndRussianTranslations() {
        Map<String, String> glossary = service.glossary(COURSE).orElseThrow();
        Set<String> badKeys = new TreeSet<>();
        Set<String> badValues = new TreeSet<>();
        for (Map.Entry<String, String> entry : glossary.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (!key.equals(key.toLowerCase(Locale.ROOT))) {
                badKeys.add(key);
            }
            boolean empty = value == null || value.isBlank();
            boolean russian = !empty && CYRILLIC.matcher(value).find();
            if (empty || (!russian && !LATIN_BY_CONVENTION.contains(key))) {
                badValues.add(key);
            }
        }

        assertThat(badKeys).as("glossary keys must be lowercase: %s", badKeys).isEmpty();
        assertThat(badValues).as("glossary values must be non-empty and contain a Cyrillic letter: %s", badValues)
                .isEmpty();
    }

    @Test
    void shouldContainOnlyExistingLatinExceptions() {
        Map<String, String> glossary = service.glossary(COURSE).orElseThrow();
        for (String key : LATIN_BY_CONVENTION) {
            assertThat(glossary).as("exception %s must be in glossary.json", key).containsKey(key);
            assertThat(CYRILLIC.matcher(glossary.get(key)).find())
                    .as("exception %s must stay Latin, so remove it from the list", key)
                    .isFalse();
        }
    }

    private static void collectWordKeys(TheoryBlock block, Set<String> keys) {
        if (block instanceof TheoryBlock.Heading heading) {
            collectInlines(heading.inlines(), keys);
        } else if (block instanceof TheoryBlock.Paragraph paragraph) {
            collectInlines(paragraph.inlines(), keys);
        } else if (block instanceof TheoryBlock.Quote quote) {
            collectInlines(quote.inlines(), keys);
        } else if (block instanceof TheoryBlock.ListBlock list) {
            for (TheoryBlock.ListItem item : list.items()) {
                collectInlines(item.inlines(), keys);
            }
        } else if (block instanceof TheoryBlock.Table table) {
            for (List<TheoryInline> cell : table.head()) {
                collectInlines(cell, keys);
            }
            for (List<List<TheoryInline>> row : table.rows()) {
                for (List<TheoryInline> cell : row) {
                    collectInlines(cell, keys);
                }
            }
        }
        // Code blocks, images and rules hold no clickable words.
    }

    private static void collectInlines(List<TheoryInline> inlines, Set<String> keys) {
        if (inlines == null) {
            return;
        }
        for (TheoryInline token : inlines) {
            if (token instanceof TheoryInline.Word word) {
                keys.add(word.key());
            } else if (token instanceof TheoryInline.Strong strong) {
                collectInlines(strong.inlines(), keys);
            } else if (token instanceof TheoryInline.Em em) {
                collectInlines(em.inlines(), keys);
            } else if (token instanceof TheoryInline.Link link) {
                collectInlines(link.inlines(), keys);
            }
        }
    }
}
