package com.itlingo.content;

import jakarta.persistence.Converter;

/** Stores {@link CourseKind} as plain VARCHAR without a check constraint (see {@link EnumNameConverter}). */
@Converter
final class CourseKindConverter extends EnumNameConverter<CourseKind> {

    CourseKindConverter() {
        super(CourseKind.class);
    }
}
