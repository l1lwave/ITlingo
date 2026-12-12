package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterCourse;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

// Checks the content registry of plans 2026-12-09-content-expansion and 2026-12-10-english-themes-100-lessons:
// the area classes and then the ten English theme classes are appended to the original starter topics, and
// every registered topic is valid. Needs no database.
class StarterContentRegistryTest {

    @Test
    void shouldRegisterAreaTopicsAfterOriginalTopicsWithUniqueSlugsAndKnownCourses() {
        // Touch StarterContent first: it must be initialized before the area classes (see their javadoc).
        List<StarterTopic> all = StarterContent.TOPICS;
        List<StarterTopic> areas = Stream.of(
                        ContentEnglish.TOPICS,
                        ContentPython.TOPICS,
                        ContentJavaScript.TOPICS,
                        ContentJavaBooks.TOPICS,
                        ContentJavaInterview.TOPICS,
                        ContentJavaInterviewSections.TOPICS,
                        ContentJavaInterviewVideo.TOPICS,
                        ContentJavaInterviewOffer.TOPICS,
                        englishThemes().stream().flatMap(List::stream).toList())
                .flatMap(List::stream)
                .toList();
        Set<String> courseSlugs = StarterContent.COURSES.stream().map(StarterCourse::slug).collect(Collectors.toSet());

        assertThat(all).isNotEmpty();
        assertThat(all.size()).isGreaterThan(areas.size());
        assertThat(all.subList(all.size() - areas.size(), all.size()))
                .as("area topics appended in registry order")
                .containsExactlyElementsOf(areas);
        assertThat(all.stream().map(StarterTopic::slug).toList()).doesNotHaveDuplicates();
        assertThat(courseSlugs).contains("english-it", "java", "python", "javascript");
        for (StarterTopic topic : all) {
            if (topic.course() != StarterContent.SHARED) {
                assertThat(courseSlugs).as("course of %s", topic.slug()).contains(topic.course());
            }
        }
    }

    @Test
    void shouldRegisterTenEnglishThemesLastWithAtMostTenEnglishLessonsEach() {
        List<StarterTopic> all = StarterContent.TOPICS;
        List<List<StarterTopic>> themes = englishThemes();
        List<StarterTopic> themeTopics = themes.stream().flatMap(List::stream).toList();

        assertThat(themes).hasSize(10);
        assertThat(all.subList(all.size() - themeTopics.size(), all.size()))
                .as("English theme topics appended last in plan order")
                .containsExactlyElementsOf(themeTopics);
        for (List<StarterTopic> theme : themes) {
            // Each theme gets exactly ten lessons once filled (100 slugs in total); never more.
            assertThat(theme.size()).isLessThanOrEqualTo(10);
            for (StarterTopic topic : theme) {
                assertThat(topic.course()).as("course of %s", topic.slug()).isEqualTo("english-it");
            }
        }
        assertThat(themeTopics.size()).isLessThanOrEqualTo(100);
        assertThat(all.stream().map(StarterTopic::slug).toList())
                .as("slugs unique across StarterContent.TOPICS")
                .doesNotHaveDuplicates();
    }

    // The ten English theme lists in registry order. Callers touch StarterContent.TOPICS first.
    private static List<List<StarterTopic>> englishThemes() {
        List<StarterTopic> initFirst = StarterContent.TOPICS;
        assertThat(initFirst).isNotNull();
        return List.of(
                ContentEnglishMemory.TOPICS,
                ContentEnglishHardware.TOPICS,
                ContentEnglishSoftware.TOPICS,
                ContentEnglishNetwork.TOPICS,
                ContentEnglishDev.TOPICS,
                ContentEnglishCloud.TOPICS,
                ContentEnglishSecurity.TOPICS,
                ContentEnglishDatabase.TOPICS,
                ContentEnglishMobile.TOPICS,
                ContentEnglishSupport.TOPICS);
    }
}
