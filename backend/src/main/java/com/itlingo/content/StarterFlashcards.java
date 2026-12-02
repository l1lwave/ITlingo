package com.itlingo.content;

import java.util.List;

/**
 * Starter IT English word cards (ADR 0006). Texts are original.
 *
 * <p>To add a card, add one {@link StarterFlashcard} entry to {@link #CARDS}. A card's position is its
 * index in the list, so the list order is the order the learner sees. {@link ContentSeeder} inserts new
 * cards (by slug) into new and existing databases on the next start; texts of existing cards are never
 * overwritten, only a missing Russian meaning is filled.
 */
final class StarterFlashcards {

    /**
     * {@code course} is the slug of a course in {@link StarterContent#COURSES}; {@code slug} must be unique
     * across all cards. {@code term} and {@code example} are English; {@code meaning} is the English
     * explanation and {@code meaningRu} its Russian version.
     */
    record StarterFlashcard(String course, String slug, String term, String meaning, String meaningRu,
                            String example) {
    }

    private static final String ENGLISH_IT = "english-it";

    private StarterFlashcards() {
    }

    static final List<StarterFlashcard> CARDS = List.of(
            new StarterFlashcard(ENGLISH_IT, "to-deploy",
                    "to deploy",
                    "to put a new version of an application on a server so that users can use it",
                    "развернуть, выкатить: выложить новую версию приложения на сервер, чтобы ею могли пользоваться",
                    "We deploy the backend every Friday after the tests pass."),
            new StarterFlashcard(ENGLISH_IT, "a-bug",
                    "a bug",
                    "a mistake in a program that makes it behave in a wrong or unexpected way",
                    "баг, ошибка в программе, из-за которой она работает неправильно или неожиданно",
                    "I found a bug: the login button does nothing on mobile."),
            new StarterFlashcard(ENGLISH_IT, "pull-request",
                    "a pull request",
                    "a request to review your changes and merge them into the main branch",
                    "пулл-реквест: запрос на ревью ваших изменений и их слияние в основную ветку",
                    "Could you review my pull request before lunch?"));
}
