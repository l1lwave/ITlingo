package com.itlingo.content;

import java.util.Arrays;
import java.util.List;

/**
 * Starter courses, topics and questions in English and Russian. Questions are original.
 * Option order is identical in both languages because the correct answer is stored as an index.
 *
 * <p>To add a topic to a course, add one {@link StarterTopic} entry to the {@code TOPICS} list of the matching
 * area class ({@link ContentEnglish}, {@link ContentPython}, {@link ContentJavaScript}, {@link ContentJavaBooks},
 * {@link ContentJavaInterview}); its first argument is the course slug from {@link #COURSES} (or
 * {@link #SHARED}). {@link #TOPICS} concatenates them. {@link ContentSeeder} inserts it, with its questions,
 * into new and existing databases on the next start.
 *
 * <p>Exercise types (ADR 0007): a plain {@code new StarterQuestion(...)} is a CHOICE question. A translation
 * exercise is one {@link StarterQuestion#translate} entry, a listening exercise one
 * {@link StarterQuestion#listen} entry (questions about the same passage each repeat its audio text).
 * ADR 0008 adds {@link StarterQuestion#wordBank}, {@link StarterQuestion#transcribe} and
 * {@link StarterQuestion#match}.
 */
final class StarterContent {

    /** Course of a shared programming topic: shown in every PROGRAMMING course after its own topics. */
    static final String SHARED = null;

    /** A starter course; its position is its index in {@link #COURSES}. */
    record StarterCourse(String slug, String title, String titleRu, CourseKind kind) {
    }

    /** {@code course} is the slug of a course in {@link #COURSES}, or {@link #SHARED}. */
    record StarterTopic(String course, String slug, String title, String titleRu, String description,
                        String descriptionRu, List<StarterQuestion> questions) {
    }

    /**
     * {@code direction} is used only by TRANSLATE and WORD_BANK, {@code acceptedAnswers} by TRANSLATE,
     * WORD_BANK and TRANSCRIBE, {@code audioText} by LISTEN and TRANSCRIBE, {@code decoys} by WORD_BANK and
     * {@code pairs} by MATCH. Use the six-argument constructor for CHOICE and the factories for the other types.
     */
    record StarterQuestion(String prompt, String promptRu, int correctIndex, String explanation,
                           String explanationRu, List<StarterOption> options, QuestionType type,
                           TranslationDirection direction, String audioText, List<String> acceptedAnswers,
                           List<String> decoys, List<StarterPair> pairs) {

        /** Prompt of every TRANSCRIBE question; the seeder tells them apart by their audio text. */
        static final String TRANSCRIBE_PROMPT = "Type what you hear";
        static final String TRANSCRIBE_PROMPT_RU = "Напишите, что услышали";

        /** A CHOICE question. */
        StarterQuestion(String prompt, String promptRu, int correctIndex, String explanation,
                        String explanationRu, List<StarterOption> options) {
            this(prompt, promptRu, correctIndex, explanation, explanationRu, options, QuestionType.CHOICE,
                    null, null, List.of(), List.of(), List.of());
        }

        /**
         * A TRANSLATE question. {@code source} is the sentence to translate (in the source language of
         * {@code direction}); it is shown in both UI languages, so there is no Russian prompt. 1 to 5
         * accepted answers; the first is the reference translation.
         */
        static StarterQuestion translate(TranslationDirection direction, String source, String explanation,
                                         String explanationRu, String... acceptedAnswers) {
            return new StarterQuestion(source, null, -1, explanation, explanationRu, List.of(),
                    QuestionType.TRANSLATE, direction, null, List.of(acceptedAnswers), List.of(), List.of());
        }

        /** A LISTEN question: a choice question about the English passage {@code audioText}. */
        static StarterQuestion listen(String audioText, String prompt, String promptRu, int correctIndex,
                                      String explanation, String explanationRu, List<StarterOption> options) {
            return new StarterQuestion(prompt, promptRu, correctIndex, explanation, explanationRu, options,
                    QuestionType.LISTEN, null, audioText, List.of(), List.of(), List.of());
        }

        /**
         * A WORD_BANK question (ADR 0008). {@code source} is the sentence to translate, shown in both UI
         * languages. The correct tiles are the words of the first accepted answer (punctuation at word edges
         * is dropped); {@code decoys} are 1 or 2 extra single words that are not in that answer. 1 to 5
         * accepted answers.
         */
        static StarterQuestion wordBank(TranslationDirection direction, String source, String explanation,
                                        String explanationRu, List<String> decoys, String... acceptedAnswers) {
            return new StarterQuestion(source, null, -1, explanation, explanationRu, List.of(),
                    QuestionType.WORD_BANK, direction, null, List.of(acceptedAnswers), List.copyOf(decoys),
                    List.of());
        }

        /**
         * A TRANSCRIBE question (ADR 0008): the client reads {@code audioText} aloud and the learner types it.
         * The accepted answers are {@code audioText} itself and then {@code variants} (other spellings that
         * also count, at most 4). The prompt is the fixed {@link #TRANSCRIBE_PROMPT}.
         */
        static StarterQuestion transcribe(String audioText, String explanation, String explanationRu,
                                          String... variants) {
            List<String> accepted = new java.util.ArrayList<>();
            accepted.add(audioText);
            accepted.addAll(List.of(variants));
            return new StarterQuestion(TRANSCRIBE_PROMPT, TRANSCRIBE_PROMPT_RU, -1, explanation, explanationRu,
                    List.of(), QuestionType.TRANSCRIBE, null, audioText, List.copyOf(accepted), List.of(),
                    List.of());
        }

        /**
         * A MATCH question (ADR 0008): 2 to 10 pairs, left and right texts each unique. For audio pairs the
         * client reads the left item aloud; nothing else is needed here.
         */
        static StarterQuestion match(String prompt, String promptRu, String explanation, String explanationRu,
                                     StarterPair... pairs) {
            return new StarterQuestion(prompt, promptRu, -1, explanation, explanationRu, List.of(),
                    QuestionType.MATCH, null, null, List.of(), List.of(), List.of(pairs));
        }

        List<String> optionTextsRu() {
            return options.stream().map(StarterOption::textRu).toList();
        }
    }

