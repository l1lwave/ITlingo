package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

// Pure functions; checks the properties over many shuffle seeds instead of fixed orders.
class ExerciseShuffleTest {

    private static final List<BankWord> BANK = List.of(
            new BankWord("I", true), new BankWord("fixed", true), new BankWord("the", true),
            new BankWord("bug", true), new BankWord("fix", false), new BankWord("bugs", false));

    private static boolean isPermutation(int[] order, int size) {
        return Arrays.equals(Arrays.stream(order).sorted().toArray(), IntStream.range(0, size).toArray());
    }

    @Test
    void shouldReturnTheSameOrderForTheSameSeed() {
        assertThat(ExerciseShuffle.bankOrder(42L, BANK)).isEqualTo(ExerciseShuffle.bankOrder(42L, BANK));
        assertThat(ExerciseShuffle.leftOrder(42L, 5)).isEqualTo(ExerciseShuffle.leftOrder(42L, 5));
        assertThat(ExerciseShuffle.rightOrder(42L, 5)).isEqualTo(ExerciseShuffle.rightOrder(42L, 5));
    }

    @Test
    void shouldNeverShowTheCorrectWordsInSentenceOrder() {
        for (long id = 0; id < 500; id++) {
            int[] order = ExerciseShuffle.bankOrder(id, BANK);
            assertThat(isPermutation(order, BANK.size())).isTrue();
            List<String> shownCorrect = new ArrayList<>();
            for (int index : order) {
                if (BANK.get(index).isCorrect()) {
                    shownCorrect.add(BANK.get(index).getWord());
                }
            }
            assertThat(shownCorrect).as("question %d", id).isNotEqualTo(List.of("I", "fixed", "the", "bug"));
        }
    }

    @Test
    void shouldKeepAOneWordBankValid() {
        List<BankWord> bank = List.of(new BankWord("deploy", true), new BankWord("employ", false));

        int[] order = ExerciseShuffle.bankOrder(7L, bank);

        assertThat(isPermutation(order, 2)).isTrue();
    }

    @Test
    void shouldNeverShowAPartnerAtTheSamePositionOnBothSides() {
        for (int size = 2; size <= Question.MAX_PAIRS; size++) {
            for (long id = 0; id < 300; id++) {
                int[] left = ExerciseShuffle.leftOrder(id, size);
                int[] right = ExerciseShuffle.rightOrder(id, size);
                assertThat(isPermutation(left, size)).isTrue();
                assertThat(isPermutation(right, size)).isTrue();
                assertThat(left).as("left of %d/%d is not stored order", id, size)
                        .isNotEqualTo(IntStream.range(0, size).toArray());
                for (int i = 0; i < size; i++) {
                    assertThat(left[i]).as("position %d of %d/%d", i, id, size).isNotEqualTo(right[i]);
                }
            }
        }
    }

    @Test
    void shouldApplyAnOrderToAList() {
        assertThat(ExerciseShuffle.apply(new int[] {2, 0, 1}, List.of("a", "b", "c"))).containsExactly("c", "a", "b");
    }

    @Test
    void shouldGiveDifferentOrdersForDifferentSeedsOfTheSameSize() {
        java.util.Set<List<Integer>> orders = new java.util.HashSet<>();
        for (long seed = 0; seed < 20; seed++) {
            orders.add(Arrays.stream(ExerciseShuffle.rightOrder(seed, 6)).boxed().toList());
        }

        assertThat(orders).hasSizeGreaterThan(10);
    }
}
