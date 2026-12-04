package com.itlingo.content;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Deterministic shuffles of WORD_BANK tiles and MATCH sides (ADR 0008). Pure functions, no state.
 *
 * <p>The order depends only on the question's secret {@code shuffle_seed} (set from {@link
 * java.security.SecureRandom} when the seeder inserts the question, never sent to clients) and the list
 * size, so the server can rebuild exactly the order a client received when it grades a MATCH answer,
 * without storing anything per user. Knowing the question id and the source code is not enough to
 * recompute the order. Every order is an array {@code order} where {@code order[shownPosition] = storedIndex}.
 *
 * <p>A shuffle must not give the answer away by position, so a candidate permutation is rejected and the
 * next attempt is tried when:
 * <ul>
 *   <li>bank: the correct words appear in their sentence order (only checked when there are at least two
 *       different correct words);</li>
 *   <li>match: any shown left item has its partner at the same shown position on the right, or the left
 *       side is in stored order (only for two or more pairs).</li>
 * </ul>
 * After {@link #MAX_TRIES} rejected attempts the last candidate is used (practically unreachable).
 *
 * <p>The permutations use {@link Random} with a fixed (mixed) seed, whose algorithm is specified by the JDK,
 * and an own Fisher–Yates loop, so the order is stable across restarts and JVM versions.
 */
final class ExerciseShuffle {

    static final int MAX_TRIES = 64;

    private static final long GOLDEN = 0x9E3779B97F4A7C15L;
    private static final long BANK_SALT = 1;
    private static final long LEFT_SALT = 2;
    private static final long RIGHT_SALT = 3;

    private ExerciseShuffle() {
    }

    /** Shown order of the bank words of a question. */
    static int[] bankOrder(long seed, List<BankWord> words) {
        int[] candidate = permutation(seed, BANK_SALT, 0, words.size());
        if (!hasTwoDifferentCorrectWords(words)) {
            return candidate;
        }
        for (int attempt = 1; attempt < MAX_TRIES && correctWordsInSentenceOrder(candidate, words); attempt++) {
            candidate = permutation(seed, BANK_SALT, attempt, words.size());
        }
        return candidate;
    }

    /** Shown order of the left items of a MATCH question with {@code size} pairs. */
    static int[] leftOrder(long seed, int size) {
        int[] candidate = permutation(seed, LEFT_SALT, 0, size);
        for (int attempt = 1; attempt < MAX_TRIES && size > 1 && isIdentity(candidate); attempt++) {
            candidate = permutation(seed, LEFT_SALT, attempt, size);
        }
        return candidate;
    }

    /**
     * Shown order of the right items of a MATCH question with {@code size} pairs: no right item is shown at
     * the same position as its left partner in {@link #leftOrder}.
     */
    static int[] rightOrder(long seed, int size) {
        int[] left = leftOrder(seed, size);
        int[] candidate = permutation(seed, RIGHT_SALT, 0, size);
        for (int attempt = 1; attempt < MAX_TRIES && size > 1 && anyAligned(left, candidate); attempt++) {
            candidate = permutation(seed, RIGHT_SALT, attempt, size);
        }
        return candidate;
    }

    static <T> List<T> apply(int[] order, List<T> stored) {
        return Arrays.stream(order).mapToObj(stored::get).toList();
    }

    private static int[] permutation(long seed, long salt, int attempt, int size) {
        Random random = new Random(mix(seed * GOLDEN + salt * 1_000_003L + attempt));
        int[] order = new int[size];
        for (int i = 0; i < size; i++) {
            order[i] = i;
        }
        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int swap = order[i];
            order[i] = order[j];
            order[j] = swap;
        }
        return order;
    }

    /**
     * SplitMix64 finalizer. {@link Random} gives nearly the same first values for neighbouring seeds (its
     * first step is linear), so consecutive ids or attempts would shuffle alike without this mixing.
     */
    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static boolean isIdentity(int[] order) {
        for (int i = 0; i < order.length; i++) {
            if (order[i] != i) {
                return false;
            }
        }
        return true;
    }

    private static boolean anyAligned(int[] left, int[] right) {
        for (int i = 0; i < left.length; i++) {
            if (left[i] == right[i]) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTwoDifferentCorrectWords(List<BankWord> words) {
        return words.stream().filter(BankWord::isCorrect).map(BankWord::getWord).distinct().count() > 1;
    }

    /**
     * True when the correct words, read in shown order, spell the sentence (compared by text, so swapping two
     * equal words such as "the" still counts as the sentence order).
     */
    private static boolean correctWordsInSentenceOrder(int[] order, List<BankWord> words) {
        List<String> sentence = words.stream().filter(BankWord::isCorrect).map(BankWord::getWord).toList();
        List<String> shown = Arrays.stream(order)
                .mapToObj(words::get)
                .filter(BankWord::isCorrect)
                .map(BankWord::getWord)
                .toList();
        return shown.equals(sentence);
    }
}
