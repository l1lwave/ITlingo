package com.itlingo.content;

import java.util.Arrays;
import java.util.List;

/**
 * Java interview starter topics for the {@code java} course (PROGRAMMING), built from the 50-item source list.
 * One CHOICE question per source item that is not already asked by {@link ContentJavaInterview}; items that
 * repeat a fact from that class are skipped. The course argument of every topic is {@code "java"}.
 *
 * <p>{@link StarterContent#TOPICS} appends this list right after {@link ContentJavaInterview}. Read the list only
 * through {@link StarterContent#TOPICS}, never directly: StarterContent must be initialized first, otherwise the
 * class-initialization cycle between the two classes leaves this list null while TOPICS is built.
 */
final class ContentJavaInterviewSections {

    /** The ten Java interview topics built from the source list. The course is "java" for every topic. */
    static final List<StarterContent.StarterTopic> TOPICS = List.of(

            // 1. OOP basics: JDK/JRE/JVM, platform independence, OOP principles, final and static.
            new StarterContent.StarterTopic("java", "java-interview-oop-principles",
                    "OOP principles and the JVM", "Принципы ООП и JVM",
                    "JDK, JRE and JVM, platform independence, the four OOP principles, final and static.",
                    "JDK, JRE и JVM, независимость от платформы, четыре принципа ООП, final и static.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is the difference between the JDK, the JRE and the JVM?",
                                    "Чем отличаются JDK, JRE и JVM?",
                                    2,
                                    "The JVM executes bytecode. The JRE adds the standard libraries needed to run a program, and the JDK adds the compiler (javac) and development tools on top of the JRE.",
                                    "JVM выполняет байткод. JRE добавляет стандартные библиотеки для запуска программы, а JDK добавляет компилятор (javac) и средства разработки поверх JRE.",
                                    List.of(
                                            opt("The JVM is the development kit with the compiler; the JDK only runs programs",
                                                    "JVM — это комплект разработки с компилятором; JDK только запускает программы"),
                                            opt("The JRE is the compiler, the JDK is the runtime, and the JVM is the library set",
                                                    "JRE — это компилятор, JDK — среда выполнения, а JVM — набор библиотек"),
                                            opt("The JDK includes the compiler and tools plus the JRE, and the JRE includes the JVM and class libraries",
                                                    "JDK включает компилятор, инструменты и JRE, а JRE включает JVM и библиотеки классов"),
                                            opt("They are three names for the same program",
                                                    "Это три названия одной и той же программы"))),
                            new StarterContent.StarterQuestion(
                                    "Why is Java called platform independent?",
                                    "Почему Java называют независимой от платформы?",
                                    1,
                                    "javac compiles source code to bytecode, which does not depend on the CPU or the operating system. The JVM of each platform runs the same .class files, so one build works on Windows, Linux and macOS.",
                                    "javac компилирует исходный код в байткод, который не зависит от процессора и операционной системы. JVM каждой платформы выполняет одни и те же .class-файлы, поэтому одна сборка работает на Windows, Linux и macOS.",
                                    List.of(
                                            opt("The source code runs unchanged on any CPU without a JVM",
                                                    "Исходный код работает без изменений на любом процессоре без JVM"),
                                            opt("The compiler produces bytecode, and each platform's JVM runs that same bytecode",
                                                    "Компилятор создаёт байткод, а JVM каждой платформы выполняет этот же байткод"),
                                            opt("Every class is written in a neutral language that needs no compiler",
                                                    "Каждый класс написан на нейтральном языке, которому не нужен компилятор"),
                                            opt("The JVM is written in assembly, so it runs everywhere",
                                                    "JVM написана на ассемблере, поэтому работает везде"))),
                            new StarterContent.StarterQuestion(
                                    "Which set lists the four principles of object-oriented programming?",
                                    "Какой набор перечисляет четыре принципа объектно-ориентированного программирования?",
                                    2,
                                    "The four principles are encapsulation (hiding state behind methods), inheritance (reusing and extending a type), polymorphism (one interface, many implementations) and abstraction (exposing only the essential behaviour).",
                                    "Четыре принципа: инкапсуляция (скрытие состояния за методами), наследование (повторное использование и расширение типа), полиморфизм (один интерфейс, много реализаций) и абстракция (показ только существенного поведения).",
                                    List.of(
                                            opt("Encapsulation, serialization, polymorphism, abstraction",
                                                    "Инкапсуляция, сериализация, полиморфизм, абстракция"),
                                            opt("Inheritance, recursion, encapsulation, iteration",
                                                    "Наследование, рекурсия, инкапсуляция, итерация"),
                                            opt("Encapsulation, inheritance, polymorphism, abstraction",
                                                    "Инкапсуляция, наследование, полиморфизм, абстракция"),
                                            opt("Compilation, interpretation, inheritance, reflection",
                                                    "Компиляция, интерпретация, наследование, рефлексия"))),
                            new StarterContent.StarterQuestion(
                                    "What does final mean when it is applied to a method?",
                                    "Что означает final, когда его применяют к методу?",
                                    3,
                                    "A final method cannot be overridden: class Child extends Base { void run() {} } fails to compile when Base declares final void run(). A final variable can be assigned only once, and a final class cannot be extended.",
                                    "Финальный метод нельзя переопределить: class Child extends Base { void run() {} } не скомпилируется, если в Base объявлено final void run(). Финальная переменная присваивается только один раз, а финальный класс нельзя расширить.",
                                    List.of(
                                            opt("The method cannot be overloaded", "Метод нельзя перегрузить"),
                                            opt("The method is called only once", "Метод вызывается только один раз"),
                                            opt("The method runs in its own thread", "Метод выполняется в собственном потоке"),
                                            opt("Subclasses cannot override the method", "Подклассы не могут переопределить метод"))),
                            new StarterContent.StarterQuestion(
                                    "Which statement about a static field is correct?",
                                    "Какое утверждение о статическом поле верно?",
                                    1,
                                    "static belongs to the class, not to an object. The value is created with the class and shared by all instances, so it is accessed as Counter.total.",
                                    "static относится к классу, а не к объекту. Значение создаётся вместе с классом и разделяется всеми экземплярами, поэтому обращаться к нему нужно как Counter.total.",
                                    List.of(
                                            opt("Each object gets its own copy of the field",
                                                    "Каждый объект получает свою копию поля"),
                                            opt("There is one copy per class, shared by all of its instances",
                                                    "Есть одна копия на класс, которую разделяют все его экземпляры"),
                                            opt("It can be read only from the same package",
                                                    "Его можно читать только из того же пакета"),
                                            opt("It exists only after the first object of the class is created",
                                                    "Оно существует только после создания первого объекта класса"))))),

            // 2. Strings and boxing.
            new StarterContent.StarterTopic("java", "java-interview-basics-extra",
                    "Strings and boxing in depth", "Строки и боксинг подробнее",
                    "Why String is immutable and how unboxing a null value fails.",
                    "Почему String неизменяем и чем заканчивается распаковка null.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Why is String designed to be immutable?",
                                    "Почему String спроектирован неизменяемым?",
                                    0,
                                    "A string never changes after creation, so it can be shared safely between threads and used as a HashMap key. Its hash code is computed once and cached, and the string pool can reuse one object because of this guarantee.",
                                    "Строка не меняется после создания, поэтому её безопасно разделять между потоками и использовать как ключ HashMap. Hash code вычисляется один раз и кешируется, а пул строк может переиспользовать один объект именно благодаря этой гарантии.",
                                    List.of(
                                            opt("Strings can be shared safely between threads and used as keys, and their hash code can be cached",
                                                    "Строки можно безопасно разделять между потоками и использовать как ключи, а их hash code можно кешировать"),
                                            opt("String concatenation becomes faster than StringBuilder",
                                                    "Конкатенация строк становится быстрее, чем у StringBuilder"),
                                            opt("The JVM keeps every string on the thread stack",
                                                    "JVM хранит каждую строку в стеке потока"),
                                            opt("The Java language forbids changing any final class",
                                                    "Язык Java запрещает изменять любой final-класс"))),
                            new StarterContent.StarterQuestion(
                                    "What happens when this code runs? `Integer x = null; int y = x;`",
                                    "Что произойдёт при выполнении кода? `Integer x = null; int y = x;`",
                                    1,
                                    "Assigning an Integer to an int unboxes it by calling intValue(). On a null reference this throws NullPointerException, a common bug with values taken from maps or database results.",
                                    "Присваивание Integer переменной int распаковывает значение, вызывая intValue(). Для null это приводит к NullPointerException, частой ошибке при значениях из карт или результатов базы данных.",
                                    List.of(
                                            opt("y becomes 0", "y становится 0"),
                                            opt("A NullPointerException is thrown by the assignment to y",
                                                    "На присваивании y выбрасывается NullPointerException"),
                                            opt("y becomes null", "y становится null"),
                                            opt("The code does not compile", "Код не компилируется"))))),

            // 3. Collections in depth.
            new StarterContent.StarterTopic("java", "java-interview-collections-extra",
                    "Collections in depth", "Коллекции подробнее",
                    "The Collections Framework, how HashMap finds a bucket, and HashMap, TreeMap, HashSet and TreeSet.",
                    "Collections Framework, поиск корзины в HashMap, а также HashMap, TreeMap, HashSet и TreeSet.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is the Java Collections Framework?",
                                    "Что такое Java Collections Framework?",
                                    2,
                                    "It is a set of interfaces such as Collection, List, Set, Queue and Map, with implementations and algorithms in java.util. Code written against an interface can switch to another implementation without changes.",
                                    "Это набор интерфейсов Collection, List, Set, Queue и Map с реализациями и алгоритмами в java.util. Код, написанный для интерфейса, можно перевести на другую реализацию без изменений.",
                                    List.of(
                                            opt("A library of Swing components for desktop windows",
                                                    "Библиотека компонентов Swing для окон приложения"),
                                            opt("A set of classes used only for multithreading",
                                                    "Набор классов только для многопоточности"),
                                            opt("A unified set of interfaces (List, Set, Queue, Map) and their implementations",
                                                    "Единый набор интерфейсов (List, Set, Queue, Map) и их реализаций"),
                                            opt("A database driver that loads rows as collections",
                                                    "Драйвер базы данных, который загружает строки как коллекции"))),
                            new StarterContent.StarterQuestion(
                                    "How does HashMap find the bucket for a key?",
                                    "Как HashMap находит корзину для ключа?",
                                    3,
                                    "HashMap spreads the key's hashCode(), then uses it to choose an index in its internal table, whose size is a power of two. Only the keys in that bucket are compared with equals(). Since Java 8, long chains turn into trees.",
                                    "HashMap перемешивает hashCode() ключа и по нему выбирает индекс во внутренней таблице, размер которой является степенью двойки. С equals() сравниваются только ключи этой корзины. Начиная с Java 8, длинные цепочки превращаются в деревья.",
                                    List.of(
                                            opt("It sorts all keys and uses binary search on them",
                                                    "Сортирует все ключи и ищет по ним бинарным поиском"),
                                            opt("It scans every entry of one linked list",
                                                    "Перебирает все записи одного связного списка"),
                                            opt("It calls compareTo() to choose the bucket",
                                                    "Вызывает compareTo() для выбора корзины"),
                                            opt("It uses the hash to pick a bucket, then compares keys with equals() inside it",
                                                    "Использует hash для выбора корзины, а затем сравнивает ключи через equals() внутри неё"))),
                            new StarterContent.StarterQuestion(
                                    "Which statement about HashMap and TreeMap is correct?",
                                    "Какое утверждение о HashMap и TreeMap верно?",
                                    2,
                                    "HashMap does not keep keys in order and gives average O(1) get and put. TreeMap keeps keys sorted by their natural order or a Comparator with O(log n) operations, and it rejects null keys with natural ordering.",
                                    "HashMap не хранит ключи в порядке и даёт в среднем O(1) для get и put. TreeMap хранит ключи отсортированными по естественному порядку или Comparator с операциями O(log n), а null-ключ при естественном порядке запрещён.",
                                    List.of(
                                            opt("TreeMap keeps keys in insertion order",
                                                    "TreeMap хранит ключи в порядке добавления"),
                                            opt("HashMap keeps keys sorted by their natural order",
                                                    "HashMap хранит ключи отсортированными по естественному порядку"),
                                            opt("HashMap has no key order and average O(1) access; TreeMap keeps keys sorted with O(log n) access",
                                                    "У HashMap нет порядка ключей и средний доступ O(1); TreeMap хранит ключи отсортированными с доступом O(log n)"),
                                            opt("TreeMap allows null keys, while HashMap does not",
                                                    "TreeMap допускает null-ключи, а HashMap — нет"))),
                            new StarterContent.StarterQuestion(
                                    "How does HashSet differ from TreeSet?",
                                    "Чем HashSet отличается от TreeSet?",
                                    3,
                                    "HashSet is backed by a HashMap and relies on hashCode() and equals(). TreeSet is backed by a red-black tree, relies on compareTo() or a Comparator, and keeps its elements sorted.",
                                    "HashSet основан на HashMap и использует hashCode() и equals(). TreeSet основан на красно-чёрном дереве, использует compareTo() или Comparator и хранит элементы отсортированными.",
                                    List.of(
                                            opt("TreeSet allows duplicates, while HashSet does not",
                                                    "TreeSet допускает дубликаты, а HashSet — нет"),
                                            opt("HashSet keeps elements sorted by hashCode()",
                                                    "HashSet хранит элементы отсортированными по hashCode()"),
                                            opt("Both keep elements in insertion order",
                                                    "Оба хранят элементы в порядке добавления"),
                                            opt("HashSet has no order and uses hashCode(); TreeSet is sorted and uses compareTo() or a Comparator",
                                                    "HashSet не имеет порядка и использует hashCode(); TreeSet отсортирован и использует compareTo() или Comparator")))))

            ,
            // 4. Exceptions.
            new StarterContent.StarterTopic("java", "java-interview-exceptions",
                    "Exceptions in practice", "Исключения на практике",
                    "When try-with-resources closes a resource and why custom exceptions help.",
                    "Когда try-with-resources закрывает ресурс и зачем нужны собственные исключения.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "When does try-with-resources close a resource declared in its header?",
                                    "Когда try-with-resources закрывает ресурс, объявленный в заголовке?",
                                    1,
                                    "The compiler closes each resource when the try block ends, whether it finished normally or threw an exception. This happens before any catch or finally block of the same statement runs, and resources are closed in reverse order.",
                                    "Компилятор закрывает каждый ресурс при выходе из блока try, нормально или из-за исключения. Это происходит до выполнения catch или finally того же оператора, а ресурсы закрываются в обратном порядке.",
                                    List.of(
                                            opt("Only if the block finishes without an exception",
                                                    "Только если блок завершился без исключения"),
                                            opt("When the try block ends, normally or by an exception, before the catch and finally blocks run",
                                                    "Когда блок try завершается, нормально или из-за исключения, до выполнения catch и finally"),
                                            opt("After the finally block of the statement",
                                                    "После блока finally этого оператора"),
                                            opt("Only when the garbage collector finalizes the object",
                                                    "Только когда сборщик мусора финализирует объект"))),
                            new StarterContent.StarterQuestion(
                                    "Why create a custom exception class?",
                                    "Зачем создавать собственный класс исключения?",
                                    3,
                                    "A class such as InsufficientFundsException names a domain error, so callers can catch exactly that case and read extra fields. Extend Exception for recoverable failures the caller must handle, or RuntimeException for programming errors.",
                                    "Класс вроде InsufficientFundsException называет предметную ошибку, поэтому вызывающий код может перехватить именно этот случай и прочитать дополнительные поля. Наследуйте Exception для восстанавливаемых ошибок, которые вызывающий код обязан обработать, или RuntimeException для ошибок программирования.",
                                    List.of(
                                            opt("To make the program faster when an error happens",
                                                    "Чтобы программа работала быстрее при ошибке"),
                                            opt("To avoid catching any exception in the code",
                                                    "Чтобы не перехватывать никакие исключения в коде"),
                                            opt("Because the JDK forbids built-in exceptions in libraries",
                                                    "Потому что JDK запрещает встроенные исключения в библиотеках"),
                                            opt("To name a domain error and carry its own data, so callers can catch it specifically",
                                                    "Чтобы назвать предметную ошибку, хранить её данные и перехватывать её точно")))))

            ,
            // 5. Concurrency in depth.
            new StarterContent.StarterTopic("java", "java-interview-concurrency-extra",
                    "Threads and executors", "Потоки и исполнители",
                    "Thread versus Runnable, synchronized, deadlock avoidance and Future results.",
                    "Thread и Runnable, synchronized, предотвращение deadlock и результаты Future.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is the main practical advantage of Runnable over extending Thread?",
                                    "Какое главное практическое преимущество Runnable перед наследованием от Thread?",
                                    0,
                                    "Runnable separates the task from the thread that runs it, so the task can go to new Thread(task), an executor or a lambda. Java has single inheritance, so extending Thread blocks extending any other class.",
                                    "Runnable отделяет задачу от потока, который её выполняет, поэтому задачу можно передать в new Thread(task), в executor или в лямбду. В Java одиночное наследование, поэтому наследование от Thread не позволяет расширить другой класс.",
                                    List.of(
                                            opt("The task is separate from the thread, so the class can still extend another class and the task can go to an executor",
                                                    "Задача отделена от потока, поэтому класс может расширять другой класс, а задачу можно передать в executor"),
                                            opt("A Thread subclass runs its code faster than a Runnable",
                                                    "Наследник Thread выполняет код быстрее Runnable"),
                                            opt("A Runnable starts its own thread as soon as it is created",
                                                    "Runnable запускает свой поток сразу после создания"),
                                            opt("An ExecutorService accepts only Thread subclasses",
                                                    "ExecutorService принимает только наследников Thread"))),
                            new StarterContent.StarterQuestion(
                                    "What does a synchronized method or block guarantee?",
                                    "Что гарантирует synchronized-метод или блок?",
                                    2,
                                    "synchronized acquires the monitor of an object (or of the Class object for static methods) and releases it on exit, even when an exception is thrown. Only one thread holds that monitor at a time, and the release and acquire make earlier writes visible to the next thread. Example: synchronized (lock) { count++; }",
                                    "synchronized захватывает монитор объекта (или объекта Class для статических методов) и освобождает его при выходе, даже если выброшено исключение. Один монитор в каждый момент держит только один поток, а освобождение и захват делают прежние записи видимыми следующему потоку. Пример: synchronized (lock) { count++; }",
                                    List.of(
                                            opt("Automatic retries of the code when another thread changes the data",
                                                    "Автоматические повторы кода, если другой поток изменил данные"),
                                            opt("Each call runs on its own copy of the object",
                                                    "Каждый вызов работает со своей копией объекта"),
                                            opt("Mutual exclusion on one monitor, and visibility of changes to the next thread that takes the same monitor",
                                                    "Взаимное исключение на одном мониторе и видимость изменений для следующего потока, который берёт тот же монитор"),
                                            opt("A thread cannot throw an exception inside the block",
                                                    "Поток не может выбросить исключение внутри блока"))),
                            new StarterContent.StarterQuestion(
                                    "What is the most reliable way to avoid deadlock when several threads take the same two locks?",
                                    "Какой самый надёжный способ избежать deadlock, когда несколько потоков берут одни и те же две блокировки?",
                                    1,
                                    "Deadlock happens when thread A holds lock 1 and waits for lock 2, while thread B holds lock 2 and waits for lock 1. Acquiring the locks in one global order breaks this cycle. Lock.tryLock with a timeout is another option.",
                                    "Deadlock возникает, когда поток A держит блокировку 1 и ждёт блокировку 2, а поток B держит блокировку 2 и ждёт блокировку 1. Захват блокировок в едином общем порядке разрывает этот цикл. Другой вариант — Lock.tryLock с таймаутом.",
                                    List.of(
                                            opt("Call Thread.sleep() between the two lock acquisitions",
                                                    "Вызывать Thread.sleep() между двумя захватами блокировок"),
                                            opt("Acquire the locks in the same global order in every thread",
                                                    "Во всех потоках захватывать блокировки в одном общем порядке"),
                                            opt("Replace every lock with a volatile field",
                                                    "Заменить каждую блокировку полем volatile"),
                                            opt("Increase the thread pool size", "Увеличить размер пула потоков"))),
                            new StarterContent.StarterQuestion(
                                    "What does ExecutorService.submit(callable) return?",
                                    "Что возвращает ExecutorService.submit(callable)?",
                                    3,
                                    "submit() hands the task to the pool and returns at once with a Future<T>. Future.get() blocks until the result is ready, and if the task threw, get() throws ExecutionException with the original exception as its cause.",
                                    "submit() передаёт задачу пулу и сразу возвращает Future<T>. Future.get() ждёт готовности результата; если задача выбросила исключение, get() выбрасывает ExecutionException с исходным исключением в качестве причины.",
                                    List.of(
                                            opt("void, because submit never returns a value",
                                                    "void, потому что submit никогда ничего не возвращает"),
                                            opt("The Thread object that runs the task",
                                                    "Объект Thread, который выполняет задачу"),
                                            opt("The result T, blocking the caller until the task has finished",
                                                    "Результат T, блокируя вызывающий код до завершения задачи"),
                                            opt("A Future<T> that gives the result later through get()",
                                                    "Future<T>, из которого результат можно получить позже через get()")))))

            ,
            // 6. JVM memory and garbage collection in depth.
            new StarterContent.StarterTopic("java", "java-interview-jvm-extra",
                    "JVM memory and GC in depth", "Память JVM и GC подробнее",
                    "Metaspace, stop-the-world pauses and why finalize() is deprecated.",
                    "Metaspace, паузы stop-the-world и почему finalize() устарел.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Where does the JVM store class metadata, such as method and field information, since Java 8?",
                                    "Где JVM хранит метаданные классов, например информацию о методах и полях, начиная с Java 8?",
                                    0,
                                    "Metaspace replaced PermGen in Java 8. It lives in native memory outside the heap and grows as needed, so it is limited by the operating system unless -XX:MaxMetaspaceSize is set. Objects stay on the heap.",
                                    "Metaspace заменил PermGen в Java 8. Он находится в нативной памяти вне кучи и растёт по мере необходимости, поэтому ограничивается памятью операционной системы, если не задан -XX:MaxMetaspaceSize. Объекты по-прежнему находятся в куче.",
                                    List.of(
                                            opt("In Metaspace, a native-memory area outside the Java heap",
                                                    "В Metaspace, области нативной памяти вне кучи Java"),
                                            opt("In the old generation of the Java heap",
                                                    "В старом поколении кучи Java"),
                                            opt("In the stack of the main thread",
                                                    "В стеке главного потока"),
                                            opt("In PermGen, which Java 8 kept for metadata",
                                                    "В PermGen, который Java 8 оставила для метаданных"))),
                            new StarterContent.StarterQuestion(
                                    "What is a stop-the-world pause in garbage collection?",
                                    "Что такое пауза stop-the-world в сборке мусора?",
                                    2,
                                    "Some collection phases need a consistent view of object references, so the JVM suspends application threads at a safepoint while the collector works. Modern collectors such as G1 and ZGC shorten these pauses, but they do not remove them completely.",
                                    "Некоторые фазы сборки требуют согласованного вида ссылок между объектами, поэтому JVM приостанавливает потоки приложения в точке безопасности (safepoint). Современные сборщики, такие как G1 и ZGC, сокращают такие паузы, но полностью их не убирают.",
                                    List.of(
                                            opt("A pause in which the garbage collector deletes the JVM itself",
                                                    "Пауза, в которой сборщик мусора удаляет саму JVM"),
                                            opt("A pause in which only the GC threads stop, and the application keeps running",
                                                    "Пауза, в которой останавливаются только потоки GC, а приложение работает дальше"),
                                            opt("A pause in which the JVM suspends all application threads while the collector does part of its work",
                                                    "Пауза, в которой JVM приостанавливает все потоки приложения, пока сборщик выполняет часть работы"),
                                            opt("A pause that happens only when the heap is completely empty",
                                                    "Пауза, которая случается только тогда, когда куча полностью пуста"))),
                            new StarterContent.StarterQuestion(
                                    "Why is finalize() deprecated?",
                                    "Почему метод finalize() объявлен устаревшим?",
                                    1,
                                    "The garbage collector does not promise when, or even whether, finalize() runs, and exceptions thrown inside it are ignored. It was deprecated and in Java 18 was marked for removal. Release resources with try-with-resources or java.lang.ref.Cleaner instead.",
                                    "Сборщик мусора не гарантирует, когда и даже будет ли вызван finalize(), а исключения внутри него игнорируются. Метод был объявлен устаревшим, а в Java 18 помечен для удаления. Освобождайте ресурсы через try-with-resources или java.lang.ref.Cleaner.",
                                    List.of(
                                            opt("It runs only on the main thread, so it is too slow",
                                                    "Он выполняется только в главном потоке, поэтому слишком медленный"),
                                            opt("Its timing is not guaranteed, it may never run, and it adds GC overhead",
                                                    "Момент вызова не гарантирован, он может не выполниться никогда и добавляет нагрузку на GC"),
                                            opt("It conflicts with try-with-resources, which forbids calling it",
                                                    "Он конфликтует с try-with-resources, который запрещает его вызов"),
                                            opt("It can be called only from native code",
                                                    "Его можно вызвать только из нативного кода")))))

            ,
            // 7. Functional style.
            new StarterContent.StarterTopic("java", "java-interview-functional",
                    "Lambdas, streams and Optional", "Лямбды, стримы и Optional",
                    "Lambda expressions, lazy stream pipelines and the purpose of Optional.",
                    "Лямбда-выражения, ленивые конвейеры Stream и назначение Optional.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is a lambda expression in Java?",
                                    "Что такое лямбда-выражение в Java?",
                                    2,
                                    "A lambda is a short anonymous function that implements the single abstract method of a functional interface. Example: Comparator<String> byLength = (a, b) -> Integer.compare(a.length(), b.length());",
                                    "Лямбда — короткая анонимная функция, которая реализует единственный абстрактный метод функционального интерфейса. Пример: Comparator<String> byLength = (a, b) -> Integer.compare(a.length(), b.length());",
                                    List.of(
                                            opt("A method stored in a field of a class",
                                                    "Метод, который хранится в поле класса"),
                                            opt("A thread created by the lambda keyword",
                                                    "Поток, который создаёт ключевое слово lambda"),
                                            opt("A short anonymous function that implements a functional interface",
                                                    "Короткая анонимная функция, которая реализует функциональный интерфейс"),
                                            opt("A way to write a class without a constructor",
                                                    "Способ написать класс без конструктора"))),
                            new StarterContent.StarterQuestion(
                                    "Which statement about Stream operations is correct?",
                                    "Какое утверждение о операциях Stream верно?",
                                    0,
                                    "Intermediate operations such as filter() and map() only describe the work. The pipeline runs when a terminal operation such as toList() or collect() is called. A stream cannot be reused after that, and the source collection is not changed.",
                                    "Промежуточные операции, такие как filter() и map(), только описывают работу. Конвейер выполняется, когда вызывается терминальная операция, например toList() или collect(). После этого поток нельзя использовать повторно, а исходная коллекция не меняется.",
                                    List.of(
                                            opt("filter() and map() are lazy, and the pipeline runs only when a terminal operation such as toList() is called",
                                                    "filter() и map() ленивые: конвейер выполняется только при вызове терминальной операции, например toList()"),
                                            opt("filter() runs at once and returns a new List",
                                                    "filter() выполняется сразу и возвращает новый List"),
                                            opt("A stream can be reused after a terminal operation",
                                                    "Поток можно использовать повторно после терминальной операции"),
                                            opt("map() changes the elements of the original collection",
                                                    "map() меняет элементы исходной коллекции"))),
                            new StarterContent.StarterQuestion(
                                    "What is the main purpose of Optional<T>?",
                                    "Для чего в основном предназначен Optional<T>?",
                                    1,
                                    "Optional makes it visible in the return type that a value may be absent, so callers handle it with orElse, map or ifPresent. Do not use it for fields or parameters, and do not call get() without checking the value first.",
                                    "Optional делает видимым в типе возвращаемого значения, что значение может отсутствовать, поэтому вызывающий код обрабатывает его через orElse, map или ifPresent. Не используйте его для полей и параметров и не вызывайте get() без проверки.",
                                    List.of(
                                            opt("To replace null everywhere, so fields never hold null",
                                                    "Чтобы заменить null везде, чтобы поля никогда не содержали null"),
                                            opt("To make a possibly missing result explicit in a method's return type",
                                                    "Чтобы явно показать в типе возвращаемого значения, что результат может отсутствовать"),
                                            opt("To store a value in a thread-safe way",
                                                    "Чтобы хранить значение потокобезопасно"),
                                            opt("To cache a value until it expires",
                                                    "Чтобы кешировать значение до истечения срока")))))

            ,
            // 8. Database access.
            new StarterContent.StarterTopic("java", "java-interview-database",
                    "Databases and transactions", "Базы данных и транзакции",
                    "JDBC, safe queries with PreparedStatement and the ACID properties.",
                    "JDBC, безопасные запросы с PreparedStatement и свойства ACID.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is JDBC?",
                                    "Что такое JDBC?",
                                    3,
                                    "java.sql defines interfaces such as Connection, Statement and ResultSet. A vendor driver, for example MySQL Connector/J, implements them for one database, so the same code can work with different databases.",
                                    "java.sql определяет интерфейсы Connection, Statement и ResultSet. Драйвер производителя, например MySQL Connector/J, реализует их для конкретной базы данных, поэтому один и тот же код может работать с разными базами.",
                                    List.of(
                                            opt("A Java web framework for building REST controllers",
                                                    "Веб-фреймворк Java для REST-контроллеров"),
                                            opt("A build tool that downloads dependencies",
                                                    "Сборочный инструмент, который скачивает зависимости"),
                                            opt("A server that keeps SQL tables in memory",
                                                    "Сервер, который хранит SQL-таблицы в памяти"),
                                            opt("The standard Java API for running SQL and reading results, implemented by a driver for each database",
                                                    "Стандартный API Java для выполнения SQL и чтения результатов, который реализует драйвер для каждой базы данных"))),
                            new StarterContent.StarterQuestion(
                                    "Why is PreparedStatement safer than building a query by concatenating user input?",
                                    "Почему PreparedStatement безопаснее, чем составление запроса конкатенацией пользовательского ввода?",
                                    2,
                                    "PreparedStatement sends the SQL text and the parameter values separately, so input is always treated as data. Concatenating input into the SQL string lets an attacker inject their own SQL (SQL injection).",
                                    "PreparedStatement передаёт текст SQL и значения параметров отдельно, поэтому ввод всегда воспринимается как данные. Если вставлять ввод в строку SQL конкатенацией, злоумышленник может внедрить свой SQL (SQL-инъекция).",
                                    List.of(
                                            opt("It runs the query without needing a connection",
                                                    "Он выполняет запрос без подключения"),
                                            opt("It is the only statement that can read a ResultSet",
                                                    "Это единственный оператор, который может читать ResultSet"),
                                            opt("Parameters are sent apart from the SQL text, so input cannot change the query structure",
                                                    "Параметры передаются отдельно от текста SQL, поэтому ввод не может изменить структуру запроса"),
                                            opt("It escapes HTML in the returned rows",
                                                    "Он экранирует HTML в возвращаемых строках"))),
                            new StarterContent.StarterQuestion(
                                    "Which four properties does ACID describe for database transactions?",
                                    "Какие четыре свойства описывает ACID для транзакций базы данных?",
                                    3,
                                    "Atomicity: all changes happen or none do. Consistency: constraints hold after each commit. Isolation: concurrent transactions do not see each other's partial work. Durability: committed data survives a crash.",
                                    "Atomicity (атомарность): либо все изменения применяются, либо ни одно. Consistency (согласованность): ограничения выполняются после каждого коммита. Isolation (изолированность): параллельные транзакции не видят незавершённой работы друг друга. Durability (долговечность): зафиксированные данные переживают сбой.",
                                    same("Access, Caching, Indexing, Deletion",
                                            "Atomicity, Concurrency, Indexing, Durability",
                                            "Availability, Consistency, Isolation, Distribution",
                                            "Atomicity, Consistency, Isolation, Durability"))))

            ,
            // 9. Spring in depth.
            new StarterContent.StarterTopic("java", "java-interview-spring-extra",
                    "Spring annotations", "Аннотации Spring",
                    "The difference between @Bean and @Component, and what @Autowired does.",
                    "Разница между @Bean и @Component и назначение @Autowired.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which statement about @Bean and @Component is correct?",
                                    "Какое утверждение о @Bean и @Component верно?",
                                    2,
                                    "@Component goes on a class that component scanning finds and registers. @Bean goes on a method, usually in a @Configuration class, and the object that the method returns becomes a bean.",
                                    "@Component ставится на класс, который находит и регистрирует сканирование компонентов. @Bean ставится на метод, обычно в классе с @Configuration, а объект, который возвращает метод, становится бином.",
                                    List.of(
                                            opt("@Bean goes on a class, and @Component goes on a method",
                                                    "@Bean ставится на класс, а @Component — на метод"),
                                            opt("Both work only inside @Configuration classes",
                                                    "Оба работают только внутри классов @Configuration"),
                                            opt("@Component goes on a class found by scanning; @Bean goes on a method whose return value becomes a bean",
                                                    "@Component ставится на класс, который находит сканирование; @Bean ставится на метод, возвращаемое значение которого становится бином"),
                                            opt("@Bean turns the class into a REST controller",
                                                    "@Bean превращает класс в REST-контроллер"))),
                            new StarterContent.StarterQuestion(
                                    "What does @Autowired do?",
                                    "Что делает @Autowired?",
                                    3,
                                    "@Autowired marks an injection point in a constructor, field or setter. Spring finds a bean of the required type and passes it in. Since Spring 4.3 a single constructor is autowired without the annotation; if several beans match, use @Qualifier or @Primary.",
                                    "@Autowired отмечает место внедрения в конструкторе, поле или сеттере. Spring находит бин нужного типа и передаёт его. Начиная со Spring 4.3 единственный конструктор внедряется и без аннотации; если подходят несколько бинов, используйте @Qualifier или @Primary.",
                                    List.of(
                                            opt("It marks a class as a REST controller",
                                                    "Помечает класс как REST-контроллер"),
                                            opt("It makes the field static and shared between beans",
                                                    "Делает поле статическим и общим для бинов"),
                                            opt("It runs the method once after the bean is created",
                                                    "Запускает метод один раз после создания бина"),
                                            opt("It asks Spring to inject a matching bean into the annotated constructor, field or setter",
                                                    "Просит Spring внедрить подходящий бин в помеченный конструктор, поле или сеттер")))))

            ,
            // 10. Types and miscellaneous language features.
            new StarterContent.StarterTopic("java", "java-interview-types-misc",
                    "Enums, serialization, interfaces and records", "Enum, сериализация, интерфейсы и record",
                    "Enums, Serializable and serialVersionUID, default methods, List.remove overloads and records.",
                    "Enum, Serializable и serialVersionUID, default-методы, перегрузки List.remove и record.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which statement about enum in Java is correct?",
                                    "Какое утверждение об enum в Java верно?",
                                    0,
                                    "Each enum constant is a single instance created when the enum class is initialized. An enum can have fields, methods and a private constructor, and it can implement interfaces. Use EnumMap or EnumSet for collections of its constants.",
                                    "Каждая константа enum — один экземпляр, созданный при инициализации класса enum. У enum могут быть поля, методы и приватный конструктор, а также он может реализовывать интерфейсы. Для коллекций констант используйте EnumMap или EnumSet.",
                                    List.of(
                                            opt("An enum is a class with a fixed set of constant instances, and it can have fields, methods and a private constructor",
                                                    "enum — это класс с фиксированным набором констант-экземпляров, у него могут быть поля, методы и приватный конструктор"),
                                            opt("Enum constants can be created with new from any class",
                                                    "Константы enum можно создавать оператором new из любого класса"),
                                            opt("Enums cannot implement interfaces",
                                                    "Enum не может реализовывать интерфейсы"),
                                            opt("Enum constants can be compared only with equals(), because == is not allowed",
                                                    "Константы enum можно сравнивать только через equals(), потому что == запрещён"))),
                            new StarterContent.StarterQuestion(
                                    "What is serialVersionUID used for?",
                                    "Для чего используется serialVersionUID?",
                                    1,
                                    "During deserialization the JVM compares the UID in the stream with the UID of the class. If you do not declare one, the JVM computes it from the class structure, so a small change such as adding a method can make old data unreadable. Declare private static final long serialVersionUID = 1L to control compatibility.",
                                    "При десериализации JVM сравнивает UID из потока с UID класса. Если его не объявить, JVM вычисляет его по структуре класса, и небольшое изменение, например добавление метода, может сделать старые данные нечитаемыми. Объявите private static final long serialVersionUID = 1L, чтобы контролировать совместимость.",
                                    List.of(
                                            opt("It sets the maximum size of a serialized object",
                                                    "Задаёт максимальный размер сериализованного объекта"),
                                            opt("It identifies the class version, so deserialization can check that the stored data matches the class",
                                                    "Определяет версию класса, чтобы десериализация проверяла соответствие данных классу"),
                                            opt("It encrypts the serialized bytes",
                                                    "Шифрует сериализованные байты"),
                                            opt("It is a hash of the field values, updated on every save",
                                                    "Хеш значений полей, который обновляется при каждом сохранении"))),
                            new StarterContent.StarterQuestion(
                                    "What are default methods in interfaces (Java 8 and later) for?",
                                    "Для чего нужны default-методы в интерфейсах (Java 8 и новее)?",
                                    2,
                                    "A default method has a body, so an interface can gain a new method without breaking the classes that already implement it. Implementing classes may override it, and if two interfaces give the same default method, the class must override it.",
                                    "У default-метода есть тело, поэтому интерфейс можно дополнить новым методом, не ломая уже существующие классы-реализации. Класс может переопределить такой метод; если два интерфейса дают одинаковый default-метод, класс обязан его переопределить.",
                                    List.of(
                                            opt("They let an interface hold instance fields with state",
                                                    "Они позволяют интерфейсу хранить поля экземпляров с состоянием"),
                                            opt("They make an interface method visible only inside its package",
                                                    "Они делают метод интерфейса видимым только внутри пакета"),
                                            opt("They give an interface method a body, so new methods can be added without breaking existing implementations",
                                                    "Они дают методу интерфейса тело, поэтому новые методы можно добавлять без поломки существующих реализаций"),
                                            opt("They run automatically when the object is garbage collected",
                                                    "Они выполняются автоматически при сборке мусора объекта"))),
                            new StarterContent.StarterQuestion(
                                    "For List<Integer> list = new ArrayList<>(List.of(5, 7, 1)); what does list.remove(1) leave in the list?",
                                    "Что останется в списке List<Integer> list = new ArrayList<>(List.of(5, 7, 1)) после вызова list.remove(1)?",
                                    0,
                                    "The literal 1 is an int, so remove(int index) is chosen and removes the element at index 1, which is 7 here. To remove the value 1, call list.remove(Integer.valueOf(1)), which selects remove(Object).",
                                    "Литерал 1 имеет тип int, поэтому выбирается remove(int index) и удаляется элемент с индексом 1, то есть значение 7. Чтобы удалить значение 1, вызовите list.remove(Integer.valueOf(1)): так выбирается remove(Object).",
                                    List.of(
                                            opt("[5, 1] — the element at index 1 is removed",
                                                    "[5, 1] — удаляется элемент с индексом 1"),
                                            opt("[5, 7] — the value 1 is removed",
                                                    "[5, 7] — удаляется значение 1"),
                                            opt("[7, 1] — the first element is removed",
                                                    "[7, 1] — удаляется первый элемент"),
                                            opt("[5, 7, 1] — nothing is removed",
                                                    "[5, 7, 1] — ничего не удаляется"))),
                            new StarterContent.StarterQuestion(
                                    "What is a record in Java?",
                                    "Что такое record в Java?",
                                    1,
                                    "record Point(int x, int y) {} generates a final class with private final fields, a canonical constructor, accessors x() and y(), and equals, hashCode and toString based on the components. Records were previewed in Java 14 and became standard in Java 16.",
                                    "record Point(int x, int y) {} создаёт final-класс с приватными final-полями, каноническим конструктором, методами доступа x() и y() и equals, hashCode и toString, построенными по компонентам. Records были превью в Java 14 и стали стандартом в Java 16.",
                                    List.of(
                                            opt("A mutable bean whose setters are generated by the compiler",
                                                    "Изменяемый бин, сеттеры которого генерирует компилятор"),
                                            opt("A class that carries data: final fields, accessors, equals, hashCode and toString are generated from its components",
                                                    "Класс-носитель данных: final-поля, методы доступа, equals, hashCode и toString генерируются по компонентам"),
                                            opt("A Java package used to store database rows",
                                                    "Пакет Java для хранения строк базы данных"),
                                            opt("An annotation that makes a class serializable",
                                                    "Аннотация, которая делает класс сериализуемым"))))));

    private ContentJavaInterviewSections() {
    }

    /** An option whose text differs between English and Russian. */
    private static StarterContent.StarterOption opt(String text, String textRu) {
        return new StarterContent.StarterOption(text, textRu);
    }

    /** Options that read the same in both languages (code, keywords, class names); Russian falls back to English. */
    private static List<StarterContent.StarterOption> same(String... texts) {
        return Arrays.stream(texts).map(text -> new StarterContent.StarterOption(text, null)).toList();
    }
}
