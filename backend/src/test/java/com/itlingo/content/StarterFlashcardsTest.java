package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.itlingo.content.StarterContent.StarterCourse;
import com.itlingo.content.StarterFlashcards.StarterFlashcard;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Guards the starter cards so that adding one entry to StarterFlashcards.CARDS cannot break the seeder. */
class StarterFlashcardsTest {

    @Test
    void shouldHaveUniqueSlugs() {
        List<String> slugs = StarterFlashcards.CARDS.stream().map(StarterFlashcard::slug).toList();

        assertThat(slugs).doesNotHaveDuplicates();
    }

    @Test
    void shouldReferToAKnownStarterCourseFromEveryCard() {
        List<String> courseSlugs = StarterContent.COURSES.stream().map(StarterCourse::slug).toList();

        StarterFlashcards.CARDS.forEach(c -> assertThat(courseSlugs).as("course of %s", c.slug()).contains(c.course()));
    }

    @Test
    void shouldHaveEveryTextFilledAndWithinTheColumnLengths() {
        for (StarterFlashcard c : StarterFlashcards.CARDS) {
            assertThat(c.slug()).as("slug").isNotBlank().hasSizeLessThanOrEqualTo(100).matches("[a-z0-9-]+");
            assertThat(c.term()).as("term of %s", c.slug()).isNotBlank().hasSizeLessThanOrEqualTo(200);
            assertThat(c.meaning()).as("meaning of %s", c.slug()).isNotBlank().hasSizeLessThanOrEqualTo(500);
            assertThat(c.meaningRu()).as("meaningRu of %s", c.slug()).isNotBlank().hasSizeLessThanOrEqualTo(500);
            assertThat(c.example()).as("example of %s", c.slug()).isNotBlank().hasSizeLessThanOrEqualTo(500);
        }
    }

    @Test
    void shouldStartWithTheSampleCardsOfEnglishForIt() {
        assertThat(StarterFlashcards.CARDS).extracting(StarterFlashcard::slug)
                .startsWith("to-deploy", "a-bug", "pull-request");
        assertThat(StarterFlashcards.CARDS).allMatch(c -> c.course().equals("english-it"));
    }
}
