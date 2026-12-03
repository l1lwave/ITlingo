package com.itlingo.content;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Grades a free-text answer against the accepted answers of a {@link QuestionType#TRANSLATE} question
 * (ADR 0007, point 2). Pure functions, no state.
 *
 * <p>Both sides are normalised ({@link #normalize}), split into words, and compared with a word-level
 * Levenshtein distance. For each accepted answer {@code score = 1 - distance / max(acceptedWords, 1)},
 * clamped to 0..1 and floored to an integer percent; the best accepted answer wins (ties: the first in
 * stored order). The answer passes at {@link #PASS_SCORE} % or more.
 */
final class AnswerGrader {

    /** Minimum score (percent) for a text answer to count as correct. */
    static final int PASS_SCORE = 80;

    /** Apostrophe-like characters, all removed so that "don’t", "don't" and "dont" are the same word. */
    private static final Pattern APOSTROPHES = Pattern.compile("['’‘`´ʼʹ′]");

    /** Double-quote-like characters, unified to '"' before punctuation is stripped. */
    private static final Pattern QUOTES = Pattern.compile("[“”„‟«»″]");

    /** Any punctuation (including '-', so "pull-request" equals "pull request"). */
    private static final Pattern PUNCTUATION = Pattern.compile("\\p{P}+");

    private static final Pattern SPACES = Pattern.compile("\\s+");

    private AnswerGrader() {
    }

    /** Result of grading: score in percent (0..100), whether it passes, and the closest accepted answer. */
    record Grade(int score, boolean passed, String expected) {
    }

    /**
     * Lowercases, unifies apostrophes (then removes them) and quotes, replaces {@code ё} with {@code е},
     * replaces punctuation with spaces and collapses whitespace. Null becomes an empty string.
     */
    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        // NFC first so that a decomposed "е + U+0308" becomes "ё" and is caught by the replacement below.
        String s = Normalizer.normalize(text, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
        s = s.replace('ё', 'е');
        s = APOSTROPHES.matcher(s).replaceAll("");
        s = QUOTES.matcher(s).replaceAll("\"");
        s = PUNCTUATION.matcher(s).replaceAll(" ");
        return SPACES.matcher(s).replaceAll(" ").trim();
    }

    static List<String> words(String text) {
        String normalized = normalize(text);
        return normalized.isEmpty() ? List.of() : List.of(normalized.split(" "));
    }

    /** Word-level Levenshtein distance (insert, delete, substitute one word each cost 1). */
    static int wordDistance(List<String> a, List<String> b) {
        int[] previous = new int[b.size() + 1];
        int[] current = new int[b.size() + 1];
        for (int j = 0; j <= b.size(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= a.size(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.size(); j++) {
                int substitution = previous[j - 1] + (a.get(i - 1).equals(b.get(j - 1)) ? 0 : 1);
                current[j] = Math.min(substitution, Math.min(previous[j] + 1, current[j - 1] + 1));
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.size()];
    }

    /** Score in percent of {@code answer} against one accepted answer. */
    static int score(String answer, String accepted) {
        List<String> acceptedWords = words(accepted);
        int distance = wordDistance(words(answer), acceptedWords);
        double ratio = 1.0 - (double) distance / Math.max(acceptedWords.size(), 1);
        double clamped = Math.max(0.0, Math.min(1.0, ratio));
        // Floor (with a small epsilon against binary rounding such as 0.8 * 100 = 79.999...) so that an
        // answer just below the threshold is never rounded up to a pass.
        return (int) Math.floor(clamped * 100 + 1e-9);
    }

    /**
     * Grades {@code answer} against every accepted answer and returns the best one. With no accepted
     * answers (broken data) the result is score 0, not passed, expected null.
     */
    static Grade grade(String answer, List<String> acceptedAnswers) {
        int bestScore = -1;
        String best = null;
        for (String accepted : acceptedAnswers) {
            int score = score(answer, accepted);
            if (score > bestScore) {
                bestScore = score;
                best = accepted;
            }
        }
        if (best == null) {
            return new Grade(0, false, null);
        }
        return new Grade(bestScore, bestScore >= PASS_SCORE, best);
    }
}