    /** {@code textRu} is null when the option is a technical term that is the same in both languages. */
    record StarterOption(String text, String textRu) {
    }

    /** One pair of a MATCH question, for example a term and its meaning. */
    record StarterPair(String left, String right) {
    }

    private StarterContent() {
    }

    /** Display order of the course switcher (ADR 0005). */
    static final List<StarterCourse> COURSES = List.of(
            new StarterCourse("java", "Java", "Java", CourseKind.PROGRAMMING),
            new StarterCourse("python", "Python", "Python", CourseKind.PROGRAMMING),
            new StarterCourse("javascript", "JavaScript", "JavaScript", CourseKind.PROGRAMMING),
            new StarterCourse("english-it", "English for IT", "Английский для IT", CourseKind.LANGUAGE));

    /** The English stand-up update shared by the three LISTEN questions of translate-and-listen. */
    private static final String TRANSLATE_AND_LISTEN_PASSAGE = "Yesterday I finished the search page and fixed "
            + "two small bugs in the filters. Today I am going to write tests for the payment service. "
            + "I am blocked because I still do not have access to the staging server, so I need help from "
            + "the DevOps team.";

    /** The original starter topics; their order and text never change (seeded databases rely on it). */
    private static final List<StarterTopic> BASE_TOPICS = List.of(
            new StarterTopic("java", "java",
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
            new StarterTopic(SHARED, "sql",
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
            new StarterTopic(SHARED, "networking",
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
            new StarterTopic(SHARED, "git",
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
                                            "git clone feature")))),
            new StarterTopic("python", "python-basics",
                    "Python Basics", "Основы Python",
                    "Core Python data types and operators that interviewers like to ask about.",
                    "Базовые типы данных и операторы Python, о которых часто спрашивают на собеседованиях.",
                    List.of(
                            new StarterQuestion(
                                    "Which statement about lists and tuples is correct?",
                                    "Какое утверждение о списках и кортежах верно?",
                                    1,
                                    "A list is mutable: you can append or change its items. A tuple is immutable, so its items cannot be replaced after creation.",
                                    "Список изменяемый: его элементы можно добавлять и менять. Кортеж неизменяемый, поэтому его элементы нельзя заменить после создания.",
                                    List.of(
                                            new StarterOption("A tuple can be modified in place, a list cannot",
                                                    "Кортеж можно изменить на месте, список нельзя"),
                                            new StarterOption("A list can be modified in place, a tuple cannot",
                                                    "Список можно изменить на месте, кортеж нельзя"),
                                            new StarterOption("Both are immutable and differ only in syntax",
                                                    "Оба неизменяемы и отличаются только синтаксисом"),
                                            new StarterOption("Both are mutable, but only tuples keep their order",
                                                    "Оба изменяемы, но только кортежи сохраняют порядок"))),
                            new StarterQuestion(
                                    "What does the `is` operator check?",
                                    "Что проверяет оператор `is`?",
                                    2,
                                    "`is` checks identity: both names must refer to the same object. `==` compares values, so two equal but different lists are == but not is.",
                                    "`is` проверяет идентичность: оба имени должны ссылаться на один и тот же объект. `==` сравнивает значения, поэтому два равных, но разных списка дают == True, а is — False.",
                                    List.of(
                                            new StarterOption("Whether two objects have equal values",
                                                    "Равны ли значения двух объектов"),
                                            new StarterOption("Whether two variables have the same type",
                                                    "Одинаковы ли типы двух переменных"),
                                            new StarterOption("Whether both names refer to the same object",
                                                    "Ссылаются ли оба имени на один и тот же объект"),
                                            new StarterOption("Whether the left operand is larger than the right",
                                                    "Больше ли левый операнд правого"))),
                            new StarterQuestion(
                                    "What does `*args` collect in a function definition?",
                                    "Что собирает `*args` в определении функции?",
                                    0,
                                    "`*args` gathers extra positional arguments into a tuple, while `**kwargs` gathers extra keyword arguments into a dict.",
                                    "`*args` собирает дополнительные позиционные аргументы в кортеж, а `**kwargs` собирает дополнительные именованные аргументы в словарь.",
                                    List.of(
                                            new StarterOption("All extra positional arguments, as a tuple",
                                                    "Все дополнительные позиционные аргументы, в виде кортежа"),
                                            new StarterOption("All extra keyword arguments, as a dict",
                                                    "Все дополнительные именованные аргументы, в виде словаря"),
                                            new StarterOption("Only the first positional argument",
                                                    "Только первый позиционный аргумент"),
                                            new StarterOption("A copy of the function's return value",
                                                    "Копию возвращаемого значения функции"))))),
            new StarterTopic("python", "python-functions",
                    "Python Functions", "Функции в Python",
                    "Function arguments, lambda expressions and generators.",
                    "Аргументы функций, выражения lambda и генераторы.",
                    List.of(
                            new StarterQuestion(
                                    "Why is a mutable default argument such as `def f(items=[])` risky?",
                                    "Почему изменяемое значение по умолчанию, например `def f(items=[])`, опасно?",
                                    2,
                                    "Default values are evaluated once, when the function is defined, so changes to the list persist between calls. Use None as the default and create the list inside the function.",
                                    "Значения по умолчанию вычисляются один раз, при определении функции, поэтому изменения списка сохраняются между вызовами. Используйте None по умолчанию и создавайте список внутри функции.",
                                    List.of(
                                            new StarterOption("Python creates a new empty list on every call, so nothing is shared",
                                                    "Python создаёт новый пустой список при каждом вызове, поэтому ничего не разделяется"),
                                            new StarterOption("The default list is copied from the global scope on every call",
                                                    "Список по умолчанию копируется из глобальной области видимости при каждом вызове"),
                                            new StarterOption("The default list is created once and shared between calls",
                                                    "Список по умолчанию создаётся один раз и разделяется между вызовами"),
                                            new StarterOption("Default arguments cannot be lists, so the function raises an error",
                                                    "Аргументы по умолчанию не могут быть списками, поэтому функция выдаёт ошибку"))),
                            new StarterQuestion(
                                    "What does a `lambda` expression create?",
                                    "Что создаёт выражение `lambda`?",
                                    1,
                                    "A lambda is a small anonymous function whose body is a single expression. Use def for anything that needs several statements or a name.",
                                    "lambda — это маленькая анонимная функция, тело которой состоит из одного выражения. Для более сложной логики и функций с именем используйте def.",
                                    List.of(
                                            new StarterOption("A class with a single method",
                                                    "Класс с единственным методом"),
                                            new StarterOption("An anonymous function defined by a single expression",
                                                    "Анонимную функцию, заданную одним выражением"),
                                            new StarterOption("A list comprehension that builds a sequence",
                                                    "Списковое включение, которое строит последовательность"),
                                            new StarterOption("A decorator that wraps another function",
                                                    "Декоратор, который оборачивает другую функцию"))),
                            new StarterQuestion(
                                    "What does a function that contains `yield` return when it is called?",
                                    "Что возвращает вызов функции, в теле которой есть `yield`?",
                                    3,
                                    "Calling such a function returns a generator, and its body runs step by step as each next value is requested with next() or a for loop.",
                                    "Вызов такой функции возвращает генератор, а её тело выполняется пошагово, когда запрашивается очередное значение через next() или цикл for.",
                                    List.of(
                                            new StarterOption("A list with all the yielded values",
                                                    "Список со всеми отданными значениями"),
                                            new StarterOption("The last yielded value only",
                                                    "Только последнее отданное значение"),
                                            new StarterOption("None, because yield ends the function at once",
                                                    "None, потому что yield сразу завершает функцию"),
                                            new StarterOption("A generator object that produces values on demand",
                                                    "Объект-генератор, который отдаёт значения по запросу"))))),
            new StarterTopic("javascript", "js-basics",
                    "JavaScript Basics", "Основы JavaScript",
                    "Equality, scope and types in JavaScript.",
                    "Равенство, области видимости и типы в JavaScript.",
                    List.of(
                            new StarterQuestion(
                                    "What is the difference between `===` and `==`?",
                                    "В чём разница между `===` и `==`?",
                                    0,
                                    "=== checks the value and the type without any conversion, while == converts the operands first. So 0 == '0' is true, but 0 === '0' is false.",
                                    "=== проверяет значение и тип без преобразования, а == сначала приводит операнды к одному типу. Поэтому 0 == '0' истинно, а 0 === '0' ложно.",
                                    List.of(
                                            new StarterOption("`===` compares value and type without converting types",
                                                    "`===` сравнивает значение и тип без преобразования типов"),
                                            new StarterOption("`==` compares value and type, while `===` converts types first",
                                                    "`==` сравнивает значение и тип, а `===` сначала преобразует типы"),
                                            new StarterOption("They always give the same result, and `==` is just a shorter form",
                                                    "Они всегда дают одинаковый результат, а `==` — просто короткая запись"),
                                            new StarterOption("`===` works only with objects, and `==` only with primitives",
                                                    "`===` работает только с объектами, а `==` только с примитивами"))),
                            new StarterQuestion(
                                    "Which statement about `var` compared with `let` and `const` is correct?",
                                    "Какое утверждение о `var` по сравнению с `let` и `const` верно?",
                                    2,
                                    "`var` is visible throughout the enclosing function, while `let` and `const` are visible only inside the nearest block `{ }`.",
                                    "`var` видна во всей окружающей функции, а `let` и `const` — только внутри ближайшего блока `{ }`.",
                                    List.of(
                                            new StarterOption("`var` is block-scoped, just like `let`",
                                                    "`var`, как и `let`, имеет блочную область видимости"),
                                            new StarterOption("`const` lets you reassign the variable but blocks changes to objects",
                                                    "`const` позволяет переприсваивать переменную, но запрещает менять объекты"),
                                            new StarterOption("`var` is function-scoped, while `let` and `const` are block-scoped",
                                                    "`var` имеет область видимости функции, а `let` и `const` — блочную"),
                                            new StarterOption("`let` and `const` are visible across the whole file, unlike `var`",
                                                    "`let` и `const` видны во всём файле, в отличие от `var`"))),
                            new StarterQuestion(
                                    "What does `typeof null` return?",
                                    "Что возвращает `typeof null`?",
                                    3,
                                    "`typeof null` returns 'object', a long-standing quirk of JavaScript kept for compatibility. Check for null with `=== null` instead.",
                                    "`typeof null` возвращает 'object' — давняя особенность JavaScript, сохранённая ради совместимости. Проверяйте null через `=== null`.",
                                    same("'undefined'", "'null'", "'boolean'", "'object'")))),
            new StarterTopic("javascript", "js-async",
                    "Async JavaScript", "Асинхронность в JS",
                    "Promises, await and the order of asynchronous code.",
                    "Промисы, await и порядок выполнения асинхронного кода.",
                    List.of(
                            new StarterQuestion(
                                    "What does a Promise represent?",
                                    "Что представляет собой Promise?",
                                    1,
                                    "A Promise describes the eventual result of an asynchronous operation: it is pending, then fulfilled with a value or rejected with an error.",
                                    "Promise описывает итог асинхронной операции: сначала он в состоянии pending, затем выполнен (fulfilled) со значением или отклонён (rejected) с ошибкой.",
                                    List.of(
                                            new StarterOption("A loop that repeats code until a condition is met",
                                                    "Цикл, который повторяет код, пока не выполнено условие"),
                                            new StarterOption("An object for a value or error that becomes available later",
                                                    "Объект для значения или ошибки, которые станут доступны позже"),
                                            new StarterOption("A synchronous function that blocks the event loop until it returns",
                                                    "Синхронную функцию, которая блокирует event loop до возврата"),
                                            new StarterOption("A type of variable that can hold only numbers",
                                                    "Тип переменной, который хранит только числа"))),
                            new StarterQuestion(
                                    "What happens if you use `await` in a regular script outside any async function?",
                                    "Что произойдёт, если использовать `await` в обычном скрипте вне async-функции?",
                                    0,
                                    "await can be used only inside an async function or at the top level of an ES module. A classic script that uses it elsewhere fails to parse with a SyntaxError.",
                                    "await можно использовать внутри async-функции или на верхнем уровне ES-модуля. Классический скрипт с await в другом месте не запустится: он выдаст SyntaxError при разборе.",
                                    List.of(
                                            new StarterOption("The script fails with a SyntaxError, because await needs an async function or an ES module",
                                                    "Скрипт завершится с SyntaxError, потому что await нужен внутри async-функции или в ES-модуле"),
                                            new StarterOption("It pauses the whole browser tab until the promise settles",
                                                    "Он приостанавливает всю вкладку браузера, пока промис не завершится"),
                                            new StarterOption("It is ignored and the code runs as if it were a normal call",
                                                    "Он игнорируется, и код выполняется как обычный вызов"),
                                            new StarterOption("It returns the promise itself, and the code continues synchronously",
                                                    "Он возвращает сам промис, и код продолжает выполняться синхронно"))),
                            new StarterQuestion(
                                    "In one script, `setTimeout(() => log('A'), 0)` and `Promise.resolve().then(() => log('B'))` run. Which value is logged first?",
                                    "В одном скрипте выполняются `setTimeout(() => log('A'), 0)` и `Promise.resolve().then(() => log('B'))`. Какое значение выведется первым?",
                                    2,
                                    "After the current script finishes, the microtask queue with promise callbacks is emptied before the next task, such as a timer callback. So B is logged first.",
                                    "После текущего скрипта очередь микрозадач с колбэками промисов выполняется раньше следующей задачи, например колбэка таймера. Поэтому первым выводится B.",
                                    List.of(
                                            new StarterOption("A, because a zero-delay timer runs before any other callback",
                                                    "A, потому что таймер с нулевой задержкой выполняется раньше любого другого колбэка"),
                                            new StarterOption("They are logged in the same task, in source order",
                                                    "Они выводятся в одной задаче, в порядке записи в коде"),
                                            new StarterOption("B, because promise callbacks run as microtasks before the next timer task",
                                                    "B, потому что колбэки промисов выполняются как микрозадачи раньше следующей задачи таймера"),
                                            new StarterOption("Neither, because the timer cancels the pending promise",
                                                    "Ни один, потому что таймер отменяет ожидающий промис"))))),
            new StarterTopic("english-it", "it-vocabulary",
                    "Core IT Vocabulary", "Базовая IT-лексика",
                    "English words that come up every day in software teams.",
                    "Английские слова, которые постоянно звучат в IT-командах.",
                    List.of(
                            new StarterQuestion(
                                    "What does “to deploy” mean?",
                                    "Что означает «to deploy»?",
                                    2,
                                    "“To deploy” means to put a new version of the software on a server so that users can access it.",
                                    "«To deploy» — это выкатить новую версию программы на сервер, чтобы пользователи могли ею пользоваться.",
                                    List.of(
                                            new StarterOption("To write tests before the feature code",
                                                    "Писать тесты до кода функции"),
                                            new StarterOption("To delete unused files from a repository",
                                                    "Удалять неиспользуемые файлы из репозитория"),
                                            new StarterOption("To release code to a server where users can use it",
                                                    "Выкатить код на сервер, где им пользуются"),
                                            new StarterOption("To review someone else's pull request in detail",
                                                    "Подробно проверить чужой pull request"))),
                            new StarterQuestion(
                                    "What does “a bug” mean?",
                                    "Что означает «a bug»?",
                                    1,
                                    "A bug is a defect in the code, while a feature is new functionality that users can use.",
                                    "«Bug» — это дефект в коде, а «feature» — новая функциональность, доступная пользователям.",
                                    List.of(
                                            new StarterOption("A new function that adds a feature for users",
                                                    "Новая функция, которая добавляет возможность для пользователей"),
                                            new StarterOption("An error in the code that makes the program behave incorrectly",
                                                    "Ошибка в коде, из-за которой программа работает неправильно"),
                                            new StarterOption("A planned change in the team's release schedule",
                                                    "Запланированное изменение в графике релизов команды"),
                                            new StarterOption("A short comment in the code that explains how it works",
                                                    "Короткий комментарий в коде, который объясняет его работу"))),
                            new StarterQuestion(
                                    "What is “legacy code”?",
                                    "Что такое «legacy code»?",
                                    3,
                                    "Legacy code is existing code that still runs in production, often with few tests or little documentation, so changing it is risky.",
                                    "«Legacy code» — это существующий код, который до сих пор работает в продакшене, часто с малым числом тестов и документации, поэтому менять его рискованно.",
                                    List.of(
                                            new StarterOption("Code written in the last week that has not been reviewed yet",
                                                    "Код, написанный за последнюю неделю и ещё не проверенный"),
                                            new StarterOption("Open-source code that anyone can copy without a license",
                                                    "Открытый код, который можно копировать без лицензии"),
                                            new StarterOption("Tests that run automatically before every release",
                                                    "Тесты, которые запускаются автоматически перед каждым релизом"),
                                            new StarterOption("Existing code that still runs in production and is risky to change",
                                                    "Существующий код, который работает в продакшене и который рискованно менять"))),
                            new StarterQuestion(
                                    "What does “to refactor” mean?",
                                    "Что означает «to refactor»?",
                                    0,
                                    "To refactor means to improve the structure and readability of code while its behavior stays the same.",
                                    "«To refactor» — это улучшить структуру и читаемость кода, сохранив его поведение.",
                                    List.of(
                                            new StarterOption("To restructure existing code without changing what it does",
                                                    "Переструктурировать существующий код, не меняя его поведения"),
                                            new StarterOption("To add a new feature to a finished product",
                                                    "Добавить новую функцию в готовый продукт"),
                                            new StarterOption("To delete a repository and create a new one",
                                                    "Удалить репозиторий и создать новый"),
                                            new StarterOption("To roll back a release after it has gone live",
                                                    "Откатить релиз после выхода в продакшен"))))),
            new StarterTopic("english-it", "it-teamwork",
                    "Teamwork and Git", "Команда и Git",
                    "English for pull requests, code reviews and planning.",
                    "Английский для pull request, код-ревью и планирования.",
                    List.of(
                            new StarterQuestion(
                                    "What is a “pull request”?",
                                    "Что такое «pull request»?",
                                    1,
                                    "A pull request (PR) asks teammates to review changes before they are merged into a target branch.",
                                    "«Pull request» (PR) — это запрос к коллегам проверить изменения перед слиянием в целевую ветку.",
                                    List.of(
                                            new StarterOption("A request to pull the latest code from the production server",
                                                    "Запрос на получение свежего кода с продакшен-сервера"),
                                            new StarterOption("A proposal to merge changes from one branch into another after review",
                                                    "Предложение слить изменения из одной ветки в другую после проверки"),
                                            new StarterOption("A command that deletes a branch from the remote repository",
                                                    "Команда, которая удаляет ветку из удалённого репозитория"),
                                            new StarterOption("A meeting where the team plans the next sprint",
                                                    "Встреча, на которой команда планирует следующий спринт"))),
                            new StarterQuestion(
                                    "What is a “code review”?",
                                    "Что такое «code review»?",
                                    3,
                                    "In a code review, teammates read the proposed changes, ask questions and suggest fixes before accepting them.",
                                    "При «code review» коллеги читают предложенные изменения, задают вопросы и предлагают правки до того, как их примут.",
                                    List.of(
                                            new StarterOption("Automatic tests that run on every commit",
                                                    "Автоматические тесты, которые запускаются на каждом коммите"),
                                            new StarterOption("A list of bugs that users reported in production",
                                                    "Список багов, о которых сообщили пользователи в продакшене"),
                                            new StarterOption("Rewriting the whole project in a new language",
                                                    "Переписывание всего проекта на новом языке"),
                                            new StarterOption("A check in which teammates read and comment on changes before they are accepted",
                                                    "Проверка, при которой коллеги читают изменения и оставляют комментарии до их принятия"))),
                            new StarterQuestion(
                                    "What does “to merge” mean in Git?",
                                    "Что означает «to merge» в Git?",
                                    0,
                                    "Merging combines the history and changes of one branch into another, for example when a pull request is accepted.",
                                    "«To merge» — это объединить историю и изменения одной ветки с другой, например при принятии pull request.",
                                    List.of(
                                            new StarterOption("To combine the changes of one branch with another branch",
                                                    "Объединить изменения одной ветки с другой веткой"),
                                            new StarterOption("To split one branch into two separate repositories",
                                                    "Разделить одну ветку на два отдельных репозитория"),
                                            new StarterOption("To undo the last commit but keep its files",
                                                    "Отменить последний коммит, но сохранить его файлы"),
                                            new StarterOption("To copy a repository to a new server",
                                                    "Скопировать репозиторий на новый сервер"))),
                            new StarterQuestion(
                                    "What does “an estimate” mean in team planning?",
                                    "Что означает «an estimate» в планировании команды?",
                                    2,
                                    "An estimate is the team's approximate judgment of the effort a task needs, often given in story points or hours.",
                                    "«An estimate» — это примерная оценка того, сколько усилий потребует задача; её часто выражают в story points или часах.",
                                    List.of(
                                            new StarterOption("A fixed deadline set by the client",
                                                    "Фиксированный срок, который установил заказчик"),
                                            new StarterOption("The final invoice for work already done",
                                                    "Итоговый счёт за уже выполненную работу"),
                                            new StarterOption("A rough judgment of how much effort a task will take",
                                                    "Примерная оценка того, сколько усилий потребует задача"),
                                            new StarterOption("A list of all bugs found in the last release",
                                                    "Список всех багов, найденных в последнем релизе"))))),
            new StarterTopic("english-it", "interview-english",
                    "Interview Phrases", "Фразы для собеседования",
                    "Ready English phrases for answering interview questions.",
                    "Готовые английские фразы для ответов на вопросы собеседования.",
                    List.of(
                            new StarterQuestion(
                                    "Which sentence correctly expresses “Я отвечал за бэкенд” in English?",
                                    "Какая фраза верно передаёт «Я отвечал за бэкенд» по-английски?",
                                    1,
                                    "“Be responsible for” is the natural phrase for owning an area of work. “Answer for” means being held accountable for a problem, so it is a false friend of «отвечать за».",
                                    "«Be responsible for» — естественное выражение для участка работы, за который вы отвечали. «Answer for» означает ответственность за проблему или провал, поэтому это ложный друг переводчика.",
                                    same("I answered for the backend.", "I was responsible for the backend.",
                                            "I was answering the backend.", "I did the backend responsibility.")),
                            new StarterQuestion(
                                    "Which phrase is the usual way to ask a candidate to introduce themselves?",
                                    "Какая фраза обычно используется, чтобы попросить кандидата рассказать о себе?",
                                    3,
                                    "“Tell me about yourself” is the standard opener in an interview, and “yourself” is always written as one word. “Tell me about you” sounds unnatural.",
                                    "«Tell me about yourself» — стандартное начало собеседования; «yourself» всегда пишется одним словом, а «Tell me about you» звучит неестественно.",
                                    same("Tell me about you.", "Tell me your self.", "Say me about yourself.",
                                            "Tell me about yourself.")),
                            new StarterQuestion(
                                    "Which answer is a good start when asked “What are your strengths?”",
                                    "С какого ответа хорошо начать на вопрос «What are your strengths?»",
                                    1,
                                    "A good answer names a real strength and supports it with a short example, instead of making an empty or boastful claim.",
                                    "Хороший ответ называет реальное сильное качество и подкрепляет его коротким примером, а не пустым или хвастливым заявлением.",
                                    same("I am the best developer I know.", "One of my strengths is writing clear, well-tested code.",
                                            "I have no real strengths, but I work hard.",
                                            "Strengths are not important, so I do not think about them.")),
                            new StarterQuestion(
                                    "What is a polite way to ask an interviewer to repeat a question?",
                                    "Какая вежливая фраза попросит интервьюера повторить вопрос?",
                                    2,
                                    "“Could you repeat the question, please?” is polite and clear, while short commands such as “Repeat it.” sound abrupt.",
                                    "«Could you repeat the question, please?» звучит вежливо и понятно, а короткие команды вроде «Repeat it.» в разговоре с интервьюером звучат резко.",
                                    same("Repeat it.", "Repeat the question, I did not catch it.",
                                            "Could you repeat the question, please?", "What? Say it again.")))),
            new StarterTopic("english-it", "translate-and-listen",
                    "Translate and Listen", "Перевод и аудирование",
                    "Translate short IT sentences and listen to a short stand-up update.",
                    "Переведите короткие IT-фразы и послушайте короткий отчёт о работе.",
                    List.of(
                            StarterQuestion.translate(TranslationDirection.RU_EN,
                                    "Я исправил баг в форме входа.",
                                    "“Fix a bug” is the natural collocation, and “login form” is the standard term. “I fixed” and “I've fixed” are both correct for a finished action.",
                                    "«Fix a bug» — естественное сочетание («исправить баг»), «login form» — стандартный термин. «I fixed» и «I've fixed» оба подходят для законченного действия.",
                                    "I fixed a bug in the login form.", "I fixed the bug in the login form.",
                                    "I've fixed a bug in the login form.", "I've fixed the bug in the login form."),
                            StarterQuestion.translate(TranslationDirection.EN_RU,
                                    "The release is planned for Friday.",
                                    "“Be planned for” is the natural way to say that a date is set. “Release” is the usual IT term; “planned” can also be rendered as «назначен».",
                                    "«Be planned for» — «запланирован на»; «релиз» — обычный IT-термин. «Назначен» и «планируется» тоже подходят по смыслу.",
                                    "Релиз запланирован на пятницу.", "Релиз назначен на пятницу.",
                                    "Выпуск запланирован на пятницу.", "Релиз планируется на пятницу."),
                            StarterQuestion.translate(TranslationDirection.RU_EN,
                                    "Можешь посмотреть мой пул-реквест?",
                                    "“Review a pull request” means to check someone's changes before they are merged. “Could you…?” is more polite than “Can you…?”; “look at” and “check” work for a quick look.",
                                    "«Review a pull request» — проверить чужие изменения перед слиянием. «Could you» звучит вежливее «Can you»; «look at» и «check» подходят для быстрого просмотра.",
                                    "Can you review my pull request?", "Could you review my pull request?",
                                    "Can you take a look at my pull request?",
                                    "Could you take a look at my pull request?",
                                    "Can you look at my pull request?"),
                            StarterQuestion.translate(TranslationDirection.EN_RU,
                                    "The tests failed after the merge.",
                                    "“Tests failed” corresponds to «тесты упали». «Не прошли» is a good alternative; “merge” is «слияние», and «мерж» is common in team speech.",
                                    "\"Tests failed\" — «тесты упали» в прошедшем времени. «Не прошли» — хороший вариант; «merge» — «слияние», а «мерж» часто звучит в речи команды.",
                                    "Тесты упали после слияния.", "Тесты упали после мержа.",
                                    "После слияния тесты упали.", "Тесты не прошли после слияния.",
                                    "Тесты упали после мерджа."),
                            StarterQuestion.listen(TRANSLATE_AND_LISTEN_PASSAGE,
                                    "What did the developer do yesterday?",
                                    "Что сделал разработчик вчера?",
                                    2,
                                    "The passage says: “Yesterday I finished the search page and fixed two small bugs in the filters.” The payment tests are planned for today, not done yesterday.",
                                    "В тексте сказано: «Yesterday I finished the search page and fixed two small bugs in the filters». Тесты для сервиса платежей запланированы на сегодня, а не сделаны вчера.",
                                    List.of(
                                            new StarterOption("wrote tests for the payment service",
                                                    "написал тесты для сервиса платежей"),
                                            new StarterOption("set up the staging server",
                                                    "настроил staging-сервер"),
                                            new StarterOption("finished the search page and fixed two bugs",
                                                    "закончил страницу поиска и исправил два бага"),
                                            new StarterOption("reviewed a pull request",
                                                    "проверил pull request"))),
                            StarterQuestion.listen(TRANSLATE_AND_LISTEN_PASSAGE,
                                    "What is the developer planning today?",
                                    "Что разработчик планирует сегодня?",
                                    0,
                                    "The passage says: “Today I am going to write tests for the payment service.”",
                                    "В тексте сказано: «Today I am going to write tests for the payment service».",
                                    List.of(
                                            new StarterOption("write tests for the payment service",
                                                    "написать тесты для сервиса платежей"),
                                            new StarterOption("finish the search page",
                                                    "закончить страницу поиска"),
                                            new StarterOption("fix bugs in the filters",
                                                    "исправить баги в фильтрах"),
                                            new StarterOption("deploy the release",
                                                    "выкатить релиз"))),
                            StarterQuestion.listen(TRANSLATE_AND_LISTEN_PASSAGE,
                                    "What is blocking the work?",
                                    "Что мешает работе?",
                                    3,
                                    "The passage says: “I am blocked because I still do not have access to the staging server.” The DevOps team can help with that.",
                                    "В тексте сказано: «I am blocked because I still do not have access to the staging server». С этим может помочь команда DevOps.",
                                    List.of(
                                            new StarterOption("failing tests",
                                                    "упавшие тесты"),
                                            new StarterOption("a bug in the filters",
                                                    "баг в фильтрах"),
                                            new StarterOption("a missing design",
                                                    "отсутствующий дизайн"),
                                            new StarterOption("no access to the staging server",
                                                    "нет доступа к staging-серверу"))))),
            new StarterTopic("english-it", "sound-and-fill",
                    "Sound and Blanks", "Слух и пропуски",
                    "Fill the gaps in short IT sentences and recognise common IT words by ear.",
                    "Заполните пропуски в коротких IT-фразах и узнайте распространённые IT-слова на слух.",
                    List.of(
                            new StarterQuestion(
                                    "Yesterday I ___ the login bug.",
                                    "Вчера я ___ баг входа.",
                                    1,
                                    "“Yesterday” is a past time marker, so the simple past “fixed” is needed for a finished action. “Fix” is the base form, and “fixing” or “fixes” do not fit here.",
                                    "«Yesterday» указывает на прошедшее время, поэтому нужна форма простого прошедшего «fixed». «Fix» — базовая форма, а «fixing» и «fixes» здесь не подходят.",
                                    same("fixing", "fixed", "fix", "fixes")),
                            new StarterQuestion(
                                    "The build has ___ since the last merge.",
                                    "Со времени последнего слияния сборка ___.",
                                    3,
                                    "“Has” is the auxiliary of the present perfect, so it must be followed by the past participle. The participle of “fail” is “failed”; “failing” and “fails” do not fit.",
                                    "«Has» — вспомогательный глагол present perfect, после него нужно причастие прошедшего времени. У «fail» это «failed»; «failing» и «fails» не подходят.",
                                    same("failing", "fail", "fails", "failed")),
                            new StarterQuestion(
                                    "Could you ___ my pull request before lunch?",
                                    "Не могли бы вы проверить мой пул-реквест до обеда?",
                                    2,
                                    "After “Could you”, the bare infinitive follows without “to”, so the base form “review” is correct. “Reviewed”, “reviewing” and “reviews” are not valid here.",
                                    "После «Could you» стоит инфинитив без «to», поэтому нужна базовая форма «review». «Reviewed», «reviewing» и «reviews» здесь грамматически не подходят.",
                                    same("reviewed", "reviewing", "review", "reviews")),
                            new StarterQuestion(
                                    "We have ___ the release to next week.",
                                    "Мы уже ___ релиз на следующую неделю.",
                                    1,
                                    "“Have” is the auxiliary of the present perfect, so the past participle “moved” is needed. “Move” and “moves” are not participles, and “moving” does not fit after “have”.",
                                    "«Have» — вспомогательный глагол present perfect, поэтому нужно причастие «moved». «Move» и «moves» не являются причастиями, а «moving» после «have» не подходит.",
                                    same("moving", "moved", "move", "moves")),
                            StarterQuestion.listen("ship",
                                    "What did you hear?",
                                    "Что вы услышали?",
                                    2,
                                    "In IT, “ship” means to release software to users, for example to production. “Sheep”, “sheet” and “shift” sound similar but mean different things.",
                                    "В IT «ship» означает выпустить программу пользователям, то есть выкатить в продакшен. «Sheep», «sheet» и «shift» звучат похоже, но означают другое: «овца», «лист» и «смена».",
                                    same("sheep", "sheet", "ship", "shift")),
                            StarterQuestion.listen("deploy",
                                    "What did you hear?",
                                    "Что вы услышали?",
                                    1,
                                    "In IT, “deploy” means to put a new version of software into a live environment. “Employ” means “hire”, “destroy” means “remove completely”, and “display” means “show”.",
                                    "В IT «deploy» означает развернуть новую версию программы в рабочей среде. «Employ» — «нанимать», «destroy» — «уничтожать», «display» — «показывать».",
                                    same("employ", "deploy", "destroy", "display")),
                            StarterQuestion.listen("commit",
                                    "What did you hear?",
                                    "Что вы услышали?",
                                    3,
                                    "In IT, “commit” means saving a set of changes into the version history of a project. “Comment”, “commute” and “combat” sound similar but mean different things.",
                                    "В IT «commit» означает сохранить набор изменений в истории версий проекта. «Comment» — комментарий, «commute» — ездить на работу, «combat» — бой.",
                                    same("comment", "commute", "combat", "commit")),
                            StarterQuestion.wordBank(TranslationDirection.RU_EN,
                                    "Я поменял название ветки.",
                                    "“Renamed” is the past simple of “rename”, which is a regular verb ending in “-ed”. “Rename” is the base form and does not fit a finished action in the past.",
                                    "«Renamed» — прошедшее время простого глагола «rename» с окончанием «-ed». «Rename» — базовая форма, она не подходит для законченного действия в прошлом.",
                                    List.of("rename", "a"),
                                    "I renamed the branch."),
                            StarterQuestion.wordBank(TranslationDirection.RU_EN,
                                    "Сборка прошла без ошибок.",
                                    "“Passed” is the past simple of “pass”, and the build “passed” when it finished without errors. “Failed” means the opposite, and “bugs” is a noun for defects.",
                                    "«Passed» — прошедшее время от «pass»: сборка прошла проверку. «Failed» означает обратное, а «bugs» — это «баги», то есть дефекты.",
                                    List.of("failed", "bugs"),
                                    "The build passed without errors."),
                            StarterQuestion.wordBank(TranslationDirection.RU_EN,
                                    "Нужно обновить документацию.",
                                    "The phrase “need to” is followed by the base form of the verb, so “update” is used. “Docs” is the common short form of “documentation”, and “a” does not belong in this sentence.",
                                    "После «need to» стоит базовая форма глагола, поэтому используется «update». «Docs» — распространённое сокращение от «documentation», а «a» в этой фразе не нужен.",
                                    List.of("bugs", "a"),
                                    "We need to update the docs."),
                            StarterQuestion.wordBank(TranslationDirection.EN_RU,
                                    "The deploy failed last night.",
                                    "“Failed” is the past simple of “fail”, so the sentence is about a finished event. “Deploy” means releasing a new version to a live environment, and “last night” is “прошлой ночью” in Russian.",
                                    "«Deploy» — выкатка новой версии в рабочую среду, «failed» — прошедшее время от «fail». «Last night» переводится как «прошлой ночью».",
                                    List.of("вчера", "успешно"),
                                    "Деплой упал прошлой ночью."),
                            StarterQuestion.wordBank(TranslationDirection.EN_RU,
                                    "The tests passed on staging.",
                                    "“Passed” is the past simple of “pass”. “Staging” is a test server that is close to production, and in Russian IT speech it is often called «стейджинг».",
                                    "«Passed» — прошедшее время от «pass». «Staging» — тестовая среда, близкая к продакшену, в русской IT-речи её часто называют «стейджинг».",
                                    List.of("упали", "вчера"),
                                    "Тесты прошли на стейджинге."),
                            StarterQuestion.transcribe("Please merge the branch.",
                                    "“Merge” means to combine the changes of one branch into another. After a review, the author is often asked to merge the branch.",
                                    "«Merge» — слить изменения одной ветки в другую. После ревью автора часто просят слить ветку."),
                            StarterQuestion.transcribe("The test is still red.",
                                    "In CI, “red” means that a test or a build failed, and “green” means that it passed. “Still” shows that the state has not changed.",
                                    "В CI «red» означает, что тест или сборка упали, а «green» — что они прошли. «Still» показывает, что состояние не изменилось."),
                            StarterQuestion.transcribe("Let us roll back the release.",
                                    "“Roll back” is a phrasal verb meaning to return to a previous version. The noun “rollback” is also common in IT, so both spellings are accepted.",
                                    "«Roll back» — фразовый глагол: вернуть к предыдущей версии. Существительное «rollback» тоже распространено, поэтому оба написания засчитываются.",
                                    "Let us rollback the release."),
                            StarterQuestion.match("Match each term to its definition.",
                                    "Соедините термин с определением.",
                                    "A merge combines the changes of two branches. A rollback restores an earlier version, and a hotfix is an urgent fix sent straight to production.",
                                    "Merge объединяет изменения двух веток. Rollback возвращает более раннюю версию, а hotfix — срочное исправление, которое сразу выкатывают в продакшен.",
                                    new StarterPair("merge", "combine changes from one branch into another"),
                                    new StarterPair("rollback", "return to a previous version"),
                                    new StarterPair("hotfix", "urgent fix sent straight to production"),
                                    new StarterPair("pull request", "a request to review and merge your changes")),
                            StarterQuestion.match("Match each term to its definition.",
                                    "Соедините термин с определением.",
                                    "A regression is a bug that appears after a change that used to work. A smoke test is a quick check of the main features, and a backlog is a list of planned tasks.",
                                    "Regression — баг, который появился после изменения, при котором всё работало. Smoke test — быстрая проверка основных функций, backlog — список запланированных задач.",
                                    new StarterPair("regression", "a bug that appears after a change that used to work"),
                                    new StarterPair("smoke test", "a quick check that the main features still work"),
                                    new StarterPair("backlog", "a list of planned tasks waiting to be done"),
                                    new StarterPair("stand-up", "a short daily meeting about progress and blockers")))));

