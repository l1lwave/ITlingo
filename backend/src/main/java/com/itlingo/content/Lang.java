package com.itlingo.content;

import java.util.Locale;

/**
 * Content language requested by the client. Parsing is lenient: anything other than "ru"
 * (case-insensitive) means English, so a bad query parameter never causes an error.
 */
public enum Lang {
    EN,
    RU;

    /** Returns {@link #RU} for "ru" in any case (surrounding spaces ignored), otherwise {@link #EN}. */
    public static Lang parse(String value) {
        if (value == null || value.isBlank()) {
            return EN;
        }
        return "ru".equals(value.trim().toLowerCase(Locale.ROOT)) ? RU : EN;
    }

    /**
     * The single place for the content fallback rule: in Russian, return the Russian text unless it is
     * null or blank, in which case the English text is returned. In English, always the English text.
     */
    public String pick(String english, String russian) {
        if (this == RU && russian != null && !russian.isBlank()) {
            return russian;
        }
        return english;
    }
}
