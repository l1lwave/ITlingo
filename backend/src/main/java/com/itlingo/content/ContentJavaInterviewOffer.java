package com.itlingo.content;

import java.util.Arrays;
import java.util.List;

/**
 * Java interview starter topics for the {@code java} course (PROGRAMMING), built from a second mock junior
 * interview digest. Each digest item is either placed in one topic here or skipped because it repeats a question
 * of {@link ContentJavaInterview}, {@link ContentJavaInterviewSections} or {@link ContentJavaInterviewVideo}, or
 * because its fact could not be confirmed. Where the digest was vague or wrong, the question states the correct
 * fact. The course argument of every topic is {@code "java"}.
 *
 * <p>{@link StarterContent#TOPICS} appends this list right after {@link ContentJavaInterviewVideo}. Read the list
 * only through {@link StarterContent#TOPICS}, never directly: StarterContent must be initialized first, otherwise
 * the class-initialization cycle between the two classes leaves this list null while TOPICS is built.
 */
final class ContentJavaInterviewOffer {

    /** The Java interview topics from the second mock interview. The course is "java" for every topic. */
    static final List<StarterContent.StarterTopic> TOPICS = List.of(

            // 1. Collections: iteration order of the three common maps.
            new StarterContent.StarterTopic("java", "java-interview-collections-offer",
                    "Collections", "Коллекции",
                    "Iteration order of HashMap, LinkedHashMap and TreeMap.",
                    "Порядок обхода HashMap, LinkedHashMap и TreeMap.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which statement about the iteration order of HashMap, LinkedHashMap and TreeMap is correct?",
                                    "Какое утверждение о порядке обхода HashMap, LinkedHashMap и TreeMap верно?",
                                    1,
                                    "HashMap iterates in an order that depends on hash buckets and can change after a resize. LinkedHashMap keeps insertion order with a linked list, and TreeMap keeps keys sorted by their natural order or by a Comparator.",
                                    "Порядок обхода HashMap зависит от корзин хеша и может меняться после увеличения таблицы. LinkedHashMap хранит порядок вставки с помощью связного списка, а TreeMap хранит ключи отсортированными по естественному порядку или по Comparator.",
                                    List.of(
                                            opt("HashMap keeps keys in insertion order, and LinkedHashMap sorts them",
                                                    "HashMap сохраняет ключи в порядке вставки, а LinkedHashMap сортирует их"),
                                            opt("LinkedHashMap keeps insertion order, TreeMap keeps keys sorted, and HashMap makes no order promise",
                                                    "LinkedHashMap сохраняет порядок вставки, TreeMap хранит ключи отсортированными, а HashMap не даёт гарантий порядка"),
                                            opt("TreeMap keeps keys in insertion order, and HashMap sorts them by hashCode()",
                                                    "TreeMap сохраняет ключи в порядке вставки, а HashMap сортирует их по hashCode()"),
                                            opt("All three keep keys sorted by their natural order",
                                                    "Все три хранят ключи отсортированными по естественному порядку")))))
            ,
            // 2. Databases: indexes, unique constraints and row locks in PostgreSQL.
            new StarterContent.StarterTopic("java", "java-interview-databases-offer",
                    "Databases and locking", "Базы данных и блокировки",
                    "Index trade-offs and column order in PostgreSQL, UNIQUE with NULL, and optimistic versus pessimistic locking.",
                    "Компромиссы индексов и порядок колонок в PostgreSQL, UNIQUE с NULL, оптимистичная и пессимистичная блокировка.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which statement about indexes in PostgreSQL is correct?",
                                    "Какое утверждение об индексах в PostgreSQL верно?",
                                    2,
                                    "An index speeds up lookups, range scans and joins, but every insert and update must maintain it, and it takes disk space. CREATE INDEX builds a B-tree unless another access method is named with USING.",
                                    "Индекс ускоряет поиск, диапазонные выборки и соединения, но каждая вставка и обновление должны его поддерживать, а он занимает место на диске. CREATE INDEX строит B-tree, если другой метод доступа не указан через USING.",
                                    List.of(
                                            opt("An index always makes queries faster, so it never has a cost for writes",
                                                    "Индекс всегда ускоряет запросы, поэтому у него нет цены для записи"),
                                            opt("The default index type is hash, and it is the only type that supports range scans",
                                                    "Тип индекса по умолчанию — hash, и только он поддерживает диапазонные выборки"),
                                            opt("Lookups, range scans and joins can use an index, while writes also maintain it and it takes disk space; the default type is B-tree",
                                                    "Поиск, диапазонные выборки и соединения могут использовать индекс, а записи его также поддерживают и он занимает место; тип по умолчанию — B-tree"),
                                            opt("An index is a second copy of the table that is synchronized with the table only at night",
                                                    "Индекс — вторая копия таблицы, которая синхронизируется с таблицей только ночью"))),
                            new StarterContent.StarterQuestion(
                                    "A B-tree index is created on (last_name, first_name). Which statement is correct?",
                                    "Создан B-tree индекс по (last_name, first_name). Какое утверждение верно?",
                                    0,
                                    "A composite B-tree index is sorted by the first column, and within equal first values by the second. It helps most with conditions that start with the first column, so the column order in the definition matters.",
                                    "Составной B-tree индекс упорядочен по первой колонке, а внутри равных значений первой — по второй. Он лучше всего помогает условиям, которые начинаются с первой колонки, поэтому порядок колонок в определении важен.",
                                    List.of(
                                            opt("The entries are ordered by last_name, and within equal last names by first_name",
                                                    "Записи упорядочены по last_name, а внутри одинаковых last_name — по first_name"),
                                            opt("The entries are ordered by first_name first, and last_name only breaks ties",
                                                    "Записи сначала упорядочены по first_name, а last_name только разрывает ничьи"),
                                            opt("The column order does not matter, only the set of columns in the index",
                                                    "Порядок колонок не важен, важен только набор колонок в индексе"),
                                            opt("Each column gets its own separate tree, so one index is really two indexes",
                                                    "Каждая колонка получает собственное дерево, поэтому один индекс — это на самом деле два индекса"))),
                            new StarterContent.StarterQuestion(
                                    "In PostgreSQL, a UNIQUE column allows NULL. Two rows both have NULL in that column. What happens?",
                                    "В PostgreSQL колонка с UNIQUE допускает NULL. Две строки имеют NULL в этой колонке. Что произойдёт?",
                                    3,
                                    "By default NULL is not equal to NULL, so the uniqueness check does not treat two NULL values as duplicates and both rows are accepted. A PRIMARY KEY, in contrast, never allows NULL.",
                                    "По умолчанию NULL не равен NULL, поэтому проверка уникальности не считает два NULL дубликатами, и обе строки принимаются. PRIMARY KEY, напротив, никогда не допускает NULL.",
                                    List.of(
                                            opt("The second insert fails, because a UNIQUE column can hold only one NULL in total",
                                                    "Вторая вставка падает, потому что в колонке UNIQUE может быть только один NULL"),
                                            opt("The database replaces the second NULL with the next free number",
                                                    "База заменяет второй NULL следующим свободным числом"),
                                            opt("Both rows are stored only if the column is also declared NOT NULL",
                                                    "Обе строки сохраняются только если колонка также объявлена NOT NULL"),
                                            opt("Both rows are accepted, because two NULL values are not considered equal by the uniqueness check",
                                                    "Обе строки принимаются, потому что проверка уникальности не считает два NULL равными"))),
                            new StarterContent.StarterQuestion(
                                    "What does SELECT ... FOR UPDATE do in PostgreSQL?",
                                    "Что делает SELECT ... FOR UPDATE в PostgreSQL?",
                                    1,
                                    "FOR UPDATE locks the selected rows until the transaction ends. Other transactions that try to change or lock those rows wait; only the selected rows are locked, not the whole table.",
                                    "FOR UPDATE блокирует выбранные строки до конца транзакции. Другие транзакции, которые пытаются изменить или заблокировать эти строки, ждут; блокируются только выбранные строки, а не вся таблица.",
                                    List.of(
                                            opt("It locks the whole table for every reader until the commit",
                                                    "Блокирует всю таблицу для всех читателей до commit"),
                                            opt("It locks the selected rows, and other transactions that try to change them wait until this transaction ends",
                                                    "Блокирует выбранные строки, и другие транзакции, которые пытаются их изменить, ждут окончания этой транзакции"),
                                            opt("It compares a version column and fails if the value has changed",
                                                    "Сравнивает колонку версии и падает, если значение изменилось"),
                                            opt("It copies the selected rows into a temporary table for the session",
                                                    "Копирует выбранные строки во временную таблицу сессии"))),
                            new StarterContent.StarterQuestion(
                                    "A table has a version column. An UPDATE with WHERE id = ? AND version = ? reports 0 affected rows. What does that mean for optimistic locking?",
                                    "В таблице есть колонка version. UPDATE с условием WHERE id = ? AND version = ? сообщает о 0 затронутых строках. Что это значит для оптимистичной блокировки?",
                                    0,
                                    "Another transaction changed the row after this one read it, so the version no longer matches. The application must reload the data and retry, or report the conflict; JPA raises an optimistic lock exception in this case.",
                                    "Другая транзакция изменила строку после того, как эта транзакция её прочитала, поэтому версия больше не совпадает. Приложение должно перечитать данные и повторить операцию или сообщить о конфликте; в этом случае JPA выбрасывает исключение оптимистичной блокировки.",
                                    List.of(
                                            opt("Another transaction changed the row after it was read, so this update lost the race and must be retried or reported",
                                                    "Другая транзакция изменила строку после её чтения, поэтому это обновление проиграло гонку и его нужно повторить или сообщить об ошибке"),
                                            opt("The row is locked by another transaction and the update is waiting in a queue",
                                                    "Строка заблокирована другой транзакцией, и обновление ждёт в очереди"),
                                            opt("The table has no primary key, so the update was silently ignored",
                                                    "В таблице нет первичного ключа, поэтому обновление молча проигнорировано"),
                                            opt("The version column is incremented automatically and the update succeeded",
                                                    "Колонка version увеличивается автоматически, и обновление прошло успешно")))))
            ,
            // 3. Hibernate and Spring Data JPA: ID generation, derived queries, native queries, entity graphs.
            new StarterContent.StarterTopic("java", "java-interview-hibernate-offer",
                    "Hibernate and Spring Data JPA", "Hibernate и Spring Data JPA",
                    "ID generation for batch inserts, derived repository methods, native queries and entity graphs.",
                    "Генерация id для пакетной вставки, методы репозитория по имени, нативные запросы и графы сущностей.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which setup suits batch inserts of many rows into PostgreSQL through Hibernate?",
                                    "Какая настройка подходит для пакетной вставки многих строк в PostgreSQL через Hibernate?",
                                    2,
                                    "A SEQUENCE generator with allocationSize lets Hibernate fetch ids in blocks and keeps JDBC batching on. IDENTITY makes each insert run alone, because the generated id must be read back at once, and that disables batching.",
                                    "Генератор SEQUENCE с allocationSize позволяет Hibernate получать id блоками и сохраняет пакетную отправку JDBC. IDENTITY заставляет каждую вставку выполняться отдельно, потому что сгенерированный id нужно сразу прочитать, а это отключает батчинг.",
                                    List.of(
                                            opt("IDENTITY, because the database then returns the ids of the whole batch at once",
                                                    "IDENTITY, потому что база тогда возвращает id всего пакета сразу"),
                                            opt("A random UUID per row, with batching turned off in the database",
                                                    "Случайный UUID для каждой строки с выключенным пакетированием в базе"),
                                            opt("SEQUENCE with allocationSize, so ids come in blocks and JDBC batching stays on",
                                                    "SEQUENCE с allocationSize: id выдаются блоками, а пакетная отправка JDBC остаётся включённой"),
                                            opt("A static counter in a utility class, incremented by each entity constructor",
                                                    "Статический счётчик в утилитарном классе, который увеличивает конструктор каждой сущности"))),
                            new StarterContent.StarterQuestion(
                                    "In Spring Data JPA, how do you find users by name without writing SQL or an implementation class?",
                                    "Как в Spring Data JPA найти пользователей по имени без SQL и без класса реализации?",
                                    2,
                                    "Declare a method such as findByName(String name) in the repository interface. Spring Data builds the query from the method name at startup, so no implementation is needed. Use @Query only when the derived name is not enough.",
                                    "Объявите в интерфейсе репозитория метод вроде findByName(String name). Spring Data строит запрос по имени метода при старте, поэтому реализация не нужна. @Query нужна только тогда, когда имени метода недостаточно.",
                                    List.of(
                                            opt("Write a class that implements the repository and writes the SQL for each method by hand",
                                                    "Написать класс, который реализует репозиторий и вручную пишет SQL для каждого метода"),
                                            opt("Add a static findByName method to the User entity",
                                                    "Добавить статический метод findByName в сущность User"),
                                            opt("Declare a method such as findByName(String name) in the repository interface; Spring Data generates the query",
                                                    "Объявить метод вроде findByName(String name) в интерфейсе репозитория; запрос сгенерирует Spring Data"),
                                            opt("Call entityManager.createQuery in the controller, since repositories cannot run queries",
                                                    "Вызвать entityManager.createQuery в контроллере, так как репозитории не умеют выполнять запросы"))),
                            new StarterContent.StarterQuestion(
                                    "How do you run a native SQL query from a Spring Data repository method?",
                                    "Как выполнить нативный SQL-запрос из метода репозитория Spring Data?",
                                    3,
                                    "Put the SQL in @Query and set nativeQuery = true. Without that flag, @Query expects JPQL, which uses entity and field names rather than table and column names.",
                                    "Поместите SQL в @Query и укажите nativeQuery = true. Без этого флага @Query ожидает JPQL, в котором используются имена сущностей и полей, а не таблиц и колонок.",
                                    List.of(
                                            opt("Add @Native on the method, since @Query always uses JPQL",
                                                    "Добавить @Native на метод, так как @Query всегда использует JPQL"),
                                            opt("Use @Query with nativeQuery = false, which runs the text as raw SQL against the table names",
                                                    "Использовать @Query с nativeQuery = false, который выполняет текст как сырой SQL по именам таблиц"),
                                            opt("Call a Java method named nativeQuery() on the repository",
                                                    "Вызвать Java-метод nativeQuery() у репозитория"),
                                            opt("Put the SQL in @Query(value = <sql>, nativeQuery = true), so the text is sent to the database as SQL",
                                                    "Поместить SQL в @Query(value = <sql>, nativeQuery = true), и текст уйдёт в базу как SQL"))),
                            new StarterContent.StarterQuestion(
                                    "Where can an entity graph be defined for loading related data in one query?",
                                    "Где можно задать граф сущностей, чтобы загрузить связанные данные одним запросом?",
                                    1,
                                    "@NamedEntityGraph is placed on the entity class and given a name. @EntityGraph on a Spring Data repository method either refers to such a named graph or lists the attributes to fetch, so the provider loads them with that query.",
                                    "@NamedEntityGraph ставится на класс сущности и получает имя. @EntityGraph на методе репозитория Spring Data либо ссылается на такой именованный граф, либо перечисляет атрибуты для загрузки, и провайдер загружает их этим запросом.",
                                    List.of(
                                            opt("Only in application.yml, as a property of the datasource",
                                                    "Только в application.yml, как свойство источника данных"),
                                            opt("On the entity class with @NamedEntityGraph, or on a repository method with @EntityGraph",
                                                    "На классе сущности с @NamedEntityGraph или на методе репозитория с @EntityGraph"),
                                            opt("Inside the @Transactional annotation, as a list of fetch modes",
                                                    "Внутри аннотации @Transactional, как список режимов выборки"),
                                            opt("In the controller method, using @GetMapping with a fetch parameter",
                                                    "В методе контроллера, через @GetMapping с параметром выборки")))))
            ,
            // 4. Transactions: propagation, default isolation, rollback rules.
            new StarterContent.StarterTopic("java", "java-interview-transactions-offer",
                    "Transactions in Spring", "Транзакции в Spring",
                    "REQUIRED versus REQUIRES_NEW, the default isolation level, and what rolls back.",
                    "REQUIRED и REQUIRES_NEW, уровень изоляции по умолчанию и что откатывается.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "A method with REQUIRED calls a method marked REQUIRES_NEW while an outer transaction is active. What happens to the inner call?",
                                    "Метод с REQUIRED вызывает метод с REQUIRES_NEW, внешняя транзакция активна. Что происходит с внутренним вызовом?",
                                    3,
                                    "REQUIRES_NEW suspends the outer transaction and starts a new one for the inner method, which commits or rolls back on its own. REQUIRED would simply join the outer transaction.",
                                    "REQUIRES_NEW приостанавливает внешнюю транзакцию и открывает новую для внутреннего метода, которая фиксируется или откатывается сама по себе. REQUIRED просто присоединился бы к внешней транзакции.",
                                    List.of(
                                            opt("It joins the outer transaction, exactly like REQUIRED",
                                                    "Он присоединяется к внешней транзакции, точно так же как REQUIRED"),
                                            opt("It throws an exception, because nested transactions are not allowed",
                                                    "Он выбрасывает исключение, потому что вложенные транзакции запрещены"),
                                            opt("It runs the inner method without any transaction",
                                                    "Он выполняет внутренний метод без транзакции"),
                                            opt("It suspends the outer transaction and runs the inner method in a new one, committed or rolled back on its own",
                                                    "Он приостанавливает внешнюю транзакцию и выполняет внутренний метод в новой, которая фиксируется или откатывается сама по себе"))),
                            new StarterContent.StarterQuestion(
                                    "A PostgreSQL project uses @Transactional without setting an isolation level. Which isolation level applies?",
                                    "Проект на PostgreSQL использует @Transactional без явного уровня изоляции. Какой уровень изоляции применится?",
                                    0,
                                    "Spring's default isolation is DEFAULT, which means the database default is used. The PostgreSQL default is READ COMMITTED; a stricter level must be set explicitly when it is needed.",
                                    "По умолчанию Spring использует уровень DEFAULT, то есть уровень по умолчанию самой базы. У PostgreSQL это READ COMMITTED; более строгий уровень задаётся явно, когда он нужен.",
                                    List.of(
                                            opt("READ COMMITTED, the PostgreSQL default",
                                                    "READ COMMITTED, уровень PostgreSQL по умолчанию"),
                                            opt("SERIALIZABLE, because Spring always chooses the strictest level",
                                                    "SERIALIZABLE, потому что Spring всегда выбирает самый строгий уровень"),
                                            opt("REPEATABLE READ, which is the default in every database",
                                                    "REPEATABLE READ, который является умолчанием во всех базах"),
                                            opt("READ UNCOMMITTED, so dirty reads are allowed by default",
                                                    "READ UNCOMMITTED, поэтому грязные чтения по умолчанию разрешены"))),
                            new StarterContent.StarterQuestion(
                                    "A @Transactional method inserts a row into the database, appends a line to a log file, then throws a RuntimeException. What remains afterwards?",
                                    "Метод с @Transactional вставляет строку в базу, дописывает строку в файл журнала и затем бросает RuntimeException. Что остаётся после этого?",
                                    2,
                                    "The database insert is rolled back together with the transaction. Appending to a file is not a database operation, so Spring cannot undo it, and the line stays in the file.",
                                    "Вставка в базу откатывается вместе с транзакцией. Запись в файл — не операция базы данных, поэтому Spring её отменить не может, и строка остаётся в файле.",
                                    List.of(
                                            opt("Both the row and the file line are rolled back",
                                                    "Откатываются и строка, и строка в файле"),
                                            opt("Neither, because a RuntimeException commits the transaction first",
                                                    "Ничего не откатывается, потому что RuntimeException сначала фиксирует транзакцию"),
                                            opt("The row is rolled back, but the file line stays, because the file write is not part of the transaction",
                                                    "Строка откатывается, а строка в файле остаётся, потому что запись в файл не входит в транзакцию"),
                                            opt("The file line is removed, but the row stays in the table",
                                                    "Строка в файле удаляется, а строка в таблице остаётся"))),
                            new StarterContent.StarterQuestion(
                                    "A @Transactional method throws a checked exception such as IOException, and no rollbackFor is set. What does Spring do with the transaction?",
                                    "Метод с @Transactional бросает проверяемое исключение, например IOException, и rollbackFor не задан. Что Spring делает с транзакцией?",
                                    1,
                                    "By default Spring rolls back only on RuntimeException and Error. A checked exception leads to a commit, so rollbackFor = Exception.class, or a specific class, is needed to roll back on it.",
                                    "По умолчанию Spring откатывает транзакцию только при RuntimeException и Error. При проверяемом исключении транзакция фиксируется, поэтому для отката нужен rollbackFor = Exception.class или конкретный класс.",
                                    List.of(
                                            opt("It rolls the transaction back, because every exception triggers a rollback",
                                                    "Откатывает транзакцию, потому что любое исключение вызывает откат"),
                                            opt("It commits the transaction, because only RuntimeException and Error roll it back by default",
                                                    "Фиксирует транзакцию, потому что по умолчанию откат вызывают только RuntimeException и Error"),
                                            opt("It rolls back only if the method is public",
                                                    "Откатывает, только если метод публичный"),
                                            opt("It can never roll back, because checked exceptions are not allowed in transactions",
                                                    "Никогда не откатывает, потому что проверяемые исключения не допускаются в транзакциях")))))
            ,
            // 5. Spring profiles.
            new StarterContent.StarterTopic("java", "java-interview-spring-profiles-offer",
                    "Spring profiles", "Профили Spring",
                    "What a Spring profile is and how it selects beans per environment.",
                    "Что такое профиль Spring и как он выбирает бины для окружения.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "What is a Spring profile?",
                                    "Что такое профиль Spring?",
                                    2,
                                    "A profile is a named group of beans and configuration, such as dev, test or prod, that is used only when the profile is active, for example through spring.profiles.active. One code base can then run with different settings in each environment.",
                                    "Профиль — именованный набор бинов и настроек, например dev, test или prod, который используется только тогда, когда профиль активен, например через spring.profiles.active. Так один код может работать с разными настройками в каждом окружении.",
                                    List.of(
                                            opt("A user's saved login profile, kept in the HTTP session",
                                                    "Сохранённый профиль входа пользователя в HTTP-сессии"),
                                            opt("A Maven build profile only, with no effect on the running application",
                                                    "Только профиль сборки Maven, без влияния на работающее приложение"),
                                            opt("A named set of beans and configuration that is used only when its profile is active, such as dev, test or prod",
                                                    "Именованный набор бинов и настроек, который используется только тогда, когда его профиль активен, например dev, test или prod"),
                                            opt("A JVM option that sets the heap size for each environment",
                                                    "Опция JVM, которая задаёт размер кучи для каждого окружения")))))
            ,
            // 6. HTTP: where request data goes, and the HTTP clients Spring offers.
            new StarterContent.StarterTopic("java", "java-interview-http-offer",
                    "HTTP requests and clients", "HTTP-запросы и клиенты",
                    "Where data can be sent in an HTTP request, and how OpenFeign and WebClient differ from other clients.",
                    "Куда можно положить данные в HTTP-запросе и чем OpenFeign и WebClient отличаются от других клиентов.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which parts of an HTTP request can carry data sent to the server?",
                                    "Какие части HTTP-запроса могут нести данные, которые отправляются на сервер?",
                                    2,
                                    "Data can travel in the path (for example /users/42), in query parameters (?page=2), in headers (for example Authorization) and in the request body (for example JSON in a POST). The choice depends on the meaning of the data and on the HTTP method.",
                                    "Данные можно передавать в пути (например, /users/42), в параметрах запроса (?page=2), в заголовках (например, Authorization) и в теле запроса (например, JSON в POST). Выбор зависит от смысла данных и HTTP-метода.",
                                    List.of(
                                            opt("Only the request body, and only for POST requests",
                                                    "Только тело запроса и только для POST-запросов"),
                                            opt("Only the headers, because the URL is fixed by the server",
                                                    "Только заголовки, потому что URL задаёт сервер"),
                                            opt("The path, the query parameters, the headers and the request body",
                                                    "Путь, параметры запроса, заголовки и тело запроса"),
                                            opt("Only query parameters, and only for GET requests",
                                                    "Только параметры запроса и только для GET-запросов"))),
                            new StarterContent.StarterQuestion(
                                    "Which client generates an implementation from an interface annotated with @FeignClient?",
                                    "Какой клиент генерирует реализацию по интерфейсу с аннотацией @FeignClient?",
                                    3,
                                    "Spring Cloud OpenFeign creates a declarative HTTP client at runtime from an interface, so calls look like ordinary method calls. RestTemplate, WebClient and Apache HttpClient need the request to be built in code.",
                                    "Spring Cloud OpenFeign создаёт декларативный HTTP-клиент во время работы из интерфейса, поэтому вызовы выглядят как обычные вызовы методов. RestTemplate, WebClient и Apache HttpClient требуют собирать запрос в коде.",
                                    same("RestTemplate", "WebClient", "Apache HttpClient", "Spring Cloud OpenFeign")),
                            new StarterContent.StarterQuestion(
                                    "Which statement about WebClient in Spring is correct?",
                                    "Какое утверждение о WebClient в Spring верно?",
                                    0,
                                    "WebClient is a non-blocking HTTP client from Spring WebFlux. Its calls return reactive types such as Mono and Flux, which the caller subscribes to.",
                                    "WebClient — неблокирующий HTTP-клиент из Spring WebFlux. Его вызовы возвращают реактивные типы, такие как Mono и Flux, на которые подписывается вызывающий код.",
                                    List.of(
                                            opt("It is a non-blocking client whose calls return reactive types such as Mono and Flux",
                                                    "Это неблокирующий клиент, вызовы которого возвращают реактивные типы, например Mono и Flux"),
                                            opt("It blocks the calling thread and always returns a plain String",
                                                    "Он блокирует вызывающий поток и всегда возвращает обычную строку String"),
                                            opt("It is the only Spring client that can send a request body",
                                                    "Это единственный клиент Spring, который может отправить тело запроса"),
                                            opt("It works only inside Java EE servlets and cannot call other services",
                                                    "Он работает только внутри сервлетов Java EE и не может вызывать другие сервисы")))))
            ,
            // 7. Coding task: count socks by colour, keep the colours with an odd count.
            new StarterContent.StarterTopic("java", "java-interview-coding-offer",
                    "Coding: socks by colour", "Код: носки по цвету",
                    "Counting items with a HashMap and filtering by parity, in plain Java.",
                    "Подсчёт элементов в HashMap и фильтрация по чётности на обычной Java.",
                    List.of(
                            new StarterContent.StarterQuestion(
                                    "Which line correctly adds one sock of colour color to a Map<String, Integer> named counts?",
                                    "Какая строка правильно добавляет один носок цвета color в Map<String, Integer> с именем counts?",
                                    0,
                                    "getOrDefault returns 0 for a colour that is not yet in the map, so the first sock gives 1 and each next one adds 1. get(color) returns null for a new colour, and unboxing that null throws a NullPointerException.",
                                    "getOrDefault возвращает 0 для цвета, которого ещё нет в карте, поэтому первый носок даёт 1, а каждый следующий добавляет 1. get(color) для нового цвета возвращает null, а распаковка этого null вызывает NullPointerException.",
                                    same("counts.put(color, counts.getOrDefault(color, 0) + 1);",
                                            "counts.put(color, counts.get(color) + 1);",
                                            "counts.put(color, counts.size() + 1);",
                                            "counts.putIfAbsent(color, 1);")),
                            new StarterContent.StarterQuestion(
                                    "After the counts are known, which condition keeps only the colours that have an odd number of socks?",
                                    "Когда подсчёт готов, какое условие оставляет только цвета с нечётным числом носков?",
                                    2,
                                    "A number is odd when its remainder after division by 2 is 1, so count % 2 == 1 selects exactly those colours. count % 2 == 0 selects the even ones, and count / 2 == 1 is true for both 2 and 3, so it is not a parity check.",
                                    "Число нечётное, когда остаток от деления на 2 равен 1, поэтому count % 2 == 1 выбирает именно такие цвета. count % 2 == 0 выбирает чётные, а count / 2 == 1 истинно и для 2, и для 3, поэтому это не проверка чётности.",
                                    same("count % 2 == 0",
                                            "count / 2 == 1",
                                            "count % 2 == 1",
                                            "count == 2"))))
    );

    private ContentJavaInterviewOffer() {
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
