package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EnumNameConverterTest {

    @Test
    void shouldStoreEveryQuestionTypeAsItsNameAndReadItBack() {
        QuestionTypeConverter converter = new QuestionTypeConverter();
        for (QuestionType type : QuestionType.values()) {
            String stored = converter.convertToDatabaseColumn(type);
            assertThat(stored).isEqualTo(type.name()).hasSizeLessThanOrEqualTo(16);
            assertThat(converter.convertToEntityAttribute(stored)).isSameAs(type);
        }
    }

    @Test
    void shouldStoreEveryDirectionAndCourseKindAsItsName() {
        TranslationDirectionConverter direction = new TranslationDirectionConverter();
        for (TranslationDirection d : TranslationDirection.values()) {
            assertThat(direction.convertToDatabaseColumn(d)).isEqualTo(d.name()).hasSizeLessThanOrEqualTo(8);
            assertThat(direction.convertToEntityAttribute(d.name())).isSameAs(d);
        }
        CourseKindConverter kind = new CourseKindConverter();
        for (CourseKind k : CourseKind.values()) {
            assertThat(kind.convertToDatabaseColumn(k)).isEqualTo(k.name()).hasSizeLessThanOrEqualTo(20);
            assertThat(kind.convertToEntityAttribute(k.name())).isSameAs(k);
        }
    }

    @Test
    void shouldMapNullToNull() {
        QuestionTypeConverter converter = new QuestionTypeConverter();
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void shouldRejectAnUnknownStoredValue() {
        assertThatThrownBy(() -> new QuestionTypeConverter().convertToEntityAttribute("ESSAY"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
