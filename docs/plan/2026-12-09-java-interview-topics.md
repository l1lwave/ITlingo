# Java interview topics (research summary for ContentJavaInterview)

Date: 2026-12-09. Source: researcher report (search results and article summaries only; the full pages were not
opened). Before a question goes into the seed, its key point must be checked against the official Java SE 17
documentation and the Spring Boot 3.2 reference. Java 17 is the target; Java 21 topics (virtual threads) are out.

Order: basic → hard. Each group is one topic in ContentJavaInterview. Write our own wording; do not copy
article questions.

## 1. Java core basics
- `==` vs `equals`: `==` compares references, `equals` compares content.
- String pool and immutability; `new String` creates a separate object.
- String vs StringBuilder vs StringBuffer: StringBuffer is synchronised, StringBuilder is not.
- Primitives vs wrappers: autoboxing; Integer cache for -128..127; NPE on unboxing null.
- `final`, `finally`, `finalize` are three different things; `finalize` is deprecated.
- Checked vs unchecked exceptions (unchecked extend RuntimeException).
- try-with-resources: the resource implements AutoCloseable and is closed automatically.
- Java passes arguments by value; for objects the reference value is copied.
- JDK vs JRE vs JVM.
- Java 17 features: records, sealed classes, text blocks, switch expressions, `var`.

## 2. OOP, equals and hashCode
- Four pillars: encapsulation, inheritance, polymorphism, abstraction.
- Overloading is resolved at compile time; overriding at run time.
- Abstract class vs interface (interfaces: no state; default methods; a class may implement many).
- equals/hashCode contract: equal objects must have equal hash codes; the reverse is not required.
- Overriding equals without hashCode breaks HashMap and HashSet lookups.
- Mutable keys in a HashMap: changing fields after insertion loses the entry.
- Immutable class: final class, final fields, no setters, defensive copies.
- Composition vs inheritance; SOLID basics.

## 3. Collections and generics
- ArrayList vs LinkedList: index access O(1) vs O(n); insertion cost.
- HashMap internals: hashCode picks the bucket, equals confirms the key; collisions are chained and, since Java 8, become a tree when long (phrase questions for Java 8+).
- HashMap vs Hashtable vs ConcurrentHashMap: thread safety, null keys, locking granularity.
- HashSet vs LinkedHashSet vs TreeSet: ordering and cost.
- Fail-fast iterators and ConcurrentModificationException.
- Comparable vs Comparator.
- Generics and type erasure; `List<int>` is not allowed.
- Wildcards: `? extends` to read, `? super` to write (PECS).
- Streams: intermediate operations are lazy; a terminal operation runs the pipeline.

## 4. Concurrency basics
- `Thread` vs `Runnable`; `start()` creates a new thread, `run()` runs in the current one.
- Thread states: NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED.
- `synchronized` gives mutual exclusion and visibility.
- `volatile` gives visibility and ordering, not atomicity of compound actions (`count++`).
- Race condition and deadlock; avoid deadlock with one lock order.
- `wait`/`notify` release the monitor; `sleep` does not.
- ExecutorService and thread pools; shutdown.
- Atomic classes and compare-and-set.
- CompletableFuture for asynchronous chains.

## 5. JVM and memory
- Heap vs stack: objects on the heap; method frames and locals on the thread stack.
- Memory areas: Metaspace, young and old generations.
- GC: reachability from GC roots; generational hypothesis; minor vs major GC; stop-the-world pauses.
- G1 is the default collector since Java 9 (not Parallel GC).
- OutOfMemoryError vs StackOverflowError.
- Memory leaks: static collections, forgotten listeners, ThreadLocal not removed.
- Class loading: bootstrap, platform, application loaders; parent delegation.
- JIT compilation of hot code.
- Strong, soft, weak references.

## 6. Spring basics (Spring Boot 3.2, Java 17, jakarta.* packages)
- IoC and dependency injection.
- Constructor injection is preferred (immutability, testability); field injection is discouraged.
- Bean scopes: singleton by default; prototype, request, session.
- `@Component`, `@Service`, `@Repository`, `@Bean`.
- `@SpringBootApplication` = configuration + auto-configuration + component scan.
- Auto-configuration and starters.
- `@Transactional` works through a proxy: it does not apply to self-invocation or private methods.
- Bean lifecycle: creation, injection, `@PostConstruct`, destruction.
- `@RestController` and `@RequestMapping`; validation and error handling.
- Spring Data JPA: repositories; lazy loading and the N+1 problem.
- Circular dependencies are not allowed by default since Spring Boot 2.6.

## Sources (search results only; verify before use)
- roadmap.sh Java questions: https://roadmap.sh/questions/java
- builtin.com Java interview questions: https://builtin.com/software-engineering-perspectives/java-interview-questions
- freeCodeCamp Java interview handbook: https://www.freecodecamp.org/news/java-interview-prep-handbook/
- CalliCoder core Java questions: https://www.callicoder.com/core-java-interview-questions-answers/
- roadmap.sh Spring Boot questions: https://roadmap.sh/questions/spring-boot
- Baeldung Spring interview questions: https://www.baeldung.com/spring-interview-questions
- CoderPad Spring interview questions: https://coderpad.io/interview-questions/spring-interview-questions/
