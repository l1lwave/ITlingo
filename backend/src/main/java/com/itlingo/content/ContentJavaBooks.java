package com.itlingo.content;

import java.util.Arrays;
import java.util.List;

/**
 * Expansion starter topics for the {@code java} course or the shared programming topics (PROGRAMMING).
 * Topics are added by the content branches listed in {@code docs/plan/2026-12-09-content-expansion.md},
 * ordered from basic to hard; the course argument of each topic is {@code "java"} or
 * {@link StarterContent#SHARED}.
 *
 * <p>{@link StarterContent#TOPICS} appends this list after the original topics. Read the list only through
 * {@link StarterContent#TOPICS}, never directly: StarterContent must be initialized first, otherwise the
 * class-initialization cycle between the two classes leaves this list null while TOPICS is built.
 */
final class ContentJavaBooks {

    static final List<StarterContent.StarterTopic> TOPICS = List.of(
            new StarterContent.StarterTopic("java", "java-first-steps",
                    "Java first steps: classes, objects, methods", "Первые шаги в Java: классы, объекты, методы",
                    "Classes and objects, fields, constructors, primitives, arrays, control flow and the main method.",
                    "Классы и объекты, поля, конструкторы, примитивы, массивы, управляющие конструкции и метод main.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is the difference between a class and an object?",
                                    "В чём разница между классом и объектом?",
                                    0,
                                    "A class is the blueprint that describes fields and methods. An object is a concrete instance created from that blueprint with new.",
                                    "Класс — это шаблон, который описывает поля и методы. Объект — конкретный экземпляр, созданный по этому шаблону оператором new.",
                                    List.of(
                                            opt("A class is a blueprint, and an object is an instance created from it",
                                                    "Класс — это шаблон, а объект — экземпляр, созданный по нему"),
                                            opt("An object is a blueprint, and a class is one stored value",
                                                    "Объект — это шаблон, а класс — одно сохранённое значение"),
                                            opt("They are two names for the same thing",
                                                    "Это два названия одного и того же"),
                                            opt("Classes exist only at runtime, objects only in source code",
                                                    "Классы существуют только во время выполнения, а объекты только в исходном коде"))),
                            new StarterContent.StarterQuestion(
                                    "Which members of a class store the data of one particular object?",
                                    "Какие члены класса хранят данные одного конкретного объекта?",
                                    3,
                                    "Each object gets its own copy of instance fields. Static methods and import statements do not belong to any single object.",
                                    "Каждый объект получает собственную копию полей экземпляра. Статические методы и инструкции import не принадлежат отдельному объекту.",
                                    List.of(
                                            opt("Static methods", "Статические методы"),
                                            opt("Import statements", "Инструкции import"),
                                            opt("The package declaration", "Объявление пакета"),
                                            opt("Instance fields", "Поля экземпляра"))),
                            new StarterContent.StarterQuestion(
                                    "What is a constructor?",
                                    "Что такое конструктор?",
                                    2,
                                    "A constructor has the class name and no return type. Java runs it once for each object created with new, and it sets up the initial state.",
                                    "У конструктора имя класса и нет возвращаемого типа. Java вызывает его один раз для каждого объекта, созданного через new, и он задаёт начальное состояние.",
                                    List.of(
                                            opt("A method that deletes an object when it is no longer used",
                                                    "Метод, который удаляет объект, когда тот больше не нужен"),
                                            opt("A field that stores the name of the class",
                                                    "Поле, которое хранит имя класса"),
                                            opt("A special method that runs when new creates an object",
                                                    "Особый метод, который выполняется, когда new создаёт объект"),
                                            opt("A keyword that imports another class",
                                                    "Ключевое слово, которое импортирует другой класс"))),
                            new StarterContent.StarterQuestion(
                                    "Which of these is a primitive type in Java?",
                                    "Какой из этих типов является примитивным в Java?",
                                    2,
                                    "int is a primitive that stores its value directly. String and Integer are classes, and int[] is an array object.",
                                    "int — примитив, который хранит значение напрямую. String и Integer — классы, а int[] — объект-массив.",
                                    code("String", "Integer", "int", "int[]")),
                            new StarterContent.StarterQuestion(
                                    "What is the value of `words.length` after `String[] words = new String[5];`?",
                                    "Чему равно `words.length` после `String[] words = new String[5];`?",
                                    1,
                                    "length is a field that holds the number of elements, here 5, with indices from 0 to 4. It has no parentheses because it is a field, not a method.",
                                    "length — это поле с количеством элементов, здесь 5, индексы идут от 0 до 4. Скобок после length нет, потому что это поле, а не метод.",
                                    code("4", "5", "0", "null")),
                            new StarterContent.StarterQuestion(
                                    "What does this print? `int n = 7; if (n > 10) { System.out.println(\"big\"); } else { System.out.println(\"small\"); }`",
                                    "Что выведет этот код? `int n = 7; if (n > 10) { System.out.println(\"big\"); } else { System.out.println(\"small\"); }`",
                                    1,
                                    "7 is not greater than 10, so the condition is false and the else branch runs.",
                                    "7 не больше 10, поэтому условие ложно и выполняется ветка else.",
                                    List.of(
                                            opt("big", "big"),
                                            opt("small", "small"),
                                            opt("big small", "big small"),
                                            opt("Nothing is printed", "Ничего не выводится"))),
                            new StarterContent.StarterQuestion(
                                    "What does this print? `int sum = 0; for (int i = 1; i <= 4; i++) { sum += i; } int k = 0; while (k < sum) { k += 5; } System.out.println(k);`",
                                    "Что выведет этот код? `int sum = 0; for (int i = 1; i <= 4; i++) { sum += i; } int k = 0; while (k < sum) { k += 5; } System.out.println(k);`",
                                    1,
                                    "The for loop makes sum = 1 + 2 + 3 + 4 = 10. The while loop adds 5 while k is below 10: k becomes 5, then 10, and the loop stops at 10.",
                                    "Цикл for даёт sum = 1 + 2 + 3 + 4 = 10. Цикл while прибавляет 5, пока k меньше 10: k становится 5, затем 10, и на 10 цикл останавливается.",
                                    code("4", "10", "15", "5")),
                            new StarterContent.StarterQuestion(
                                    "Which statement about a static method is correct?",
                                    "Какое утверждение о статическом методе верно?",
                                    1,
                                    "A static method belongs to the class, so you call it as ClassName.method(...) without creating an object. It cannot read the instance fields of a particular object.",
                                    "Статический метод принадлежит классу, поэтому его вызывают как ClassName.method(...) без создания объекта. Он не может читать поля конкретного объекта.",
                                    List.of(
                                            opt("It needs an object of the class before it can be called",
                                                    "Перед вызовом нужен объект этого класса"),
                                            opt("It can be called as ClassName.method(...) without creating an object",
                                                    "Его можно вызвать как ClassName.method(...) без создания объекта"),
                                            opt("It can read the instance fields of any object without one",
                                                    "Он может читать поля экземпляра любого объекта без объекта"),
                                            opt("It must be declared inside an interface",
                                                    "Его обязательно объявлять внутри интерфейса"))),
                            new StarterContent.StarterQuestion(
                                    "After `static int square(int x) { return x * x; }` and `int y = square(3) + 1;`, what is y?",
                                    "После `static int square(int x) { return x * x; }` и `int y = square(3) + 1;` чему равно y?",
                                    1,
                                    "square(3) returns 9, that value is used in the addition, and 9 + 1 = 10. A return statement hands a value back to the caller.",
                                    "square(3) возвращает 9, это значение участвует в сложении, и 9 + 1 = 10. Оператор return передаёт значение вызывающему коду.",
                                    List.of(
                                            opt("9", "9"),
                                            opt("10", "10"),
                                            opt("3", "3"),
                                            opt("The method returns nothing", "Метод ничего не возвращает"))),
                            new StarterContent.StarterQuestion(
                                    "Which declaration is the standard entry point of a Java console program?",
                                    "Какое объявление является стандартной точкой входа консольной программы на Java?",
                                    0,
                                    "The JVM looks for public static void main(String[] args). Without static, the launcher cannot call it without an object.",
                                    "JVM ищет метод public static void main(String[] args). Без static лаунчер не может вызвать его без объекта.",
                                    code("public static void main(String[] args)",
                                            "public void main()",
                                            "static int main(String args)",
                                            "public static main(String[] args)")))),
            new StarterContent.StarterTopic("java", "java-clean-names",
                    "Clean code: names and comments", "Чистый код: имена и комментарии",
                    "Intention-revealing names, misleading names, useful comments and dead code.",
                    "Имена, которые раскрывают намерение, вводящие в заблуждение имена, полезные комментарии и мёртвый код.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which name for a variable that counts the days since the last payment is the clearest?",
                                    "Какое имя для переменной, которая считает дни с последнего платежа, самое понятное?",
                                    1,
                                    "daysSinceLastPayment says what the value means. d and data1 hide the meaning, and tmp says only that the variable is temporary.",
                                    "daysSinceLastPayment говорит, что означает значение. d и data1 скрывают смысл, а tmp сообщает только то, что переменная временная.",
                                    code("d", "daysSinceLastPayment", "data1", "tmp")),
                            new StarterContent.StarterQuestion(
                                    "A variable named `accountList` holds a `Map<String, Account>`. What is the problem?",
                                    "Переменная с именем `accountList` хранит `Map<String, Account>`. В чём проблема?",
                                    1,
                                    "The name promises a List, so a reader expects index-based access. The name should match the real type or its meaning, for example accountsByLogin.",
                                    "Имя обещает List, и читатель ожидает доступ по индексу. Имя должно соответствовать реальному типу или смыслу, например accountsByLogin.",
                                    List.of(
                                            opt("Nothing, since List and Map are interchangeable",
                                                    "Ничего: List и Map взаимозаменяемы"),
                                            opt("The name suggests a List while the type is a Map, which misleads readers",
                                                    "Имя намекает на List, а тип — Map, и это вводит читателя в заблуждение"),
                                            opt("Account names should always be shorter",
                                                    "Имена классов Account должны быть короче"),
                                            opt("Collection names must end with the letter s",
                                                    "Имена коллекций должны заканчиваться на букву s"))),
                            new StarterContent.StarterQuestion(
                                    "Which name is the best for a boolean that is true when the account is locked?",
                                    "Какое имя лучше всего подходит для логической переменной, которая истинна, когда аккаунт заблокирован?",
                                    2,
                                    "A boolean name should read as a yes-or-no question. lock could be a verb or an object, and lockStatusCode suggests a number rather than true or false.",
                                    "Имя логической переменной должно читаться как вопрос «да или нет». lock может быть глаголом или объектом, а lockStatusCode намекает на число, а не на true или false.",
                                    code("lock", "accountFlag", "isAccountLocked", "lockStatusCode")),
                            new StarterContent.StarterQuestion(
                                    "Which comment adds the most value?",
                                    "Какой комментарий добавляет больше всего пользы?",
                                    1,
                                    "This comment records a reason that the code cannot show: the gateway's limit. The other comments repeat what the code already says.",
                                    "Этот комментарий фиксирует причину, которую код сам показать не может: лимит шлюза. Остальные повторяют то, что уже написано в коде.",
                                    List.of(
                                            opt("// increment i by one", "// увеличить i на единицу"),
                                            opt("// Retry limit is 3 because the payment gateway locks the card after 3 failed calls",
                                                    "// Лимит повторов 3: шлюз блокирует карту после 3 неудачных вызовов"),
                                            opt("// this is the constructor", "// это конструктор"),
                                            opt("// set name to name", "// присвоить name значение name"))),
                            new StarterContent.StarterQuestion(
                                    "A block of old code is commented out with the note 'might need later'. What is the best action?",
                                    "Блок старого кода закомментирован с пометкой «может пригодиться». Что лучше сделать?",
                                    1,
                                    "Version control already keeps every deleted line, so the commented block only adds noise. Restore it from history if it is needed.",
                                    "Система контроля версий и так хранит все удалённые строки, поэтому закомментированный блок только мешает. Если код понадобится, восстановите его из истории.",
                                    List.of(
                                            opt("Keep it commented out forever, so readers can see the history",
                                                    "Оставить закомментированным навсегда, чтобы читатели видели историю"),
                                            opt("Delete it, because version control keeps the history",
                                                    "Удалить: история сохранится в системе контроля версий"),
                                            opt("Move it into a new class without changing it",
                                                    "Перенести в новый класс без изменений"),
                                            opt("Turn it into a Javadoc comment",
                                                    "Превратить в Javadoc-комментарий"))),
                            new StarterContent.StarterQuestion(
                                    "A comment says `// checks if user is admin` above `if (u.getRole() == 2)`. What is the better fix?",
                                    "Над строкой `if (u.getRole() == 2)` стоит комментарий `// checks if user is admin`. Какое исправление лучше?",
                                    1,
                                    "A named constant such as ADMIN_ROLE explains the number in the code itself, so the comment is no longer needed. Comments should not compensate for unclear code.",
                                    "Именованная константа, например ADMIN_ROLE, объясняет число прямо в коде, поэтому комментарий становится не нужен. Комментарии не должны компенсировать непонятный код.",
                                    List.of(
                                            opt("Keep the comment and the number, and add a second comment",
                                                    "Оставить комментарий и число и добавить второй комментарий"),
                                            opt("Replace 2 with a named constant such as ADMIN_ROLE and remove the comment",
                                                    "Заменить 2 на именованную константу, например ADMIN_ROLE, и удалить комментарий"),
                                            opt("Delete the if statement, since it is unclear",
                                                    "Удалить условие, раз оно непонятно"),
                                            opt("Write the comment in capital letters",
                                                    "Написать комментарий заглавными буквами"))),
                            new StarterContent.StarterQuestion(
                                    "A codebase calls the same concept `customer` in one class, `client` in another and `user` in a third. Why is this a problem?",
                                    "В одном классе это называется `customer`, в другом `client`, в третьем `user`. Почему это проблема?",
                                    2,
                                    "Readers cannot tell at a glance whether the three words mean the same thing or three different things. Pick one term and use it everywhere.",
                                    "Читатель не может сразу понять, означают ли три слова одно и то же или три разных понятия. Выберите один термин и используйте его везде.",
                                    List.of(
                                            opt("Java compiles such code more slowly", "Java компилирует такой код медленнее"),
                                            opt("The Java Language Specification forbids synonyms",
                                                    "Спецификация языка Java запрещает синонимы"),
                                            opt("Readers cannot tell whether the three words mean the same concept",
                                                    "Читатель не может понять, означают ли три слова одно и то же понятие"),
                                            opt("Only public method names are affected",
                                                    "Затрагиваются только имена публичных методов"))),
                            new StarterContent.StarterQuestion(
                                    "Which method name best describes a method that returns the total price including tax?",
                                    "Какое имя метода лучше всего описывает метод, который возвращает итоговую цену с налогом?",
                                    2,
                                    "computeTotalPriceWithTax names both the result and the rule. process and doIt say nothing about the result, and calc is a cryptic abbreviation.",
                                    "computeTotalPriceWithTax называет и результат, и правило. process и doIt ничего не говорят о результате, а calc — непонятное сокращение.",
                                    code("calc", "process", "computeTotalPriceWithTax", "doIt")),
                            StarterContent.StarterQuestion.translate(TranslationDirection.RU_EN,
                                    "Имя переменной должно раскрывать её назначение.",
                                    "“Reveal its purpose” is the usual phrase for names that show intent. “Show its purpose” is also correct.",
                                    "«Reveal its purpose» — обычное выражение для имён, которые раскрывают намерение. «Show its purpose» тоже верно.",
                                    "A variable name should reveal its purpose",
                                    "The name of a variable should reveal its purpose",
                                    "A variable name should show its purpose"),
                            StarterContent.StarterQuestion.translate(TranslationDirection.EN_RU,
                                    "Comments should explain why, not what.",
                                    "“Why” and “what” are the key contrast here. “Explain” is rendered as “объяснять”.",
                                    "«Why» и «what» — главный контраст. «Explain» переводится как «объяснять».",
                                    "Комментарии должны объяснять, зачем, а не что",
                                    "Комментарии должны объяснять, почему, а не что"))),
            new StarterContent.StarterTopic("java", "java-clean-functions",
                    "Clean code: small functions and error handling", "Чистый код: маленькие функции и обработка ошибок",
                    "One responsibility per function, arguments, command-query separation, errors and duplication.",
                    "Одна ответственность у функции, аргументы, разделение команд и запросов, ошибки и дублирование.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "A method `saveOrder` validates the order, computes tax, writes it to the database and sends an email. What is the main problem?",
                                    "Метод `saveOrder` проверяет заказ, считает налог, записывает его в базу и отправляет письмо. В чём главная проблема?",
                                    0,
                                    "The method has several reasons to change, such as tax rules, storage and the email format. Split it into small functions, each with one responsibility.",
                                    "У метода несколько причин для изменения: правила налога, хранение и формат письма. Разделите его на маленькие функции, у каждой из которых одна ответственность.",
                                    List.of(
                                            opt("It has more than one reason to change, so it should be split",
                                                    "У него больше одной причины для изменения, и его нужно разделить"),
                                            opt("Saving to the database is always wrong inside any method",
                                                    "Запись в базу внутри любого метода всегда ошибка"),
                                            opt("The name saveOrder is too short",
                                                    "Имя saveOrder слишком короткое"),
                                            opt("A method with four steps cannot be compiled",
                                                    "Метод с четырьмя шагами нельзя скомпилировать"))),
                            new StarterContent.StarterQuestion(
                                    "Which method signature is the clearest for creating a user?",
                                    "Какая сигнатура метода самая понятная для создания пользователя?",
                                    1,
                                    "A single parameter object names every field at the call site and can grow without changing the signature. Long lists of unnamed strings and booleans are easy to mix up.",
                                    "Один объект-параметр называет каждое поле в месте вызова и может расти без изменения сигнатуры. Длинный список безымянных строк и логических значений легко перепутать.",
                                    code("createUser(String, String, boolean, int)",
                                            "createUser(NewUserRequest request)",
                                            "createUser(Object... args)",
                                            "createUser()")),
                            new StarterContent.StarterQuestion(
                                    "A method `render(boolean compact)` produces completely different output depending on `compact`. What is the cleaner design?",
                                    "Метод `render(boolean compact)` выдаёт совершенно разный результат в зависимости от `compact`. Какой дизайн чище?",
                                    1,
                                    "A flag argument means the method does two jobs. Two methods with clear names, such as renderCompact and renderFull, make each call self-explanatory.",
                                    "Флаг-аргумент означает, что метод делает две работы. Два метода с понятными именами, например renderCompact и renderFull, делают каждый вызов самопоясняющимся.",
                                    List.of(
                                            opt("Keep the flag, since a single argument is always fine",
                                                    "Оставить флаг: один аргумент всегда допустим"),
                                            opt("Split it into renderCompact() and renderFull()",
                                                    "Разделить на renderCompact() и renderFull()"),
                                            opt("Pass compact as a String such as \"yes\" or \"no\"",
                                                    "Передавать compact строкой «yes» или «no»"),
                                            opt("Add a third boolean flag for debugging",
                                                    "Добавить третий логический флаг для отладки"))),
                            new StarterContent.StarterQuestion(
                                    "Which method is the clearest example of mixing a command and a query?",
                                    "Какой метод лучше всего показывает смешение команды и запроса?",
                                    3,
                                    "nextTicket changes the counter and also returns a value, so a caller cannot read the number without changing state. A command should change state, and a query should only answer.",
                                    "nextTicket меняет счётчик и одновременно возвращает значение, поэтому нельзя узнать номер, не изменив состояние. Команда должна менять состояние, а запрос только отвечать.",
                                    code("int size()", "void add(Item item)", "String name()", "String nextTicket()")),
                            new StarterContent.StarterQuestion(
                                    "A method `findOrders` finds no matching orders. What should it return?",
                                    "Метод `findOrders` не нашёл подходящих заказов. Что ему вернуть?",
                                    1,
                                    "An empty list keeps the caller's code simple: it can loop or check size without a null check. Returning null moves the risk of a NullPointerException to every caller.",
                                    "Пустой список упрощает код вызывающей стороны: можно сразу перебирать его или проверять size без проверки на null. Возврат null переносит риск NullPointerException на каждого вызывающего.",
                                    List.of(
                                            opt("null, so the caller can test for it", "null, чтобы вызывающий код мог его проверить"),
                                            opt("An empty list", "Пустой список"),
                                            opt("An exception, always, even for an empty result",
                                                    "Исключение всегда, даже при пустом результате"),
                                            opt("The string \"none\"", "Строка «none»"))),
                            new StarterContent.StarterQuestion(
                                    "A method returns -1 when the file is missing, -2 when it is locked and 0 on success. What is the better design?",
                                    "Метод возвращает -1, если файла нет, -2, если он заблокирован, и 0 при успехе. Какой дизайн лучше?",
                                    1,
                                    "Specific exceptions separate the error path from the happy path and force callers to handle failures. Numeric codes are easy to ignore.",
                                    "Специфичные исключения отделяют путь ошибки от основного пути и заставляют вызывающий код обрабатывать сбои. Числовые коды легко проигнорировать.",
                                    List.of(
                                            opt("Keep the codes, since integers are faster to compare",
                                                    "Оставить коды: целые числа быстрее сравнивать"),
                                            opt("Throw specific exceptions, such as a missing-file and a locked-file exception",
                                                    "Бросать специфичные исключения, например для отсутствующего и заблокированного файла"),
                                            opt("Add more codes such as -3 and -4 for other errors",
                                                    "Добавить коды -3 и -4 для других ошибок"),
                                            opt("Print the error and return 0", "Вывести ошибку и вернуть 0"))),
                            new StarterContent.StarterQuestion(
                                    "Two methods contain the same three lines by coincidence, but they serve different business rules that may change separately. What should you do?",
                                    "Два метода содержат одинаковые три строки случайно, но решают разные бизнес-задачи, которые могут меняться независимо. Что делать?",
                                    2,
                                    "Duplication is a problem only when the copies must change together. Merging unrelated rules into one generic method with flags creates an abstraction that is harder to change.",
                                    "Дублирование — проблема, только если копии должны меняться вместе. Объединение несвязанных правил в один универсальный метод с флагами создаёт абстракцию, которую труднее менять.",
                                    List.of(
                                            opt("Merge them into one generic method with flags",
                                                    "Объединить в один универсальный метод с флагами"),
                                            opt("Move them into a shared base class right away",
                                                    "Сразу вынести в общий базовый класс"),
                                            opt("Keep them separate, because the duplication is accidental",
                                                    "Оставить отдельными: дублирование случайное"),
                                            opt("Delete one and rewrite the other as a lambda",
                                                    "Удалить один и переписать другой как лямбду"))),
                            new StarterContent.StarterQuestion(
                                    "A 60-line method parses input, validates it and prints a report. What is the first refactoring step?",
                                    "Метод на 60 строк разбирает ввод, проверяет его и печатает отчёт. Какой первый шаг рефакторинга?",
                                    0,
                                    "Extracting each step into a small, well-named method makes the parts testable and turns the top-level method into a readable list of steps. Comments or renaming alone do not reduce the responsibilities.",
                                    "Вынос каждого шага в маленький метод с понятным именем делает части проверяемыми, а главный метод — читаемым списком шагов. Комментарии или переименование сами по себе не уменьшают число обязанностей.",
                                    List.of(
                                            opt("Extract parsing, validation and printing into small, well-named methods",
                                                    "Вынести разбор, проверку и печать в маленькие методы с понятными именами"),
                                            opt("Add a comment above each block and keep the method as it is",
                                                    "Добавить комментарий над каждым блоком и оставить метод как есть"),
                                            opt("Rename the method to doEverything",
                                                    "Переименовать метод в doEverything"),
                                            opt("Move the whole body into a static initializer",
                                                    "Перенести всё тело в статический инициализатор"))),
                            new StarterContent.StarterQuestion(
                                    "Which method body keeps a single level of abstraction?",
                                    "В каком теле метода соблюдён один уровень абстракции?",
                                    1,
                                    "Each line is a step of the same high-level story. Raw SQL and string index arithmetic belong in lower-level functions, not next to the high-level steps.",
                                    "Каждая строка — шаг одной и той же высокоуровневой истории. Низкоуровневые SQL и арифметика индексов строк должны жить в отдельных функциях, а не рядом с высокоуровневыми шагами.",
                                    List.of(
                                            opt("Raw SQL text, string index arithmetic and a call to saveOrder in one body",
                                                    "SQL-текст, арифметика индексов строк и вызов saveOrder в одном теле"),
                                            opt("A call to validate(order), then price(order), then save(order)",
                                                    "Вызов validate(order), затем price(order), затем save(order)"),
                                            opt("Forty nested loops that each parse a different file",
                                                    "Сорок вложенных циклов, каждый из которых разбирает свой файл"),
                                            opt("An empty body with only a TODO comment",
                                                    "Пустое тело с одним комментарием TODO"))),
                            new StarterContent.StarterQuestion(
                                    "A try block holds the main logic, and its catch block logs the error and retries. What is the cleaner structure?",
                                    "В блоке try находится основная логика, а блок catch записывает ошибку и повторяет попытку. Какая структура чище?",
                                    2,
                                    "Moving the try body and the error handling into their own functions keeps the main method a readable sequence of steps and gathers error handling in one place.",
                                    "Вынос тела try и обработки ошибок в отдельные функции оставляет главный метод читаемой последовательностью шагов и собирает обработку ошибок в одном месте.",
                                    List.of(
                                            opt("Catch Exception at the top and ignore it",
                                                    "Ловить Exception наверху и игнорировать его"),
                                            opt("Put the whole method body inside try with no catch",
                                                    "Поместить всё тело метода в try без catch"),
                                            opt("Move the try body and the error handling into their own small functions",
                                                    "Вынести тело try и обработку ошибок в отдельные маленькие функции"),
                                            opt("Return null from every catch block",
                                                    "Возвращать null из каждого блока catch"))))));

    /** An option with an English text and its Russian text. */
    private static StarterContent.StarterOption opt(String text, String textRu) {
        return new StarterContent.StarterOption(text, textRu);
    }

    /** Options that are code or technical terms; Russian is left null and falls back to English. */
    private static List<StarterContent.StarterOption> code(String... texts) {
        return Arrays.stream(texts).map(text -> new StarterContent.StarterOption(text, null)).toList();
    }

    private ContentJavaBooks() {
    }
}
