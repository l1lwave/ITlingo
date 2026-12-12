package com.itlingo.content;

import java.util.Arrays;
import java.util.List;

/**
 * Java interview starter topics for the {@code java} course (PROGRAMMING), built from a mock junior interview
 * digest. Each digest item is either placed in one topic here or skipped because it repeats a question of
 * {@link ContentJavaInterview} or {@link ContentJavaInterviewSections}, is unclear, or is wrong. Where the
 * digest had a wrong fact, the question states the corrected fact. The course argument of every topic is
 * {@code "java"}.
 *
 * <p>{@link StarterContent#TOPICS} appends this list right after {@link ContentJavaInterviewSections}. Read the
 * list only through {@link StarterContent#TOPICS}, never directly: StarterContent must be initialized first,
 * otherwise the class-initialization cycle between the two classes leaves this list null while TOPICS is built.
 */
final class ContentJavaInterviewVideo {

    /** The nine Java interview topics from the mock interview. The course is "java" for every topic. */
    static final List<StarterContent.StarterTopic> TOPICS = List.of(

            // 1. Collections: hierarchy, ArrayList and HashMap internals, costs of common operations.
            new StarterContent.StarterTopic("java", "java-interview-collections-video",
                    "Collections", "Коллекции",
                    "The Collection hierarchy, ArrayList and HashSet internals, HashMap null keys and collision cost.",
                    "Иерархия Collection, устройство ArrayList и HashSet, null в HashMap и цена коллизий.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which statement about the Java collection hierarchy is correct?",
                                    "Какое утверждение об иерархии коллекций в Java верно?",
                                    2,
                                    "Iterable is the root that provides iterators, Collection extends it, and List, Set and Queue extend Collection. Map is a separate hierarchy of key-value pairs and does not extend Collection.",
                                    "Iterable — корень, который даёт итератор; Collection наследует его, а List, Set и Queue наследуют Collection. Map — отдельная иерархия пар ключ-значение, она не наследует Collection.",
                                    List.of(
                                            opt("Map extends Collection, so a map can be walked with a for-each loop",
                                                    "Map наследует Collection, поэтому карту можно обойти циклом for-each"),
                                            opt("Set extends List and adds unique indexes",
                                                    "Set наследует List и добавляет уникальные индексы"),
                                            opt("List, Set and Queue extend Collection, and Map is a separate hierarchy of key-value pairs",
                                                    "List, Set и Queue наследуют Collection, а Map — отдельная иерархия пар ключ-значение"),
                                            opt("Collection extends Iterable, and Iterable has a get(int index) method",
                                                    "Collection наследует Iterable, а у Iterable есть метод get(int index)"))),
                            new StarterContent.StarterQuestion(
                                    "Does the Collection interface declare a get(int index) method?",
                                    "Объявляет ли интерфейс Collection метод get(int index)?",
                                    1,
                                    "Collection has no notion of position, and HashSet, for example, is unordered. Index access is declared only in List.",
                                    "У Collection нет понятия позиции: например, HashSet не упорядочен. Доступ по индексу объявлен только в List.",
                                    List.of(
                                            opt("Yes, every collection supports access by index",
                                                    "Да, каждая коллекция поддерживает доступ по индексу"),
                                            opt("No, index access is declared only in List, because Set and Queue have no index",
                                                    "Нет, доступ по индексу объявлен только в List, так как у Set и Queue нет индекса"),
                                            opt("Yes, but only for collections that keep their elements sorted",
                                                    "Да, но только для коллекций, которые хранят элементы отсортированными"),
                                            opt("Yes, it is inherited from Iterable",
                                                    "Да, он наследуется от Iterable"))),
                            new StarterContent.StarterQuestion(
                                    "What happens when an ArrayList runs out of capacity during add()?",
                                    "Что происходит, когда ArrayList исчерпывает ёмкость во время add()?",
                                    3,
                                    "ArrayList keeps its elements in an Object[] array. When the array is full, a bigger one, about one and a half times the old size, is allocated and the elements are copied. That single add costs O(n), but appends stay O(1) on average.",
                                    "ArrayList хранит элементы в массиве Object[]. Когда массив заполнен, выделяется новый, примерно в полтора раза больше, и элементы копируются в него. Один такой add стоит O(n), но добавление остаётся O(1) в среднем.",
                                    List.of(
                                            opt("add() throws IllegalStateException",
                                                    "add() выбрасывает IllegalStateException"),
                                            opt("The new element is stored in a linked chain of nodes",
                                                    "Новый элемент сохраняется в связной цепочке узлов"),
                                            opt("The elements are moved into a HashMap",
                                                    "Элементы переносятся в HashMap"),
                                            opt("A bigger internal array is allocated and the elements are copied into it",
                                                    "Выделяется больший внутренний массив и элементы копируются в него"))),
                            new StarterContent.StarterQuestion(
                                    "What does a HashSet store internally for each element it contains?",
                                    "Что хранит HashSet внутри для каждого содержащегося элемента?",
                                    0,
                                    "HashSet is backed by a HashMap: each element becomes a key, and every entry points to the same dummy value PRESENT. Uniqueness therefore follows the key rules of hashCode() and equals().",
                                    "HashSet основан на HashMap: каждый элемент становится ключом, а все записи ссылаются на одно фиктивное значение PRESENT. Поэтому уникальность следует правилам ключей: hashCode() и equals().",
                                    List.of(
                                            opt("The element as a key of an internal HashMap, with one shared constant value",
                                                    "Элемент как ключ внутреннего HashMap и одно общее константное значение"),
                                            opt("The element as a value, with its key computed from hashCode()",
                                                    "Элемент как значение, а ключ вычисляется из hashCode()"),
                                            opt("A separate boolean array that marks which elements exist",
                                                    "Отдельный массив булевых значений, отмечающий существующие элементы"),
                                            opt("A reference to a TreeMap that keeps the elements sorted",
                                                    "Ссылка на TreeMap, который хранит элементы отсортированными"))),
                            new StarterContent.StarterQuestion(
                                    "Which null values does HashMap accept?",
                                    "Какие null допускает HashMap?",
                                    2,
                                    "HashMap accepts one null key, which always goes to the same bucket because keys are unique, and any number of null values.",
                                    "HashMap допускает один null-ключ, который всегда попадает в одну и ту же корзину, потому что ключи уникальны, и любое количество null-значений.",
                                    List.of(
                                            opt("No nulls at all, neither keys nor values",
                                                    "Никаких null: ни ключей, ни значений"),
                                            opt("Only null values, never a null key",
                                                    "Только null-значения, null-ключ нельзя"),
                                            opt("One null key and any number of null values",
                                                    "Один null-ключ и любое количество null-значений"),
                                            opt("Any number of null keys, but only one null value",
                                                    "Любое количество null-ключей, но только одно null-значение"))),
                            new StarterContent.StarterQuestion(
                                    "In Java 8 and later, how is a HashMap bucket with a long chain of colliding keys handled?",
                                    "Как в Java 8 и новее обрабатывается корзина HashMap с длинной цепочкой коллизий?",
                                    3,
                                    "Once a bucket reaches 8 entries and the table has at least 64 buckets, its list becomes a red-black tree, so a lookup inside that bucket costs O(log n) instead of O(n). A smaller table is resized instead.",
                                    "Когда корзина достигает 8 элементов, а таблица имеет не меньше 64 корзин, её список превращается в красно-чёрное дерево. Поиск внутри такой корзины стоит O(log n) вместо O(n). Для меньшей таблицы вместо этого выполняется увеличение.",
                                    List.of(
                                            opt("It throws an exception once the chain has 8 entries",
                                                    "Выбрасывает исключение, когда цепочка достигает 8 элементов"),
                                            opt("It keeps the chain as a list, so lookups stay O(1)",
                                                    "Оставляет цепочку списком, поэтому поиск остаётся O(1)"),
                                            opt("It merges all keys of the bucket into one value",
                                                    "Объединяет все ключи корзины в одно значение"),
                                            opt("It turns the chain into a red-black tree, so lookup in that bucket is O(log n)",
                                                    "Превращает цепочку в красно-чёрное дерево, поэтому поиск в этой корзине занимает O(log n)"))),
                            new StarterContent.StarterQuestion(
                                    "What is the cost of list.contains(x) on an ArrayList with n elements?",
                                    "Какова стоимость list.contains(x) для ArrayList из n элементов?",
                                    1,
                                    "contains() compares the elements one by one until it finds a match, so it costs O(n). get(i) by index is O(1), but a search by value is not.",
                                    "contains() сравнивает элементы по одному, пока не найдёт совпадение, поэтому стоит O(n). Доступ по индексу get(i) стоит O(1), а поиск по значению — нет.",
                                    List.of(
                                            opt("O(1), because the list is backed by an array",
                                                    "O(1), потому что список основан на массиве"),
                                            opt("O(n), because every element may need to be compared",
                                                    "O(n), потому что каждый элемент может понадобиться сравнить"),
                                            opt("O(log n), because the list is kept sorted",
                                                    "O(log n), потому что список хранится отсортированным"),
                                            opt("O(n squared), because each comparison scans the list again",
                                                    "O(n в квадрате), потому что каждое сравнение заново пробегает список"))),
                            new StarterContent.StarterQuestion(
                                    "What is the cost of removing an element from the middle of an ArrayList?",
                                    "Какова стоимость удаления элемента из середины ArrayList?",
                                    0,
                                    "Removing from the middle shifts every following element one position to the left, which takes O(n) time. Removing the last element costs O(1).",
                                    "Удаление из середины сдвигает все следующие элементы на одну позицию влево и занимает O(n). Удаление последнего элемента стоит O(1).",
                                    List.of(
                                            opt("O(n), because the elements after it shift one position to the left",
                                                    "O(n), потому что элементы после него сдвигаются на одну позицию влево"),
                                            opt("O(1), because the removed slot is simply marked empty",
                                                    "O(1), потому что удаляемый слот просто помечается пустым"),
                                            opt("O(log n), because the list rebalances itself like a tree",
                                                    "O(log n), потому что список перестраивается как дерево"),
                                            opt("O(n squared), because the whole array is copied for each removed item",
                                                    "O(n в квадрате), потому что для каждого удаляемого элемента копируется весь массив")))))
            ,
            // 2. Exceptions: hierarchy, Error, checked exceptions, try without catch.
            new StarterContent.StarterTopic("java", "java-interview-exceptions-video",
                    "Exceptions", "Исключения",
                    "The Throwable hierarchy, what to do with Error, when checked exceptions fit and try without catch.",
                    "Иерархия Throwable, что делать с Error, когда уместны проверяемые исключения и try без catch.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which class is the direct superclass of both Error and Exception?",
                                    "Какой класс является непосредственным суперклассом и для Error, и для Exception?",
                                    2,
                                    "Throwable is the common superclass of Error and Exception. Error covers serious JVM problems such as OutOfMemoryError, and Exception splits into checked exceptions and RuntimeException.",
                                    "Throwable — общий суперкласс для Error и Exception. Error описывает серьёзные сбои JVM, например OutOfMemoryError, а Exception делится на проверяемые исключения и RuntimeException.",
                                    List.of(
                                            opt("Exception", "Exception"),
                                            opt("RuntimeException", "RuntimeException"),
                                            opt("Throwable", "Throwable"),
                                            opt("Thread", "Thread"))),
                            new StarterContent.StarterQuestion(
                                    "Should application code normally catch Error, such as OutOfMemoryError or StackOverflowError?",
                                    "Должен ли прикладной код обычно перехватывать Error, например OutOfMemoryError или StackOverflowError?",
                                    1,
                                    "Error subclasses report failures of the JVM or its resources, which usually cannot be recovered in business logic. Errors are unchecked, so the compiler does not force handling them.",
                                    "Подклассы Error сообщают о сбоях JVM или её ресурсов, которые обычно нельзя восстановить в бизнес-логике. Error не проверяемые, поэтому компилятор не заставляет их обрабатывать.",
                                    List.of(
                                            opt("Yes, every Error must be caught and logged in business logic",
                                                    "Да, каждую Error нужно перехватывать и логировать в бизнес-логике"),
                                            opt("Usually no: Error signals serious JVM problems that normally cannot be recovered",
                                                    "Обычно нет: Error сигнализирует о серьёзных сбоях JVM, которые обычно нельзя восстановить"),
                                            opt("Yes, but only inside handlers for checked exceptions",
                                                    "Да, но только внутри обработчиков проверяемых исключений"),
                                            opt("Error is a checked exception, so it must always be declared in throws",
                                                    "Error — проверяемое исключение, поэтому его всегда нужно объявлять в throws"))),
                            new StarterContent.StarterQuestion(
                                    "When is a checked exception a good choice?",
                                    "Когда уместно проверяемое исключение?",
                                    0,
                                    "A checked exception forces the caller to handle or declare the failure. That pays off when the caller can do something useful, such as trying a fallback source. Predictable input errors are better handled explicitly, for example by returning a validation message.",
                                    "Проверяемое исключение заставляет вызывающий код обработать или объявить сбой. Это оправдано, когда вызывающий код может что-то полезное сделать, например переключиться на резервный источник. Предсказуемые ошибки ввода лучше обрабатывать явно, например возвращая сообщение о проверке.",
                                    List.of(
                                            opt("When the caller can reasonably recover, for example by switching to a fallback source",
                                                    "Когда вызывающий код может разумно восстановиться, например переключившись на резервный источник"),
                                            opt("For input validation errors, so that every caller must catch them",
                                                    "Для ошибок валидации ввода, чтобы каждый вызывающий код был обязан их перехватывать"),
                                            opt("For every error, so the compiler checks each failure path",
                                                    "Для любой ошибки, чтобы компилятор проверял каждый путь сбоя"),
                                            opt("Never, because checked exceptions are always a design mistake",
                                                    "Никогда, потому что проверяемые исключения всегда ошибка проектирования"))),
                            new StarterContent.StarterQuestion(
                                    "Is a try block without any catch block valid Java?",
                                    "Допустим ли в Java блок try без единого catch?",
                                    1,
                                    "A try block may be followed by finally alone. finally runs in every case, for example to release a resource, and an uncaught exception continues up the call stack.",
                                    "После try может стоять только finally. Блок finally выполняется в любом случае, например чтобы освободить ресурс, а необработанное исключение продолжает подниматься по стеку вызовов.",
                                    List.of(
                                            opt("No, a try block must always be followed by at least one catch",
                                                    "Нет, после try обязательно должен стоять хотя бы один catch"),
                                            opt("Yes, with a finally block, and exceptions then propagate to the caller",
                                                    "Да, с блоком finally; исключения при этом уходят вызывающему коду"),
                                            opt("Only if the code inside try cannot throw anything",
                                                    "Только если код внутри try не может ничего выбросить"),
                                            opt("No, a finally block is allowed only after a catch block",
                                                    "Нет, блок finally допускается только после блока catch")))))
            ,
            // 3. OOP: objects, interfaces versus abstract classes, programming to an interface.
            new StarterContent.StarterTopic("java", "java-interview-oop-video",
                    "OOP", "ООП",
                    "Objects and classes, interfaces versus abstract classes, and declaring variables by interface.",
                    "Объекты и классы, интерфейсы и абстрактные классы, объявление переменных через интерфейс.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which description of object-oriented programming is most accurate?",
                                    "Какое описание объектно-ориентированного программирования наиболее точно?",
                                    0,
                                    "OOP builds a program from objects. Each object has state in fields and behaviour in methods, and objects interact by calling each other's methods.",
                                    "ООП строит программу из объектов. У каждого объекта есть состояние в полях и поведение в методах, а объекты взаимодействуют, вызывая методы друг друга.",
                                    List.of(
                                            opt("A program is built from objects that hold state in fields and expose behaviour through methods",
                                                    "Программа строится из объектов, которые хранят состояние в полях и предоставляют поведение через методы"),
                                            opt("A style in which code is written only in classes with static methods",
                                                    "Стиль, в котором код пишется только в классах со статическими методами"),
                                            opt("A program that is one long sequence of procedure calls over global variables",
                                                    "Программа как одна длинная последовательность вызовов процедур над глобальными переменными"),
                                            opt("A way to write programs that never use interfaces or inheritance",
                                                    "Способ писать программы, которые никогда не используют интерфейсы и наследование"))),
                            new StarterContent.StarterQuestion(
                                    "A Shop class describes all shops of a chain. How does one concrete shop, such as the shop on Main Street, relate to the class?",
                                    "Класс Shop описывает все магазины сети. Как один конкретный магазин, например магазин на Главной улице, связан с этим классом?",
                                    1,
                                    "The class is a template with fields and methods. Each concrete shop is an object, an instance created from that class with new. The class itself is not a shop.",
                                    "Класс — шаблон с полями и методами. Каждый конкретный магазин — объект, экземпляр, созданный из этого класса через new. Сам класс магазином не является.",
                                    List.of(
                                            opt("The class is one concrete shop, and the object is the template that all shops follow",
                                                    "Класс — один конкретный магазин, а объект — шаблон, которому следуют все магазины"),
                                            opt("The class is the template with fields and methods, and each shop is an object created from it",
                                                    "Класс — шаблон с полями и методами, а каждый магазин — объект, созданный из него"),
                                            opt("The class is the list of all shops, and the object is the package that holds them",
                                                    "Класс — список всех магазинов, а объект — пакет, который их хранит"),
                                            opt("They are the same thing, because objects are created by writing a class name",
                                                    "Это одно и то же, потому что объекты создаются записью имени класса"))),
                            new StarterContent.StarterQuestion(
                                    "Which statement best separates an interface from an abstract class?",
                                    "Какое утверждение лучше всего отличает интерфейс от абстрактного класса?",
                                    2,
                                    "An interface describes a contract of behaviour that implementers provide; default methods, added in Java 8, can add shared code. An abstract class can hold state, constructors and partial implementations, and a class can extend only one class.",
                                    "Интерфейс описывает контракт поведения, которое реализуют классы; default-методы, добавленные в Java 8, могут нести общий код. Абстрактный класс может хранить состояние, конструкторы и частичную реализацию, а расширить можно только один класс.",
                                    List.of(
                                            opt("An interface can hold instance fields with state, while an abstract class cannot",
                                                    "Интерфейс может хранить поля экземпляров с состоянием, а абстрактный класс — нет"),
                                            opt("A class can extend several abstract classes, but implement only one interface",
                                                    "Класс может расширить несколько абстрактных классов, но реализовать только один интерфейс"),
                                            opt("An interface describes a behaviour contract, while an abstract class can hold state and partly implement behaviour",
                                                    "Интерфейс описывает контракт поведения, а абстрактный класс может хранить состояние и частично реализовывать поведение"),
                                            opt("Both are instantiated with new, and they differ only in keyword",
                                                    "Оба создаются через new, и отличаются только ключевым словом"))),
                            new StarterContent.StarterQuestion(
                                    "A Shop keeps a set of departments that all have the same structure. Which declaration follows the program-to-interface practice?",
                                    "Магазин хранит набор отделов, у которых одинаковая структура. Какое объявление следует принципу программирования через интерфейс?",
                                    1,
                                    "Declare the variable with the interface type Set and choose the implementation, HashSet, only where the object is created. The code then depends on the Set contract, and the implementation can be replaced later.",
                                    "Объявляйте переменную типом интерфейса Set, а реализацию HashSet выбирайте только там, где создаётся объект. Тогда код зависит от контракта Set, и реализацию можно заменить позже.",
                                    same("HashSet<Department> departments = new HashSet<>();",
                                            "Set<Department> departments = new HashSet<>();",
                                            "ArrayList<Department> departments = new ArrayList<>();",
                                            "Object departments = new HashSet<>();"))))
            ,
            // 4. Design patterns: factory method versus abstract factory, adapter.
            new StarterContent.StarterTopic("java", "java-interview-design-patterns",
                    "Design patterns", "Паттерны проектирования",
                    "Factory method and abstract factory, and the adapter pattern.",
                    "Фабричный метод и абстрактная фабрика, паттерн адаптер.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which statement correctly relates the factory method and the abstract factory?",
                                    "Какое утверждение правильно связывает фабричный метод и абстрактную фабрику?",
                                    0,
                                    "A factory method creates one product, and subclasses decide its concrete type. An abstract factory is an object with several creation methods that build a family of related products, and those methods are often implemented as factory methods.",
                                    "Фабричный метод создаёт один продукт, а конкретный тип выбирают подклассы. Абстрактная фабрика — объект с несколькими методами создания, которые строят семейство связанных продуктов; эти методы часто реализуются как фабричные.",
                                    List.of(
                                            opt("A factory method creates one product and lets subclasses choose its type; an abstract factory creates families of related products, often through factory methods",
                                                    "Фабричный метод создаёт один продукт и позволяет подклассам выбрать его тип; абстрактная фабрика создаёт семейства связанных продуктов, часто через фабричные методы"),
                                            opt("An abstract factory is a special case of the factory method that creates only one product",
                                                    "Абстрактная фабрика — частный случай фабричного метода, который создаёт только один продукт"),
                                            opt("The two names describe the same pattern, with no structural difference",
                                                    "Это два названия одного и того же паттерна без структурной разницы"),
                                            opt("A factory method creates a family of products, while an abstract factory creates one object",
                                                    "Фабричный метод создаёт семейство продуктов, а абстрактная фабрика — один объект"))),
                            new StarterContent.StarterQuestion(
                                    "What is the main purpose of the Adapter pattern?",
                                    "Для чего в основном нужен паттерн «Адаптер»?",
                                    2,
                                    "An adapter wraps an object with an incompatible interface and translates each call into the expected one, for example a legacy logging class placed behind your own Logger interface.",
                                    "Адаптер оборачивает объект с несовместимым интерфейсом и переводит каждый вызов в ожидаемый, например старый класс логирования за вашим интерфейсом Logger.",
                                    List.of(
                                            opt("To make one object the only shared instance of its class",
                                                    "Чтобы сделать один объект единственным общим экземпляром своего класса"),
                                            opt("To create objects without naming their concrete classes",
                                                    "Чтобы создавать объекты, не называя их конкретные классы"),
                                            opt("To convert the interface of an existing class into the interface a client expects",
                                                    "Чтобы преобразовать интерфейс существующего класса в интерфейс, который ожидает клиент"),
                                            opt("To add behaviour to an object by wrapping it behind the same interface",
                                                    "Чтобы добавить поведение объекту, обернув его за тем же интерфейсом")))))
            ,
            // 5. SOLID and architecture.
            new StarterContent.StarterTopic("java", "java-interview-solid",
                    "SOLID and architecture", "SOLID и архитектура",
                    "The five SOLID letters, the Liskov substitution principle, single responsibility and separating departments.",
                    "Пять букв SOLID, принцип подстановки Лисков, единственная ответственность и разделение отделов.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which list expands the SOLID acronym correctly?",
                                    "Какой список правильно раскрывает аббревиатуру SOLID?",
                                    0,
                                    "S is single responsibility, O is open-closed, L is Liskov substitution, I is interface segregation, and D is dependency inversion. Liskov is the letter people most often forget.",
                                    "S — принцип единственной ответственности, O — открытости/закрытости, L — подстановки Лисков, I — разделения интерфейсов, D — инверсии зависимостей. Принцип Лисков чаще всего забывают при первом воспроизведении аббревиатуры.",
                                    List.of(
                                            opt("Single responsibility, open-closed, Liskov substitution, interface segregation, dependency inversion",
                                                    "Единственная ответственность, открытость/закрытость, подстановка Лисков, разделение интерфейсов, инверсия зависимостей"),
                                            opt("Single responsibility, object encapsulation, Liskov inheritance, interface sharing, dependency injection",
                                                    "Единственная ответственность, инкапсуляция объектов, наследование Лисков, совместное использование интерфейсов, внедрение зависимостей"),
                                            opt("Single inheritance, open-closed, late binding, interface segregation, dependency inversion",
                                                    "Одиночное наследование, открытость/закрытость, позднее связывание, разделение интерфейсов, инверсия зависимостей"),
                                            opt("Separation of concerns, open-closed, Liskov substitution, immutability, dependency inversion",
                                                    "Разделение ответственностей, открытость/закрытость, подстановка Лисков, неизменяемость, инверсия зависимостей"))),
                            new StarterContent.StarterQuestion(
                                    "Who formulated the Liskov substitution principle?",
                                    "Кто сформулировал принцип подстановки Лисков?",
                                    1,
                                    "Barbara Liskov described the substitution principle in the late 1980s, and it carries her name. Robert Martin later popularized SOLID as a whole.",
                                    "Барбара Лисков сформулировала принцип подстановки в конце 1980-х, и он назван её именем. Роберт Мартин позже популяризировал SOLID в целом.",
                                    same("Robert Martin", "Barbara Liskov", "Edsger Dijkstra", "James Gosling")),
                            new StarterContent.StarterQuestion(
                                    "What does the Single Responsibility Principle require?",
                                    "Чего требует принцип единственной ответственности?",
                                    2,
                                    "SRP says a class, and a method, should have one reason to change. Mixing reading, writing and calling other parts of the system in one place makes every change riskier.",
                                    "SRP говорит, что у класса (и метода) должна быть одна причина для изменения. Смешение чтения, записи и вызовов других частей системы в одном месте делает каждое изменение рискованнее.",
                                    List.of(
                                            opt("A class should have only one public method",
                                                    "У класса должен быть только один публичный метод"),
                                            opt("Each class may have only one constructor",
                                                    "У каждого класса может быть только один конструктор"),
                                            opt("A class should have one reason to change",
                                                    "У класса должна быть одна причина для изменения"),
                                            opt("Only one thread may use a class at a time",
                                                    "Только один поток может использовать класс одновременно"))),
                            new StarterContent.StarterQuestion(
                                    "Finance and HR both use one shared process(Person) method. What keeps a change for one department from breaking the other?",
                                    "Финансы и HR используют один общий метод process(Person). Что не даст изменению для одного отдела сломать другой?",
                                    3,
                                    "Separate implementations behind one interface isolate the departments: changing one implementation does not touch the other or the code that uses the interface. Splitting into separate services is possible too, but it is a larger architectural decision.",
                                    "Отдельные реализации за общим интерфейсом изолируют отделы: изменение одной реализации не затрагивает другую и код, который использует интерфейс. Разделение на отдельные сервисы возможно, но это более крупное архитектурное решение.",
                                    List.of(
                                            opt("Copy the method into every department, so each copy can change freely",
                                                    "Скопировать метод в каждый отдел, чтобы каждая копия менялась свободно"),
                                            opt("Add a boolean flag to process() and check it on every line",
                                                    "Добавить в process() булев флаг и проверять его на каждой строке"),
                                            opt("Make process() static, so no department can override it",
                                                    "Сделать process() статическим, чтобы ни один отдел не мог его переопределить"),
                                            opt("Give each department its own class behind a shared interface, so each implementation changes separately",
                                                    "Дать каждому отделу свой класс за общим интерфейсом, чтобы каждая реализация менялась отдельно")))))
            ,
            // 6. Immutability.
            new StarterContent.StarterTopic("java", "java-interview-immutability",
                    "Immutability", "Иммутабельность",
                    "What final does and does not protect, and how to keep internal collections from leaking.",
                    "Что защищает final и что нет, и как не отдавать наружу внутренние коллекции.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "A class has a private final List<String> field set in its constructor. Which statement is true?",
                                    "В классе есть приватное final-поле List<String>, которое задаётся в конструкторе. Какое утверждение верно?",
                                    2,
                                    "final applies to the reference, not to the object it points to. The field cannot point to another list, but the list's contents can still change, so an immutable class must also copy inputs and avoid exposing the list.",
                                    "final относится к ссылке, а не к объекту, на который она указывает. Поле не может указывать на другой список, но содержимое списка по-прежнему можно менять, поэтому неизменяемый класс также должен копировать входные данные и не отдавать список наружу.",
                                    List.of(
                                            opt("The list itself can never change, because the field is final",
                                                    "Сам список никогда не может измениться, потому что поле final"),
                                            opt("final makes the list thread-safe automatically",
                                                    "final автоматически делает список потокобезопасным"),
                                            opt("final fixes the reference: the field cannot point to another list, but the list's contents can still change",
                                                    "final фиксирует ссылку: поле не может указывать на другой список, но содержимое списка всё ещё можно менять"),
                                            opt("final copies the list on every read",
                                                    "final копирует список при каждом чтении"))),
                            new StarterContent.StarterQuestion(
                                    "A getter of an immutable-by-intent class returns its internal List. Which change is the safest?",
                                    "Геттер класса, задуманного как неизменяемый, возвращает внутренний List. Какое изменение самое надёжное?",
                                    1,
                                    "Returning the internal list lets callers change the object's state. A copy blocks changes completely. Collections.unmodifiableList is only a view of the original list, so a copy is the safer choice.",
                                    "Возврат внутреннего списка позволяет вызывающему коду менять состояние объекта. Копия полностью блокирует изменения. Collections.unmodifiableList — лишь представление исходного списка, поэтому копия надёжнее.",
                                    List.of(
                                            opt("Keep returning the field, because callers only read the list",
                                                    "Продолжать возвращать поле, потому что вызывающий код только читает список"),
                                            opt("Return List.copyOf(items), so callers get their own unchangeable copy",
                                                    "Возвращать List.copyOf(items), чтобы вызывающий код получал собственную неизменяемую копию"),
                                            opt("Mark the getter synchronized, so the list cannot change",
                                                    "Пометить геттер synchronized, чтобы список нельзя было изменить"),
                                            opt("Return the field cast to Object, since Object has no add() method",
                                                    "Возвращать поле, приведённое к Object, так как у Object нет метода add()")))))
            ,
            // 7. Transactions and ACID.
            new StarterContent.StarterTopic("java", "java-interview-transactions",
                    "Transactions and ACID", "Транзакции и ACID",
                    "Atomicity, consistency, isolation, durability and the dirty read and lost update anomalies.",
                    "Атомарность, согласованность, изолированность, долговечность и аномалии грязного чтения и потерянного обновления.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "A transfer debits one account and then fails to credit the other. What does atomicity guarantee?",
                                    "Перевод списывает деньги с одного счёта, а зачисление на другой падает. Что гарантирует атомарность?",
                                    1,
                                    "Atomicity means all or nothing: if one operation fails, the changes already made in the transaction are rolled back.",
                                    "Атомарность означает «всё или ничего»: если одна операция падает, уже сделанные в транзакции изменения откатываются.",
                                    List.of(
                                            opt("The debit stays, because the first step already completed",
                                                    "Списание остаётся, потому что первый шаг уже выполнен"),
                                            opt("All steps of the transaction are applied, or none are",
                                                    "Все шаги транзакции применяются, либо ни один не применяется"),
                                            opt("The failed credit is kept in a log and retried later",
                                                    "Неудачное зачисление сохраняется в журнале и повторяется позже"),
                                            opt("Each step is committed separately, so the failure affects only the second one",
                                                    "Каждый шаг фиксируется отдельно, поэтому сбой затрагивает только второй"))),
                            new StarterContent.StarterQuestion(
                                    "What does consistency mean for a transaction?",
                                    "Что означает согласованность для транзакции?",
                                    2,
                                    "Consistency means that constraints such as keys, foreign keys and CHECK rules hold before and after the transaction. A transaction that would break them is rejected.",
                                    "Согласованность означает, что ограничения (ключи, внешние ключи, правила CHECK) выполняются до и после транзакции. Транзакция, которая их нарушит, отклоняется.",
                                    List.of(
                                            opt("All transactions run on one CPU core",
                                                    "Все транзакции выполняются на одном ядре процессора"),
                                            opt("Every reader sees the newest committed value at the same instant",
                                                    "Каждый читатель видит самое свежее зафиксированное значение в один и тот же момент"),
                                            opt("The transaction moves the database from one valid state to another, respecting constraints",
                                                    "Транзакция переводит базу из одного корректного состояния в другое, соблюдая ограничения"),
                                            opt("The same SQL statement always returns the same rows in the same order",
                                                    "Один и тот же SQL-запрос всегда возвращает одни и те же строки в одном порядке"))),
                            new StarterContent.StarterQuestion(
                                    "What does isolation guarantee for concurrent transactions?",
                                    "Что гарантирует изолированность параллельных транзакций?",
                                    3,
                                    "Isolation keeps concurrent transactions from interfering with each other's partial work. How strict this is depends on the isolation level, such as READ COMMITTED or SERIALIZABLE.",
                                    "Изолированность не даёт параллельным транзакциям мешать незавершённой работе друг друга. Строгость зависит от уровня изоляции, например READ COMMITTED или SERIALIZABLE.",
                                    List.of(
                                            opt("They run on separate servers, so they never interact",
                                                    "Они выполняются на разных серверах, поэтому никак не взаимодействуют"),
                                            opt("They can never run at the same time",
                                                    "Они никогда не могут выполняться одновременно"),
                                            opt("They execute strictly in the order of their IDs",
                                                    "Они выполняются строго в порядке своих идентификаторов"),
                                            opt("Each transaction is protected from other transactions' uncommitted intermediate changes, to the degree its isolation level sets",
                                                    "Каждая транзакция защищена от незафиксированных промежуточных изменений других транзакций в той степени, которую задаёт её уровень изоляции"))),
                            new StarterContent.StarterQuestion(
                                    "Which statement describes durability?",
                                    "Какое утверждение описывает долговечность?",
                                    1,
                                    "Durability is about committed data: after commit, changes survive a crash, usually because they are recorded in a log on disk before commit returns. It is not a promise about hardware reliability.",
                                    "Долговечность относится к зафиксированным данным: после commit изменения переживают сбой, обычно потому что записаны в журнал на диске до возврата из commit. Это не обещание надёжности железа.",
                                    List.of(
                                            opt("Hardware never fails while the database is running",
                                                    "Железо никогда не выходит из строя, пока работает база данных"),
                                            opt("Once a transaction commits, its changes survive a crash, because they are recorded on durable storage",
                                                    "После commit транзакции её изменения переживают сбой, потому что записаны на надёжный носитель"),
                                            opt("Transactions last only as long as the connection stays open",
                                                    "Транзакции живут только до тех пор, пока открыто соединение"),
                                            opt("Changes are kept only in memory, for speed",
                                                    "Изменения хранятся только в памяти ради скорости"))),
                            new StarterContent.StarterQuestion(
                                    "Transaction A reads a balance that B has changed but not committed. Then B rolls back. Which anomaly happened?",
                                    "Транзакция A прочитала баланс, который B изменила, но не зафиксировала. Затем B откатилась. Какая аномалия произошла?",
                                    2,
                                    "A dirty read sees uncommitted data that is later rolled back. READ UNCOMMITTED allows it, while READ COMMITTED and stricter levels prevent it.",
                                    "Грязное чтение — это чтение незафиксированных данных, которые впоследствии откатываются. READ UNCOMMITTED его допускает, а READ COMMITTED и более строгие уровни — запрещают.",
                                    same("Lost update", "Non-repeatable read", "Dirty read", "Deadlock")),
                            new StarterContent.StarterQuestion(
                                    "Two transactions read the same balance, each subtracts an amount, and both write the result back. One change disappears. Which anomaly is this?",
                                    "Две транзакции читают один баланс, каждая вычитает свою сумму и записывает результат. Одно изменение пропадает. Какая это аномалия?",
                                    0,
                                    "A lost update happens when a transaction overwrites another's change based on an old read. Row locks, optimistic locking with a version column, or SERIALIZABLE isolation prevent it.",
                                    "Потерянное обновление — когда транзакция перезаписывает изменение другой, опираясь на устаревшее прочитанное значение. Его предотвращают блокировки строк, оптимистичная блокировка по колонке версии или уровень SERIALIZABLE.",
                                    same("Lost update", "Dirty read", "Foreign key violation", "Non-repeatable read"))))
            ,
            // 8. Databases and SQL.
            new StarterContent.StarterTopic("java", "java-interview-databases-sql",
                    "Databases and SQL", "Базы данных и SQL",
                    "Table constraints, what foreign keys guarantee, ON DELETE rules and LEFT JOIN results.",
                    "Ограничения таблиц, гарантии внешних ключей, правила ON DELETE и результат LEFT JOIN.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which of these is a column property rather than a constraint?",
                                    "Что из этого является свойством колонки, а не ограничением?",
                                    2,
                                    "PRIMARY KEY, UNIQUE, NOT NULL, CHECK and FOREIGN KEY are constraints that the database enforces. AUTO_INCREMENT only generates the next numeric value for a column.",
                                    "PRIMARY KEY, UNIQUE, NOT NULL, CHECK и FOREIGN KEY — ограничения, которые проверяет база. AUTO_INCREMENT лишь выдаёт следующее числовое значение для колонки.",
                                    same("PRIMARY KEY", "CHECK (age > 0)", "AUTO_INCREMENT", "FOREIGN KEY")),
                            new StarterContent.StarterQuestion(
                                    "Which clause makes the database reject any row where age is not greater than 0?",
                                    "Какое выражение заставляет базу отклонять любую строку, где age не больше 0?",
                                    3,
                                    "A CHECK constraint is evaluated on insert and update, and a row that fails it is rejected. DEFAULT only supplies a value when none is given.",
                                    "Ограничение CHECK проверяется при вставке и обновлении, строка, которая его не проходит, отклоняется. DEFAULT лишь подставляет значение, если его не указали.",
                                    same("DEFAULT (age > 0)", "UNIQUE (age > 0)", "INDEX (age > 0)", "CHECK (age > 0)")),
                            new StarterContent.StarterQuestion(
                                    "What is the main job of a foreign key?",
                                    "Какова основная задача внешнего ключа?",
                                    1,
                                    "A foreign key links a column to the primary key of another table, so the database refuses a value that points to no row. It also blocks deleting a parent row that children still reference, unless a cascade rule is set.",
                                    "Внешний ключ связывает колонку с первичным ключом другой таблицы, поэтому база не принимает значение, которое не указывает ни на одну строку. Он также не даёт удалить родительскую строку, на которую ещё ссылаются дочерние, если не задано правило каскада.",
                                    List.of(
                                            opt("To speed up every query on the referencing table",
                                                    "Ускорять каждый запрос к ссылающейся таблице"),
                                            opt("To keep references valid: a value must match an existing referenced key",
                                                    "Сохранять ссылки корректными: значение должно совпадать с существующим ключом, на который ссылаются"),
                                            opt("To sort rows by the referenced column",
                                                    "Сортировать строки по столбцу, на который ссылаются"),
                                            opt("To encrypt the referenced column",
                                                    "Шифровать столбец, на который ссылаются"))),
                            new StarterContent.StarterQuestion(
                                    "What does ON DELETE CASCADE do to the child rows?",
                                    "Что делает ON DELETE CASCADE с дочерними строками?",
                                    2,
                                    "CASCADE passes the delete on to the dependent rows. RESTRICT or NO ACTION refuse the delete instead, and SET NULL clears the reference.",
                                    "CASCADE передаёт удаление зависимым строкам. RESTRICT или NO ACTION, наоборот, запрещают удаление, а SET NULL очищает ссылку.",
                                    List.of(
                                            opt("It always blocks the delete of the parent row",
                                                    "Всегда блокирует удаление родительской строки"),
                                            opt("It sets the foreign key column to NULL",
                                                    "Устанавливает колонку внешнего ключа в NULL"),
                                            opt("It deletes the child rows that reference the deleted parent row",
                                                    "Удаляет дочерние строки, которые ссылаются на удалённую родительскую строку"),
                                            opt("It copies the child rows into an archive table",
                                                    "Копирует дочерние строки в архивную таблицу"))),
                            new StarterContent.StarterQuestion(
                                    "In a LEFT JOIN of customers to orders, a customer has no orders. What do the order columns contain in that customer's row?",
                                    "В LEFT JOIN клиентов с заказами у клиента нет заказов. Что содержат колонки заказов в строке этого клиента?",
                                    3,
                                    "LEFT JOIN keeps every row of the left table. Where the right table has no match, its columns are NULL. An INNER JOIN would drop such a customer.",
                                    "LEFT JOIN сохраняет все строки левой таблицы. Если в правой таблице нет совпадения, её колонки равны NULL. INNER JOIN такого клиента бы отбросил.",
                                    List.of(
                                            opt("The row is removed from the result",
                                                    "Строка удаляется из результата"),
                                            opt("The row is repeated for every order",
                                                    "Строка повторяется для каждого заказа"),
                                            opt("The order columns are filled with zeros",
                                                    "Колонки заказов заполняются нулями"),
                                            opt("The order columns are filled with NULL",
                                                    "Колонки заказов заполняются NULL")))))
            ,
            // 9. Spring.
            new StarterContent.StarterTopic("java", "java-interview-spring-video",
                    "Spring", "Spring",
                    "Functional endpoints, request binding annotations, Bean Validation in Spring Boot 3 and bean basics.",
                    "Функциональные эндпоинты, аннотации привязки запроса, Bean Validation в Spring Boot 3 и основы бинов.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is the name of the alternative to annotated controllers that defines routes in code with RouterFunction and HandlerFunction?",
                                    "Как называется альтернатива аннотированным контроллерам, где маршруты задаются кодом через RouterFunction и HandlerFunction?",
                                    1,
                                    "Spring WebFlux and Spring MVC both support functional endpoints: a HandlerFunction handles a request and a RouterFunction maps requests to handlers. They are an alternative to @RestController, not a replacement.",
                                    "Spring WebFlux и Spring MVC поддерживают функциональные эндпоинты: HandlerFunction обрабатывает запрос, а RouterFunction сопоставляет запросы с обработчиками. Это альтернатива @RestController, а не замена.",
                                    List.of(
                                            opt("Servlet filters", "Сервлетные фильтры"),
                                            opt("Functional endpoints", "Функциональные эндпоинты"),
                                            opt("Static resource handlers", "Обработчики статических ресурсов"),
                                            opt("Spring Data repositories", "Репозитории Spring Data"))),
                            new StarterContent.StarterQuestion(
                                    "Which annotation binds a query string parameter such as ?sort=name to a method argument?",
                                    "Какая аннотация связывает параметр строки запроса, например ?sort=name, с аргументом метода?",
                                    3,
                                    "@RequestParam reads a value from the query string or form data and matches it by name. @PathVariable reads a segment of the URL path instead.",
                                    "@RequestParam читает значение из строки запроса или form-данных и сопоставляет его по имени. @PathVariable читает сегмент пути URL.",
                                    same("@PathVariable", "@RequestBody", "@RequestHeader", "@RequestParam")),
                            new StarterContent.StarterQuestion(
                                    "In @GetMapping(\"/users/{id}\"), which parameter declaration receives the id segment of the path?",
                                    "В @GetMapping(\"/users/{id}\") какое объявление параметра получает сегмент id из пути?",
                                    2,
                                    "The {id} placeholder is matched by a method parameter annotated with @PathVariable, and Spring converts the value to Long. A @RequestParam parameter would look for a query parameter instead.",
                                    "Плейсхолдер {id} сопоставляется с параметром метода, помеченным @PathVariable, и Spring преобразует значение в Long. Параметр с @RequestParam искал бы query-параметр.",
                                    same("@RequestParam Long id", "@RequestBody Long id", "@PathVariable Long id", "@RequestHeader Long id")),
                            new StarterContent.StarterQuestion(
                                    "Which annotation makes Spring deserialize the JSON request body into a method parameter?",
                                    "Какая аннотация заставляет Spring десериализовать JSON-тело запроса в параметр метода?",
                                    0,
                                    "@RequestBody tells Spring MVC to convert the body with a message converter, usually Jackson. @ResponseBody works in the opposite direction: it writes the return value into the response.",
                                    "@RequestBody указывает Spring MVC преобразовать тело с помощью конвертера сообщений, обычно Jackson. @ResponseBody работает в обратную сторону: записывает возвращаемое значение в ответ.",
                                    same("@RequestBody", "@RequestParam", "@ModelAttribute", "@ResponseBody")),
                            new StarterContent.StarterQuestion(
                                    "Which package holds the Bean Validation annotations such as @NotNull and @Size in Spring Boot 3?",
                                    "В каком пакете находятся аннотации Bean Validation, например @NotNull и @Size, в Spring Boot 3?",
                                    1,
                                    "Spring Boot 3 uses the Jakarta EE namespaces, so Bean Validation lives in jakarta.validation. The older javax.validation package is not used in Boot 3.",
                                    "Spring Boot 3 использует пространства имён Jakarta EE, поэтому Bean Validation находится в пакете jakarta.validation. Старый javax.validation в Boot 3 не используется.",
                                    same("javax.validation", "jakarta.validation", "java.validation", "jakarta.persistence")),
                            new StarterContent.StarterQuestion(
                                    "Which statement about a Spring bean is correct?",
                                    "Какое утверждение о бине Spring верно?",
                                    1,
                                    "Only objects registered in the IoC container are beans. The container creates them, injects their dependencies and manages their lifecycle; an object created with new in your code is not a bean.",
                                    "Бинами становятся только объекты, зарегистрированные в контейнере IoC. Контейнер создаёт их, внедряет зависимости и управляет жизненным циклом; объект, созданный через new в вашем коде, бином не становится.",
                                    List.of(
                                            opt("Every object created with new is automatically a bean",
                                                    "Каждый объект, созданный через new, автоматически становится бином"),
                                            opt("A bean is an object that the Spring container creates, wires and manages through its lifecycle",
                                                    "Бин — объект, который контейнер Spring создаёт, связывает и ведёт по жизненному циклу"),
                                            opt("A bean is a static field shared by the whole application",
                                                    "Бин — статическое поле, общее для всего приложения"),
                                            opt("A bean exists only in XML files",
                                                    "Бин существует только в XML-файлах"))),
                            new StarterContent.StarterQuestion(
                                    "Which are the ways to declare a bean in Spring?",
                                    "Какими способами можно объявить бин в Spring?",
                                    2,
                                    "Beans come from component scanning of stereotype annotations such as @Component and @Service, from @Bean methods in @Configuration classes, and from XML, which is the older style.",
                                    "Бины появляются из сканирования стереотипных аннотаций, например @Component и @Service, из методов @Bean в классах @Configuration и из XML, который считается более старым способом.",
                                    List.of(
                                            opt("Only by calling new inside main()",
                                                    "Только вызовом new внутри main()"),
                                            opt("Only in a JSON file read at start-up",
                                                    "Только в JSON-файле, который читается при запуске"),
                                            opt("Stereotype annotations, @Bean methods in @Configuration classes, and XML configuration",
                                                    "Стереотипные аннотации, методы @Bean в классах @Configuration и XML-конфигурация"),
                                            opt("Only through @Autowired fields",
                                                    "Только через поля с @Autowired"))),
                            new StarterContent.StarterQuestion(
                                    "Which bean scopes can be used in any Spring application, not only in web applications?",
                                    "Какие области видимости бинов доступны в любом приложении Spring, а не только в веб-приложениях?",
                                    0,
                                    "singleton and prototype work in any context. request, session, application and websocket need a web application context.",
                                    "singleton и prototype работают в любом контексте. request, session, application и websocket требуют веб-контекста.",
                                    List.of(
                                            opt("singleton and prototype", "singleton и prototype"),
                                            opt("request and session", "request и session"),
                                            opt("application and websocket", "application и websocket"),
                                            opt("All six scopes", "Все шесть областей"))))));

    private ContentJavaInterviewVideo() {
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
