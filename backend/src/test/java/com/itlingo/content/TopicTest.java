package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TopicTest {

    @Test
    void shouldReturnRussianTitleAndDescriptionWhenLangIsRu() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции");

        assertThat(topic.title(Lang.RU)).isEqualTo("Основы Java");
        assertThat(topic.description(Lang.RU)).isEqualTo("Ключевые концепции");
    }

    @Test
    void shouldReturnEnglishTitleAndDescriptionWhenLangIsEn() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции");

        assertThat(topic.title(Lang.EN)).isEqualTo("Java Basics");
        assertThat(topic.description(Lang.EN)).isEqualTo("Core concepts");
    }

    @Test
    void shouldFallBackToEnglishTitleInRussianWhenTitleRuIsNull() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", null, "Ключевые концепции");

        assertThat(topic.title(Lang.RU)).isEqualTo("Java Basics");
        assertThat(topic.description(Lang.RU)).isEqualTo("Ключевые концепции");
    }

    @Test
    void shouldFallBackToEnglishDescriptionInRussianWhenDescriptionRuIsBlank() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "   ");

        assertThat(topic.title(Lang.RU)).isEqualTo("Основы Java");
        assertThat(topic.description(Lang.RU)).isEqualTo("Core concepts");
    }

    @Test
    void shouldFillBothMissingRussianFieldsAndReturnTwo() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");

        int filled = topic.fillMissingRussian("Основы Java", "Ключевые концепции");

        assertThat(filled).isEqualTo(2);
        assertThat(topic.getTitleRu()).isEqualTo("Основы Java");
        assertThat(topic.getDescriptionRu()).isEqualTo("Ключевые концепции");
    }

    @Test
    void shouldFillOnlyTheMissingFieldAndReturnOne() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", null, "Уже есть");

        int filled = topic.fillMissingRussian("Основы Java", "Другое описание");

        assertThat(filled).isEqualTo(1);
        assertThat(topic.getTitleRu()).isEqualTo("Основы Java");
        assertThat(topic.getDescriptionRu()).isEqualTo("Уже есть");
    }

    @Test
    void shouldNeverOverwriteExistingRussianFields() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Существующий", "Существующее");

        int filled = topic.fillMissingRussian("Новый", "Новое");

        assertThat(filled).isZero();
        assertThat(topic.getTitleRu()).isEqualTo("Существующий");
        assertThat(topic.getDescriptionRu()).isEqualTo("Существующее");
    }

    @Test
    void shouldNeverChangeEnglishTextWhenFillingRussian() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");

        topic.fillMissingRussian("Основы Java", "Ключевые концепции");

        assertThat(topic.getTitle()).isEqualTo("Java Basics");
        assertThat(topic.getDescription()).isEqualTo("Core concepts");
        assertThat(topic.getSlug()).isEqualTo("java");
    }

    @Test
    void shouldFillNothingWhenNewValuesAreNull() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");

        int filled = topic.fillMissingRussian(null, null);

        assertThat(filled).isZero();
        assertThat(topic.getTitleRu()).isNull();
        assertThat(topic.getDescriptionRu()).isNull();
    }

    @Test
    void shouldHaveNoCourseByDefault() {
        assertThat(new Topic("git", "Git", "Version control").getCourse()).isNull();
    }

    @Test
    void shouldLinkCourseOnlyWhenTopicHasNone() {
        Course java = new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0);
        Course python = new Course("python", "Python", "Python", CourseKind.PROGRAMMING, 1);
        Topic topic = new Topic("java", "Java Basics", "Core concepts");

        assertThat(topic.linkCourseIfMissing(java)).isTrue();
        assertThat(topic.linkCourseIfMissing(python)).isFalse();
        assertThat(topic.linkCourseIfMissing(null)).isFalse();
        assertThat(topic.getCourse()).isSameAs(java);
    }

    @Test
    void shouldSetPositionWhenMissingOrDifferentAndReportNoChangeWhenEqual() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");
        assertThat(topic.getPosition()).isNull();

        assertThat(topic.updatePosition(3)).isTrue();
        assertThat(topic.getPosition()).isEqualTo(3);
        assertThat(topic.updatePosition(3)).isFalse();
        assertThat(topic.updatePosition(1)).isTrue();
        assertThat(topic.getPosition()).isEqualTo(1);
        assertThat(topic.getTitle()).isEqualTo("Java Basics");
    }
}
