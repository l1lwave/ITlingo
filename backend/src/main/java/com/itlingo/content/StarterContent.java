package com.itlingo.content;

import java.util.Arrays;
import java.util.List;

/**
 * Starter topics and questions in English and Russian. Questions are original.
 * Option order is identical in both languages because the correct answer is stored as an index.
 */
final class StarterContent {

    record StarterTopic(String slug, String title, String titleRu, String description, String descriptionRu,
                        List<StarterQuestion> questions) {
    }

    record StarterQuestion(String prompt, String promptRu, int correctIndex, String explanation,
                           String explanationRu, List<StarterOption> options) {

        List<String> optionTextsRu() {
            return options.stream().map(StarterOption::textRu).toList();
        }
    }

    /** {@code textRu} is null when the option is a technical term that is the same in both languages. */
    record StarterOption(String text, String textRu) {
    }

    private StarterContent() {
    }

    static final List<StarterTopic> TOPICS = List.of(
            new StarterTopic("java",
                    "Java Basics", "Основы Java",
                    "Core Java concepts often asked in junior interviews.",
                    "Ключевые концепции Java, о которых часто спрашивают на собеседованиях джунов.",
                    List.of(
                            new StarterQuestion(
                                    "Which keyword prevents a class from being subclassed?",
                                    "Какое ключевое слово запрещает наследоваться от класса?",
                                    2,
                                    "A class marked final cannot be extended. abstract requires subclasses; static is unrelated to inheritance.",
                                    "Класс, помеченный final, нельзя расширить. abstract, наоборот, требует подклассов, а static к наследованию не относится.",
                                    same("static", "abstract", "final", "private")),
                            new StarterQuestion(
                                    "What does the HashMap class guarantee about key uniqueness?",
                                    "Что класс HashMap гарантирует в отношении уникальности ключей?",
                                    1,
                                    "A HashMap stores at most one value per key: putting an existing key replaces its value.",
                                    "HashMap хранит не более одного значения на ключ: put с уже существующим ключом заменяет его значение.",
                                    List.of(
                                            new StarterOption("Keys may repeat and values are unique",
                                                    "Ключи могут повторяться, а значения уникальны"),
                                            new StarterOption("Each key maps to at most one value",
                                                    "Каждому ключу соответствует не более одного значения"),
                                            new StarterOption("Keys are kept in sorted order",
                                                    "Ключи хранятся в отсортированном порядке"),
                                            new StarterOption("Duplicate values are rejected",
                                                    "Повторяющиеся значения отклоняются"))))),
            new StarterTopic("sql",
                    "SQL", "SQL",
                    "Queries, joins and aggregation.",
                    "Запросы, соединения и агрегация.",
                    List.of(
                            new StarterQuestion(
                                    "Which clause filters rows after GROUP BY has been applied?",
                                    "Какая конструкция фильтрует строки после применения GROUP BY?",
                                    3,
                                    "HAVING filters groups after aggregation. WHERE filters individual rows before grouping.",
                                    "HAVING фильтрует группы после агрегации. WHERE фильтрует отдельные строки до группировки.",
                                    same("WHERE", "ORDER BY", "SELECT", "HAVING")),
                            new StarterQuestion(
                                    "Which join returns only rows that have matches in both tables?",
                                    "Какое соединение возвращает только строки, у которых есть совпадения в обеих таблицах?",
                                    0,
                                    "An INNER JOIN keeps only matching rows. LEFT JOIN keeps all rows from the left table.",
                                    "INNER JOIN оставляет только совпадающие строки. LEFT JOIN сохраняет все строки левой таблицы.",
                                    same("INNER JOIN", "LEFT JOIN", "RIGHT JOIN", "FULL OUTER JOIN")))),
            new StarterTopic("networking",
                    "Networking", "Сети",
                    "HTTP, DNS and TCP fundamentals.",
                    "Основы HTTP, DNS и TCP.",
                    List.of(
                            new StarterQuestion(
                                    "What does DNS do?",
                                    "Что делает DNS?",
                                    2,
                                    "DNS translates human-readable domain names into IP addresses.",
                                    "DNS преобразует понятные человеку доменные имена в IP-адреса.",
                                    List.of(
                                            new StarterOption("Encrypts web traffic", "Шифрует веб-трафик"),
                                            new StarterOption("Assigns IP addresses to devices",
                                                    "Назначает IP-адреса устройствам"),
                                            new StarterOption("Translates domain names into IP addresses",
                                                    "Преобразует доменные имена в IP-адреса"),
                                            new StarterOption("Routes packets between networks",
                                                    "Маршрутизирует пакеты между сетями"))),
                            new StarterQuestion(
                                    "Which HTTP status code means the resource was created?",
                                    "Какой код состояния HTTP означает, что ресурс создан?",
                                    1,
                                    "201 Created is returned after a successful POST that creates a resource. 200 means OK in general.",
                                    "201 Created возвращается после успешного POST, который создал ресурс. 200 означает просто OK.",
                                    same("200", "201", "204", "301")))),
            new StarterTopic("git",
                    "Git", "Git",
                    "Everyday version control questions.",
                    "Повседневные вопросы о контроле версий.",
                    List.of(
                            new StarterQuestion(
                                    "Which command creates a new branch and switches to it?",
                                    "Какая команда создаёт новую ветку и переключается на неё?",
                                    0,
                                    "git switch -c <name> (or git checkout -b <name>) creates and checks out a new branch.",
                                    "git switch -c <name> (или git checkout -b <name>) создаёт новую ветку и переключается на неё.",
                                    same("git switch -c feature", "git branch --delete feature", "git merge feature",
                                            "git clone feature")))));

    /** Options that read the same in both languages; Russian is left null and falls back to English. */
    private static List<StarterOption> same(String... texts) {
        return Arrays.stream(texts).map(text -> new StarterOption(text, null)).toList();
    }
}