    /**
     * All starter topics in learning order: the original topics first, then the expansion area classes
     * (plan 2026-12-09-content-expansion), then the ten English theme classes (plan
     * 2026-12-10-english-themes-100-lessons). Each content branch edits only its own class.
     */
    static final List<StarterTopic> TOPICS = concat(
            BASE_TOPICS,
            ContentEnglish.TOPICS,
            ContentPython.TOPICS,
            ContentJavaScript.TOPICS,
            ContentJavaBooks.TOPICS,
            ContentJavaInterview.TOPICS,
            ContentJavaInterviewSections.TOPICS,
            ContentJavaInterviewVideo.TOPICS,
            ContentJavaInterviewOffer.TOPICS,
            ContentEnglishMemory.TOPICS,
            ContentEnglishHardware.TOPICS,
            ContentEnglishSoftware.TOPICS,
            ContentEnglishNetwork.TOPICS,
            ContentEnglishDev.TOPICS,
            ContentEnglishCloud.TOPICS,
            ContentEnglishSecurity.TOPICS,
            ContentEnglishDatabase.TOPICS,
            ContentEnglishMobile.TOPICS,
            ContentEnglishSupport.TOPICS);

    @SafeVarargs
    private static List<StarterTopic> concat(List<StarterTopic>... lists) {
        return Arrays.stream(lists).flatMap(List::stream).toList();
    }

    /** Options that read the same in both languages; Russian is left null and falls back to English. */
    private static List<StarterOption> same(String... texts) {
        return Arrays.stream(texts).map(text -> new StarterOption(text, null)).toList();
    }
}
