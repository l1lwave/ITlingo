package com.itlingo.content;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Grades a free-text answer against the accepted answers of a {@link QuestionType#TRANSLATE} question
 * (ADR 0007, point 2). Pure functions, no state.
 *
 * <p>Both sides are normalised ({@link #normalize}), split into words, and compared with a word-level
 * Levenshtein distance in which article edits ("a", "an", "the") cost 0.3 instead of 1. For each accepted
 * answer {@code score = 1 - distance / max(acceptedWords, 1)},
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

    /** English articles (after normalisation); errors in them are cheap (E4). */
    private static final Set<String> ARTICLES = Set.of("a", "an", "the");

    /** Edit costs in tenths of a word: an ordinary word edit costs 1, an article edit 0.3. */
    private static final int FULL_COST = 10;
    private static final int ARTICLE_COST = 3;

    private AnswerGrader() {
    }

    /**
     * Result of grading: score in percent (0..100), whether it passes, the closest accepted answer, and
     * whether the answer differs from that accepted answer only in article words (for the hint).
     */
    record Grade(int score, boolean passed, String expected, boolean articleOnly) {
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

    /**
     * Word-level weighted Levenshtein distance in words. Inserting, deleting or substituting a word costs 1,
     * except for {@link #ARTICLES}: inserting or deleting an article, or replacing one article with another,
     * costs {@code 0.3} (ADR 0007, E4). Equal words cost 0.
     */
    static double wordDistance(List<String> a, List<String> b) {
        return costTenths(a, b) / (double) FULL_COST;
    }

    /** Same as {@link #wordDistance} in integer tenths, so the score is computed without float drift. */
    private static int costTenths(List<String> a, List<String> b) {
        int[] previous = new int[b.size() + 1];
        int[] current = new int[b.size() + 1];
        for (int j = 1; j <= b.size(); j++) {
            previous[j] = previous[j - 1] + indelCost(b.get(j - 1));
        }
        for (int i = 1; i <= a.size(); i++) {
            String wordA = a.get(i - 1);
            current[0] = previous[0] + indelCost(wordA);
            for (int j = 1; j <= b.size(); j++) {
                int substitution = previous[j - 1] + substitutionCost(wordA, b.get(j - 1));
                int deletion = previous[j] + indelCost(wordA);
                int insertion = current[j - 1] + indelCost(b.get(j - 1));
                current[j] = Math.min(substitution, Math.min(deletion, insertion));
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.size()];
    }

    private static boolean isArticle(String word) {
        return ARTICLES.contains(word);
    }

    private static int indelCost(String word) {
        return isArticle(word) ? ARTICLE_COST : FULL_COST;
    }

    private static int substitutionCost(String x, String y) {
        if (x.equals(y)) {
            return 0;
        }
        return isArticle(x) && isArticle(y) ? ARTICLE_COST : FULL_COST;
    }

    /** Score in percent of {@code answer} against one accepted answer. */
    static int score(String answer, String accepted) {
        return score(words(answer), words(accepted));
    }

    private static int score(List<String> answerWords, List<String> acceptedWords) {
        int tenths = costTenths(answerWords, acceptedWords);
        double ratio = 1.0 - (double) tenths / (FULL_COST * Math.max(acceptedWords.size(), 1));
        double clamped = Math.max(0.0, Math.min(1.0, ratio));
        // Floor (with a small epsilon against binary rounding such as 0.8 * 100 = 79.999...) so that an
        // answer just below the threshold is never rounded up to a pass.
        return (int) Math.floor(clamped * 100 + 1e-9);
    }

    /**
     * True when the two word lists differ, but only in article words: removing every article from both
     * leaves equal lists.
     */
    static boolean differsOnlyInArticles(List<String> answerWords, List<String> acceptedWords) {
        if (answerWords.equals(acceptedWords)) {
            return false;
        }
        return withoutArticles(answerWords).equals(withoutArticles(acceptedWords));
    }

    private static List<String> withoutArticles(List<String> words) {
        return words.stream().filter(w -> !isArticle(w)).toList();
    }

    /**
     * Grades {@code answer} against every accepted answer and returns the best one. With no accepted
     * answers (broken data) the result is score 0, not passed, expected null.
     */
    static Grade grade(String answer, List<String> acceptedAnswers) {
        List<String> answerWords = words(answer);
        int bestScore = -1;
        String best = null;
        List<String> bestWords = List.of();
        for (String accepted : acceptedAnswers) {
            List<String> acceptedWords = words(accepted);
            int score = score(answerWords, acceptedWords);
            if (score > bestScore) {
                bestScore = score;
                best = accepted;
                bestWords = acceptedWords;
            }
        }
        if (best == null) {
            return new Grade(0, false, null, false);
        }
        return new Grade(bestScore, bestScore >= PASS_SCORE, best, differsOnlyInArticles(answerWords, bestWords));
    }
}
