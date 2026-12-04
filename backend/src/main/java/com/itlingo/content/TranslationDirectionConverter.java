package com.itlingo.content;

import jakarta.persistence.Converter;

/** Stores {@link TranslationDirection} as plain VARCHAR without a check constraint (see {@link EnumNameConverter}). */
@Converter
final class TranslationDirectionConverter extends EnumNameConverter<TranslationDirection> {

    TranslationDirectionConverter() {
        super(TranslationDirection.class);
    }
}
