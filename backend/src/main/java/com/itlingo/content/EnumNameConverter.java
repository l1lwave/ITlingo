package com.itlingo.content;

import jakarta.persistence.AttributeConverter;

/**
 * Stores an enum as its {@link Enum#name()} in a plain VARCHAR column (F5).
 *
 * <p>Why not {@code @Enumerated(EnumType.STRING)}: Hibernate 6 then adds {@code CHECK (col in (...))} to the
 * column on MySQL 8.0.16+ (or a native {@code ENUM(...)} type without {@code @JdbcTypeCode}). With
 * {@code ddl-auto: update} that constraint is never changed again, so a value added to the enum later makes
 * every insert of it fail. Since Hibernate 7 a column with an attribute converter gets such a check too, so the
 * constraints are switched off in {@link com.itlingo.NoCheckMySQLDialect}; the converter keeps the type VARCHAR.
 */
abstract class EnumNameConverter<E extends Enum<E>> implements AttributeConverter<E, String> {

    private final Class<E> type;

    protected EnumNameConverter(Class<E> type) {
        this.type = type;
    }

    @Override
    public String convertToDatabaseColumn(E value) {
        return value == null ? null : value.name();
    }

    /** @throws IllegalArgumentException for a value that is not a constant of the enum (corrupt data) */
    @Override
    public E convertToEntityAttribute(String value) {
        return value == null ? null : Enum.valueOf(type, value);
    }
}
