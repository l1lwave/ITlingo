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
                    "Could you review my pull request before lunch?"),
            new StarterFlashcard(ENGLISH_IT, "a-feature",
                    "a feature",
                    "a new piece of functionality that is added to a product",
                    "фича: новая функция или возможность продукта",
                    "The PDF export is a feature our users asked for last year."),
            new StarterFlashcard(ENGLISH_IT, "a-release",
                    "a release",
                    "a version of a product that is officially published for users",
                    "релиз: официальный выпуск версии продукта для пользователей",
                    "The team is planning the next release for Tuesday morning."),
            new StarterFlashcard(ENGLISH_IT, "legacy-code",
                    "legacy code",
                    "old code that still works but is hard to change, understand or test",
                    "легаси-код: старый код, который ещё работает, но его сложно менять, понимать и тестировать",
                    "Nobody wants to touch this legacy code because it has no tests."),
            new StarterFlashcard(ENGLISH_IT, "to-refactor",
                    "to refactor",
                    "to improve the structure of code without changing what it does",
                    "рефакторить: улучшать структуру кода, не меняя того, что он делает",
                    "Before I add the new payment method, I want to refactor this class."),
            new StarterFlashcard(ENGLISH_IT, "code-review",
                    "a code review",
                    "a check of someone else's code by a colleague before the code is merged",
                    "код-ревью: проверка чужого кода коллегой перед слиянием",
                    "I left five comments during the code review, mostly about naming."),
            new StarterFlashcard(ENGLISH_IT, "to-merge",
                    "to merge",
                    "to combine the changes of one branch with another branch",
                    "мержить, слить: объединить изменения одной ветки с другой",
                    "Once the review is approved, I will merge the branch into main."),
            new StarterFlashcard(ENGLISH_IT, "a-branch",
                    "a branch",
                    "a separate line of development in a version control system such as Git",
                    "ветка: отдельная линия разработки в системе контроля версий, например в Git",
                    "I created a branch to fix the login bug without touching main."),
            new StarterFlashcard(ENGLISH_IT, "a-commit",
                    "a commit",
                    "a saved set of code changes with a short description, in a version control system",
                    "коммит: сохранённый набор изменений в коде с коротким описанием",
                    "Please write a clear message for each commit so the history is easy to read."),
            new StarterFlashcard(ENGLISH_IT, "a-rollback",
                    "a rollback",
                    "returning a system to its previous version after a bad change",
                    "откат: возврат системы к предыдущей версии после неудачного изменения",
                    "The new release broke checkout, so we did a rollback within ten minutes."),
            new StarterFlashcard(ENGLISH_IT, "an-estimate",
                    "an estimate",
                    "a rough guess of how long a task will take",
                    "оценка (сроков): примерный расчёт того, сколько займёт задача",
                    "Can you give me an estimate for the new settings page by Friday?"),
            new StarterFlashcard(ENGLISH_IT, "a-deadline",
                    "a deadline",
                    "the last date or time by which a task must be done",
                    "дедлайн: крайний срок, к которому задача должна быть готова",
                    "The deadline for the API change is Thursday, so we need to start today."),
            new StarterFlashcard(ENGLISH_IT, "stand-up",
                    "a stand-up",
                    "a short daily team meeting about progress, plans and blockers",
                    "стендап: короткая ежедневная встреча команды о статусе работы и блокерах",
                    "At the stand-up, I said I was blocked by missing test data."),
            new StarterFlashcard(ENGLISH_IT, "backlog",
                    "a backlog",
                    "a list of planned tasks and features that have not been started yet",
                    "бэклог: список запланированных задач и фич, которые ещё не взяты в работу",
                    "We moved the export bug to the backlog, so it is not in this sprint."),
            new StarterFlashcard(ENGLISH_IT, "scalability",
                    "scalability",
                    "the ability of a system to handle more users or data without slowing down",
                    "масштабируемость: способность системы справляться с ростом нагрузки и данных",
                    "We need better scalability before the campaign brings many new users."),
            new StarterFlashcard(ENGLISH_IT, "latency",
                    "latency",
                    "the delay between sending a request and getting a response",
                    "латентность, задержка: время между запросом и ответом",
                    "The average latency of the search API doubled after the last release."),
            new StarterFlashcard(ENGLISH_IT, "edge-case",
                    "an edge case",
                    "an unusual or extreme situation that the code must still handle correctly",
                    "граничный случай: редкая или крайняя ситуация, которую код должен обработать правильно",
                    "Did we test the edge case where the user has no email address?"),
            new StarterFlashcard(ENGLISH_IT, "workaround",
                    "a workaround",
                    "a temporary way to avoid a problem until it is properly fixed",
                    "воркэраунд, костыль: временный обход проблемы до нормального исправления",
                    "We added a workaround for the timeout, but we still need a real fix."));
}
