package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterCourse;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

// Checks the content registry of plan 2026-12-09-content-expansion: the area classes are appended to the
// original starter topics and every registered topic is valid. Needs no database.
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
                        ContentJavaInterview.TOPICS)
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
}
