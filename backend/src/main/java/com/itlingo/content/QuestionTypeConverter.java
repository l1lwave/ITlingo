package com.itlingo.content;

import jakarta.persistence.Converter;

/** Stores {@link QuestionType} as plain VARCHAR without a check constraint (see {@link EnumNameConverter}). */
@Converter
final class QuestionTypeConverter extends EnumNameConverter<QuestionType> {

    QuestionTypeConverter() {
        super(QuestionType.class);
    }
}
