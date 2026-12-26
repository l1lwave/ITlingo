[Interview questions](README.md)

# Java 8
+ [What innovations appeared in Java 8 and JDK 8?](#what-innovations-appeared-in-java-8-and-jdk-8)
+ [What is a _"lambda"_? What is the structure and what are the features of using a lambda expression?](#what-is-a-lambda-what-is-the-structure-and-what-are-the-features-of-using-a-lambda-expression)
+ [Which variables can lambda expressions access?](#which-variables-can-lambda-expressions-access)
+ [How do you sort a list of strings using a lambda expression?](#how-do-you-sort-a-list-of-strings-using-a-lambda-expression)
+ [What is a "method reference"?](#what-is-a-method-reference)
+ [What kinds of method references do you know?](#what-kinds-of-method-references-do-you-know)
+ [Explain the expression `System.out::println`.](#explain-the-expression-systemoutprintln)
+ [What are "functional interfaces"?](#what-are-functional-interfaces)
+ [What are the functional interfaces `Function<T,R>`, `DoubleFunction<R>`, `IntFunction<R>` and `LongFunction<R>` for?](#what-are-the-functional-interfaces-functiontr-doublefunctionr-intfunctionr-and-longfunctionr-for)
+ [What are the functional interfaces `UnaryOperator<T>`, `DoubleUnaryOperator`, `IntUnaryOperator` and `LongUnaryOperator` for?](#what-are-the-functional-interfaces-unaryoperatort-doubleunaryoperator-intunaryoperator-and-longunaryoperator-for)
+ [What are the functional interfaces `BinaryOperator<T>`, `DoubleBinaryOperator`, `IntBinaryOperator` and `LongBinaryOperator` for?](#what-are-the-functional-interfaces-binaryoperatort-doublebinaryoperator-intbinaryoperator-and-longbinaryoperator-for)
+ [What are the functional interfaces `Predicate<T>`, `DoublePredicate`, `IntPredicate` and `LongPredicate` for?](#what-are-the-functional-interfaces-predicatet-doublepredicate-intpredicate-and-longpredicate-for)
+ [What are the functional interfaces `Consumer<T>`, `DoubleConsumer`, `IntConsumer` and `LongConsumer` for?](#what-are-the-functional-interfaces-consumert-doubleconsumer-intconsumer-and-longconsumer-for)
+ [What are the functional interfaces `Supplier<T>`, `BooleanSupplier`, `DoubleSupplier`, `IntSupplier` and `LongSupplier` for?](#what-are-the-functional-interfaces-suppliert-booleansupplier-doublesupplier-intsupplier-and-longsupplier-for)
+ [What is the functional interface `BiConsumer<T,U>` for?](#what-is-the-functional-interface-biconsumertu-for)
+ [What is the functional interface `BiFunction<T,U,R>` for?](#what-is-the-functional-interface-bifunctiontur-for)
+ [What is the functional interface `BiPredicate<T,U>` for?](#what-is-the-functional-interface-bipredicatetu-for)
+ [What are the functional interfaces of the form `_To_Function` for?](#what-are-the-functional-interfaces-of-the-form-_to_function-for)
+ [What are the functional interfaces `ToDoubleBiFunction<T,U>`, `ToIntBiFunction<T,U>` and `ToLongBiFunction<T,U>` for?](#what-are-the-functional-interfaces-todoublebifunctiontu-tointbifunctiontu-and-tolongbifunctiontu-for)
+ [What are the functional interfaces `ToDoubleFunction<T>`, `ToIntFunction<T>` and `ToLongFunction<T>` for?](#what-are-the-functional-interfaces-todoublefunctiont-tointfunctiont-and-tolongfunctiont-for)
+ [What are the functional interfaces `ObjDoubleConsumer<T>`, `ObjIntConsumer<T>` and `ObjLongConsumer<T>` for?](#what-are-the-functional-interfaces-objdoubleconsumert-objintconsumert-and-objlongconsumert-for)
+ [What is `StringJoiner`?](#what-is-stringjoiner)
+ [What are `default` methods of an interface?](#what-are-default-methods-of-an-interface)
+ [How do you call a `default` method of an interface in a class that implements this interface?](#how-do-you-call-a-default-method-of-an-interface-in-a-class-that-implements-this-interface)
+ [What is a `static` method of an interface?](#what-is-a-static-method-of-an-interface)
+ [How do you call a `static` method of an interface?](#how-do-you-call-a-static-method-of-an-interface)
+ [What is `Optional`?](#what-is-optional)
+ [What is `Stream`?](#what-is-stream)
+ [What ways of creating a stream exist?](#what-ways-of-creating-a-stream-exist)
+ [What is the difference between `Collection` and `Stream`?](#what-is-the-difference-between-collection-and-stream)
+ [What is the `collect()` method in streams for?](#what-is-the-collect-method-in-streams-for)
+ [What are the `forEach()` and `forEachOrdered()` methods in streams used for?](#what-are-the-foreach-and-foreachordered-methods-in-streams-used-for)
+ [What are the `map()`, `mapToInt()`, `mapToDouble()` and `mapToLong()` methods in streams for?](#what-are-the-map-maptoint-maptodouble-and-maptolong-methods-in-streams-for)
+ [What is the purpose of the `filter()` method in streams?](#what-is-the-purpose-of-the-filter-method-in-streams)
+ [What is the `limit()` method in streams for?](#what-is-the-limit-method-in-streams-for)
+ [What is the `sorted()` method in streams for?](#what-is-the-sorted-method-in-streams-for)
+ [What are the `flatMap()`, `flatMapToInt()`, `flatMapToDouble()` and `flatMapToLong()` methods in streams for?](#what-are-the-flatmap-flatmaptoint-flatmaptodouble-and-flatmaptolong-methods-in-streams-for)
+ [Tell about parallel processing in Java 8.](#tell-about-parallel-processing-in-java-8)
+ [What terminal stream operations do you know?](#what-terminal-stream-operations-do-you-know)
+ [What intermediate stream operations do you know?](#what-intermediate-stream-operations-do-you-know)
+ [How do you print 10 random numbers using `forEach()`?](#how-do-you-print-10-random-numbers-using-foreach)
+ [How can you print unique squares of numbers using the `map()` method?](#how-can-you-print-unique-squares-of-numbers-using-the-map-method)
+ [How do you print the number of empty strings using the `filter()` method?](#how-do-you-print-the-number-of-empty-strings-using-the-filter-method)
+ [How do you print 10 random numbers in ascending order?](#how-do-you-print-10-random-numbers-in-ascending-order)
+ [How do you find the maximum number in a set?](#how-do-you-find-the-maximum-number-in-a-set)
+ [How do you find the minimum number in a set?](#how-do-you-find-the-minimum-number-in-a-set)
+ [How do you get the sum of all numbers in a set?](#how-do-you-get-the-sum-of-all-numbers-in-a-set)
+ [How do you get the average value of all numbers?](#how-do-you-get-the-average-value-of-all-numbers)
+ [What additional methods for working with associative arrays (maps) appeared in Java 8?](#what-additional-methods-for-working-with-associative-arrays-maps-appeared-in-java-8)
+ [What is `LocalDateTime`?](#what-is-localdatetime)
+ [What is `ZonedDateTime`?](#what-is-zoneddatetime)
+ [How do you get the current date using the Date Time API from Java 8?](#how-do-you-get-the-current-date-using-the-date-time-api-from-java-8)
+ [How do you add 1 week, 1 month, 1 year, 10 years to the current date using the Date Time API?](#how-do-you-add-1-week-1-month-1-year-10-years-to-the-current-date-using-the-date-time-api)
+ [How do you get the next Tuesday using the Date Time API?](#how-do-you-get-the-next-tuesday-using-the-date-time-api)
+ [How do you get the second Saturday of the current month using the Date Time API?](#how-do-you-get-the-second-saturday-of-the-current-month-using-the-date-time-api)
+ [How do you get the current time with millisecond precision using the Date Time API?](#how-do-you-get-the-current-time-with-millisecond-precision-using-the-date-time-api)
+ [How do you get the current local time with millisecond precision using the Date Time API?](#how-do-you-get-the-current-local-time-with-millisecond-precision-using-the-date-time-api)
+ [How do you define a repeatable annotation?](#how-do-you-define-a-repeatable-annotation)
+ [What is `Nashorn`?](#what-is-nashorn)
+ [What is `jjs`?](#what-is-jjs)
+ [What class appeared in Java 8 for encoding/decoding data?](#what-class-appeared-in-java-8-for-encodingdecoding-data)
+ [How do you create a Base64 encoder and decoder?](#how-do-you-create-a-base64-encoder-and-decoder)

## What innovations appeared in Java 8 and JDK 8?
+ Default methods of interfaces;
+ Lambda expressions;
+ Functional interfaces;
+ References to methods and constructors;
+ Repeatable annotations;
+ Annotations on data types;
+ Reflection for method parameters;
+ _Stream API_ for working with collections;
+ Parallel sorting of arrays;
+ A new API for working with dates and times;
+ A new JavaScript engine _Nashorn_;
+ Several new classes added for thread-safe work;
+ A new API for `Calendar` and `Locale`;
+ Support for _Unicode 6.2.0_;
+ A standard class for working with _Base64_ added;
+ Support for unsigned arithmetic added;
+ Improved performance of the constructor `java.lang.String(byte[], *)` and of the method `java.lang.String.getBytes()`;
+ A new implementation of `AccessController.doPrivileged`, allowing a subset of privileges to be set without checking all the other levels of access;
+ _Password-based_ algorithms became more robust;
+ Support for _SSL/TLS Server Name Indication (SNI)_ added to _JSSE Server_;
+ The key store (KeyStore) was improved;
+ The _SHA-224_ algorithm was added;
+ The _JDBC - ODBC_ bridge was removed;
+ _PermGen_ was removed, and the way class metadata is stored was changed;
+ The ability to create profiles for the Java SE platform, which include not the whole platform but some part of it;
+ Tooling
    + The utility `jjs` was added for using _JavaScript Nashorn_;
    + The `java` command can run _JavaFX_ applications;
    + The utility `jdeps` was added for analyzing _.class_ files.

[Back to contents](#java-8)

## What is a _"lambda"_? What is the structure and what are the features of using a lambda expression?
A __lambda__ is a set of instructions that can be isolated into a separate variable and then called many times in different places of the program.

The basis of a lambda expression is the _lambda operator_, which is the arrow `->`. This operator splits the lambda expression into two parts: the left part contains the list of parameters of the expression, and the right part is, in fact, the body of the lambda expression, where all the actions are performed.

A lambda expression does not execute by itself; it forms the implementation of the method defined in a functional interface. It is important that the functional interface must contain only one single method without an implementation.

```java
interface Operationable {
    int calculate(int x, int y);
}

public static void main(String[] args) {
    Operationable operation = (x, y) -> x + y;     
    int result = operation.calculate(10, 20);
    System.out.println(result); //30
}
```

In fact, lambda expressions are, in a sense, a shortened form of the inner anonymous classes that were used in Java earlier.

+ _Deferred execution of a lambda expression_ - it is defined once in one place of the program, is called when necessary, any number of times and in an arbitrary place of the program.

+ _Parameters of a lambda expression_ must correspond in type to the parameters of the method of the functional interface:

```java
operation = (int x, int y) -> x + y;
// When writing the lambda expression itself, the type of the parameters is allowed not to be specified:
(x, y) -> x + y;
// If the method does not accept any parameters, empty parentheses are written, for example,
() -> 30 + 20;
// If the method accepts only one parameter, the parentheses can be omitted:
n -> n * n;
```

+ _Void lambda expressions_ are not required to return any value.

```java
interface Printable {
    void print(String s);
}
 
public static void main(String[] args) {
    Printable printer = s -> System.out.println(s);
    printer.print("Hello, world");
}
```

+ _Block lambda expressions_ are enclosed in curly braces. Block lambda expressions can use inner nested blocks, loops, `if` and `switch` constructs, create variables, etc. If a block lambda expression must return a value, the `return` statement is used explicitly:

```java
Operationable operation = (int x, int y) -> {       
    if (y == 0) {
        return 0;
    }
    else {
        return x / y;
    }
};
```

+ _Passing a lambda expression as a method parameter_:

```java
interface Condition {
    boolean isAppropriate(int n);
}

private static int sum(int[] numbers, Condition condition) {
    int result = 0;
    for (int i : numbers) {
        if (condition.isAppropriate(i)) {
            result += i;
        }
    }
    return result;
}

public static void main(String[] args) {
    System.out.println(sum(new int[] {0, 1, 0, 3, 0, 5, 0, 7, 0, 9}, (n) -> n != 0));
} 
```

[Back to contents](#java-8)

## Which variables can lambda expressions access?
Access to the variables of the outer scope from a lambda expression is very similar to access from anonymous objects. One can refer to:

+ immutable local variables (_effectively final_ - not necessarily marked as `final`);
+ fields of the class;
+ static variables.

Calling the default methods of the implemented functional interface from inside a lambda expression is forbidden.

[Back to contents](#java-8)

## How do you sort a list of strings using a lambda expression?
```java
public static List<String> sort(List<String> list){
    Collections.sort(list, (a, b) -> a.compareTo(b));
    return list;
}
```

[Back to contents](#java-8)

## What is a "method reference"?
If a method that already exists in a class does everything that is needed, the __method reference__ mechanism can be used to pass this method directly. Such a reference is written as:

+ `class_name::static_method_name` for a static method;
+ `class_object::method_name` for an instance method;
+ `class_name::new` for a constructor.

The result will be exactly the same as in the case of defining a lambda expression that calls this method.

```java
private interface Measurable {
    public int length(String string);
}

public static void main(String[] args) {
    Measurable a = String::length;
    System.out.println(a.length("abc"));
}
```

Method references are potentially more efficient than lambda expressions. Besides, they give the compiler better type information, and when there is a choice between using a reference to an existing method and using a lambda expression, the reference to the method should always be preferred.

[Back to contents](#java-8)

## What kinds of method references do you know?
+ to a static method;
+ to an instance method;
+ to a constructor.

[Back to contents](#java-8)

## Explain the expression `System.out::println`.
This expression illustrates the mechanism of an _instance method reference_: passing a reference to the method `println()` of the static field `out` of the class `System`.

[Back to contents](#java-8)

## What are "functional interfaces"?
__A functional interface__ is an interface that defines only one abstract method.

To define an interface precisely as a functional one, the annotation `@FunctionalInterface` was added, which works on the principle of `@Override`. It makes the intention explicit and does not allow a second abstract method to be defined in the interface.

An interface may include any number of `default` methods and still remain functional, because `default` methods are not abstract.

[Back to contents](#java-8)

## What are the functional interfaces `Function<T,R>`, `DoubleFunction<R>`, `IntFunction<R>` and `LongFunction<R>` for?
__`Function<T, R>`__ is an interface with which a function is implemented that takes an instance of the class `T` as input and returns an instance of the class `R` as output.

Default methods can be used to build chains of calls (`compose`, `andThen`).

```java
Function<String, Integer> toInteger = Integer::valueOf;
Function<String, String> backToString = toInteger.andThen(String::valueOf);
backToString.apply("123");     // "123"
```

+ `DoubleFunction<R>` - a function that takes a `Double` as input and returns an instance of the class `R` as output;
+ `IntFunction<R>` - a function that takes an `Integer` as input and returns an instance of the class `R` as output;
+ `LongFunction<R>` - a function that takes a `Long` as input and returns an instance of the class `R` as output.

[Back to contents](#java-8)

## What are the functional interfaces `UnaryOperator<T>`, `DoubleUnaryOperator`, `IntUnaryOperator` and `LongUnaryOperator` for?
__`UnaryOperator<T>` (unary operator)__ takes an object of type `T` as a parameter, performs operations on it, and returns the result of the operations as an object of type `T`:

```java
UnaryOperator<Integer> operator = x -> x * x;
System.out.println(operator.apply(5)); // 25
```

+ `DoubleUnaryOperator` - a unary operator that takes a `Double` as input;
+ `IntUnaryOperator` - a unary operator that takes an `Integer` as input;
+ `LongUnaryOperator` - a unary operator that takes a `Long` as input.

[Back to contents](#java-8)

## What are the functional interfaces `BinaryOperator<T>`, `DoubleBinaryOperator`, `IntBinaryOperator` and `LongBinaryOperator` for?
__`BinaryOperator<T>` (binary operator)__ is an interface with which a function is implemented that takes two instances of the class `T` as input and returns an instance of the class `T` as output.
```java
BinaryOperator<Integer> operator = (a, b) -> a + b;
System.out.println(operator.apply(1, 2)); // 3
```

+ `DoubleBinaryOperator` - a binary operator that takes a `Double` as input;
+ `IntBinaryOperator` - a binary operator that takes an `Integer` as input;
+ `LongBinaryOperator` - a binary operator that takes a `Long` as input.

[Back to contents](#java-8)

## What are the functional interfaces `Predicate<T>`, `DoublePredicate`, `IntPredicate` and `LongPredicate` for?
__`Predicate<T>` (predicate)__ is an interface with which a function is implemented that takes an instance of the class `T` as input and returns a value of type `boolean` as output.

The interface contains various default methods that make it possible to build complex conditions (`and`, `or`, `negate`).

```java
Predicate<String> predicate = (s) -> s.length() > 0;
predicate.test("foo"); // true
predicate.negate().test("foo"); // false
```

+ `DoublePredicate` - a predicate that takes a `Double` as input;
+ `IntPredicate` - a predicate that takes an `Integer` as input;
+ `LongPredicate` - a predicate that takes a `Long` as input.

[Back to contents](#java-8)

## What are the functional interfaces `Consumer<T>`, `DoubleConsumer`, `IntConsumer` and `LongConsumer` for?
__`Consumer<T>` (consumer)__ is an interface with which a function is implemented that takes an instance of the class `T` as input, performs some action with it, and returns nothing.

```java
Consumer<String> hello = (name) -> System.out.println("Hello, " + name);
hello.accept("world");
```

+ `DoubleConsumer` - a consumer that takes a `Double` as input;
+ `IntConsumer` - a consumer that takes an `Integer` as input;
+ `LongConsumer` - a consumer that takes a `Long` as input.

[Back to contents](#java-8)

## What are the functional interfaces `Supplier<T>`, `BooleanSupplier`, `DoubleSupplier`, `IntSupplier` and `LongSupplier` for?
__`Supplier<T>` (supplier)__ is an interface with which a function is implemented that takes nothing as input but returns a result of the class `T` as output;

```java
Supplier<LocalDateTime> now = LocalDateTime::now;
now.get();
```

+ `DoubleSupplier` - a supplier that returns a `Double`;
+ `IntSupplier` - a supplier that returns an `Integer`;
+ `LongSupplier` - a supplier that returns a `Long`.

[Back to contents](#java-8)

## What is the functional interface `BiConsumer<T,U>` for?
__`BiConsumer<T,U>`__ represents an operation that takes two arguments of the classes `T` and `U`, performs some action with them, and returns nothing.

[Back to contents](#java-8)

## What is the functional interface `BiFunction<T,U,R>` for?
__`BiFunction<T,U,R>`__ represents an operation that takes two arguments of the classes `T` and `U` and returns a result of the class `R`.

[Back to contents](#java-8)

## What is the functional interface `BiPredicate<T,U>` for?
__`BiPredicate<T,U>`__ represents an operation that takes two arguments of the classes `T` and `U` and returns a result of type `boolean`.

[Back to contents](#java-8)

## What are the functional interfaces of the form `_To_Function` for?
+ `DoubleToIntFunction` - an operation that takes an argument of the class `Double` and returns a result of type `Integer`;
+ `DoubleToLongFunction` - an operation that takes an argument of the class `Double` and returns a result of type `Long`;
+ `IntToDoubleFunction` - an operation that takes an argument of the class `Integer` and returns a result of type `Double`;
+ `IntToLongFunction` - an operation that takes an argument of the class `Integer` and returns a result of type `Long`;
+ `LongToDoubleFunction` - an operation that takes an argument of the class `Long` and returns a result of type `Double`;
+ `LongToIntFunction` - an operation that takes an argument of the class `Long` and returns a result of type `Integer`.

[Back to contents](#java-8)

## What are the functional interfaces `ToDoubleBiFunction<T,U>`, `ToIntBiFunction<T,U>` and `ToLongBiFunction<T,U>` for?
+ `ToDoubleBiFunction<T,U>` - an operation that takes two arguments of the classes `T` and `U` and returns a result of type `Double`;
+ `ToLongBiFunction<T,U>` - an operation that takes two arguments of the classes `T` and `U` and returns a result of type `Long`;
+ `ToIntBiFunction<T,U>` - an operation that takes two arguments of the classes `T` and `U` and returns a result of type `Integer`.

[Back to contents](#java-8)

## What are the functional interfaces `ToDoubleFunction<T>`, `ToIntFunction<T>` and `ToLongFunction<T>` for?
+ `ToDoubleFunction<T>` - an operation that takes an argument of the class `T` and returns a result of type `Double`;
+ `ToLongFunction<T>` - an operation that takes an argument of the class `T` and returns a result of type `Long`;
+ `ToIntFunction<T>` - an operation that takes an argument of the class `T` and returns a result of type `Integer`.

[Back to contents](#java-8)

## What are the functional interfaces `ObjDoubleConsumer<T>`, `ObjIntConsumer<T>` and `ObjLongConsumer<T>` for?
+ `ObjDoubleConsumer<T>` - an operation that takes two arguments of the classes `T` and `Double`, performs some action with them, and returns nothing;
+ `ObjLongConsumer<T>` - an operation that takes two arguments of the classes `T` and `Long`, performs some action with them, and returns nothing;
+ `ObjIntConsumer<T>` - an operation that takes two arguments of the classes `T` and `Integer`, performs some action with them, and returns nothing.

[Back to contents](#java-8)

## What is `StringJoiner`?
The class `StringJoiner` is used to create a sequence of strings separated by a delimiter, with the ability to attach a prefix and a suffix to the resulting string:

```java
StringJoiner joiner = new StringJoiner(".", "prefix-", "-suffix");
for (String s : "Hello the brave world".split(" ")) {
    joiner.add(s);
}
System.out.println(joiner); //prefix-Hello.the.brave.world-suffix
```

[Back to contents](#java-8)

## What are `default` methods of an interface?
Java 8 allows adding non-abstract method implementations to an interface, using the keyword `default`:

```java
interface Example {
    int process(int a);
    default void show() {
        System.out.println("default show()");
    }
}
```

+ If a class implements the interface, it may, but is not required to, implement the default methods already implemented in the interface. The class inherits the default implementation.
+ If a class implements several interfaces that have the same default method, the class must implement the method with the matching signature itself. The situation is similar if one interface has a default method and in another interface the same method is abstract - no default implementation is inherited by the class.
+ A default method cannot override a method of the class `java.lang.Object`.
+ They help implement interfaces without fear of breaking the work of other classes.
+ They make it possible to avoid creating utility classes, since all the necessary methods can be presented in the interfaces themselves.
+ They give classes the freedom to choose which method to override.
+ One of the main reasons for introducing default methods was to allow the collections in Java 8 to use lambda expressions.

[Back to contents](#java-8)

## How do you call a `default` method of an interface in a class that implements this interface?
By using the keyword `super` together with the name of the interface:

```java
interface Paper {
    default void show() {
        System.out.println("default show()");
    }
}

class Licence implements Paper {
    public void show() {
        Paper.super.show();
    }
}
```

[Back to contents](#java-8)

## What is a `static` method of an interface?
Static methods of an interface are similar to default methods, except that they cannot be overridden in the classes that implement the interface.

+ Static methods in an interface are part of the interface, and they cannot be overridden for the objects of the implementing class;
+ Methods of the class `java.lang.Object` cannot be overridden as static;
+ Static methods in an interface are used to provide helper methods, for example, for checking for null, sorting collections, etc.

[Back to contents](#java-8)

## How do you call a `static` method of an interface?
By using the name of the interface:

```java
interface Paper {
    static void show() {
        System.out.println("static show()");
    }
}

class Licence {
    public void showPaper() {
        Paper.show();
    }
}
```

[Back to contents](#java-8)

## What is `Optional`?
An `Optional` value is a container for an object that may or may not contain a `null` value. Such a wrapper is a convenient means of preventing `NullPointerException`, because
it has some higher-order functions that save you from adding repetitive `if null/notNull` checks:

```java
Optional<String> optional = Optional.of("hello");

optional.isPresent(); // true
optional.ifPresent(s -> System.out.println(s.length())); // 5
optional.get(); // "hello"
optional.orElse("ops..."); // "hello"
```

[Back to contents](#java-8)

## What is `Stream`?
The interface `java.util.stream.Stream` represents a sequence of elements on which various operations can be performed.

Operations on streams are either _intermediate_ or _terminal_. Terminal operations return a result of a certain type, while intermediate operations return the same stream. Thus you can build chains of several operations on the same stream.

A stream can have any number of calls of intermediate operations and the last call is a terminal operation. At the same time, all intermediate operations are executed lazily, and until a terminal operation is called, nothing actually happens (it is similar to creating a `Thread` or `Runnable` object without calling `start()`).

Streams are created from some sources, for example the classes of `java.util.Collection`.

Associative arrays (maps), for example `HashMap`, are not supported.

Operations on streams can be performed both sequentially and in parallel.

Streams cannot be reused. As soon as a terminal operation has been called, the stream is closed.

Besides universal object streams, there are special kinds of streams for working with the primitive data types `int`, `long` and `double`: `IntStream`, `LongStream` and `DoubleStream`. These primitive streams work the same way as ordinary object streams, but with the following differences:

+ they use specialized lambda expressions, for example `IntFunction` or `IntPredicate` instead of `Function` and `Predicate`;
+ they support additional terminal operations `sum()`, `average()`, `mapToObj()`.

[Back to contents](#java-8)

## What ways of creating a stream exist?
1. From a collection:
```java 
Stream<String> fromCollection = Arrays.asList("x", "y", "z").stream();
```
2. From a set of values:
```java 
Stream<String> fromValues = Stream.of("x", "y", "z");
```
3. From an array:
```java 
Stream<String> fromArray = Arrays.stream(new String[]{"x", "y", "z"});
```
4. From a file (each line in the file will be a separate element in the stream):
```java 
Stream<String> fromFile = Files.lines(Paths.get("input.txt"));
```
5. From a string:
```java 
IntStream fromString = "0123456789".chars();
```
6. Using `Stream.builder()`:
```java 
Stream<String> fromBuilder = Stream.builder().add("z").add("y").add("z").build();
```
7. Using `Stream.iterate()` (infinite):
```java 
Stream<Integer> fromIterate = Stream.iterate(1, n -> n + 1);
```
8. Using `Stream.generate()` (infinite):
```java 
Stream<String> fromGenerate = Stream.generate(() -> "0");
```

[Back to contents](#java-8)

## What is the difference between `Collection` and `Stream`?
Collections allow working with elements one by one, whereas streams do not allow this, but instead provide the ability to apply functions to the data as a whole.

It is also worth noting the importance of the concepts of the entities themselves: `Collection` is first of all an embodiment of a _Data Structure_. For example, `Set` not just stores elements, it implements the idea of a set of unique elements,
whereas `Stream` is first of all an abstraction needed to implement a _computation pipeline_; therefore, the result of the work of the pipeline is some _Data Structure_, or the results of checks/searches, etc.

[Back to contents](#java-8)

## What is the `collect()` method in streams for?
The method `collect()` is a terminal operation that is used to represent the result as a collection or some other data structure.

`collect()` takes a `Collector<Source_Type, Accumulator_Type, Result_Type>`, which consists of four stages: _supplier_ - initialization of the accumulator, _accumulator_ - processing of each element, _combiner_ - joining two accumulators during parallel execution, _[finisher]_ - an optional method of the final processing of the accumulator. In Java 8 the class `Collectors` implements several common collectors:

+ `toList()`, `toCollection()`, `toSet()` - represent the stream as a list, a collection or a set;
+ `toConcurrentMap()`, `toMap()` - allow converting the stream into a `Map`;
+ `averagingInt()`, `averagingDouble()`, `averagingLong()` - return the average value;
+ `summingInt()`, `summingDouble()`, `summingLong()` - return the sum;
+ `summarizingInt()`, `summarizingDouble()`, `summarizingLong()` - return `SummaryStatistics` with different aggregate values;
+ `partitioningBy()` - splits the collection into two parts according to whether they satisfy a condition, and returns them as a `Map<Boolean, List>`;
+ `groupingBy()` - splits the collection into several parts and returns `Map<N, List<T>>`;
+ `mapping()` - additional transformations of values for complex `Collector`s.

It is also possible to create your own collector with `Collector.of()`:

```java
Collector<String, List<String>, List<String>> toList = Collector.of(
    ArrayList::new,
    List::add,
    (l1, l2) -> { l1.addAll(l2); return l1; }
);
```

[Back to contents](#java-8)

## What are the `forEach()` and `forEachOrdered()` methods in streams used for?
+ `forEach()` applies a function to each object of the stream; the order is not guaranteed during parallel execution;
+ `forEachOrdered()` applies a function to each object of the stream, preserving the order of the elements.

[Back to contents](#java-8)

## What are the `map()`, `mapToInt()`, `mapToDouble()` and `mapToLong()` methods in streams for?
The method `map()` is an intermediate operation that transforms each element of the stream in a given way.

`mapToInt()`, `mapToDouble()`, `mapToLong()` are analogues of `map()` that return the corresponding numeric stream (that is, a stream of numeric primitives):

```java
Stream
    .of("12", "22", "4", "444", "123")
    .mapToInt(Integer::parseInt)
    .toArray(); //[12, 22, 4, 444, 123]
```
[Back to contents](#java-8)

## What is the purpose of the `filter()` method in streams?
The method `filter()` is an intermediate operation that takes a predicate, which filters all the elements, returning only those that satisfy the condition.

[Back to contents](#java-8)

## What is the `limit()` method in streams for?
The method `limit()` is an intermediate operation that makes it possible to limit the selection to a certain number of the first elements.

[Back to contents](#java-8)

## What is the `sorted()` method in streams for?
The method `sorted()` is an intermediate operation that makes it possible to sort the values either in natural order, or by specifying a `Comparator`.

The order of the elements in the source collection remains untouched - `sorted()` simply creates its sorted representation.

[Back to contents](#java-8)

## What are the `flatMap()`, `flatMapToInt()`, `flatMapToDouble()` and `flatMapToLong()` methods in streams for?
The method `flatMap()` is similar to `map`, but it can create several elements from one element. Thus, each object will be transformed into zero, one or several other objects supported by the stream. The most obvious way to use this operation is to transform the elements of a container with the help of functions that return containers.

```java
Stream
    .of("H e l l o", "w o r l d !")
    .flatMap((p) -> Arrays.stream(p.split(" ")))
    .toArray(String[]::new);//["H", "e", "l", "l", "o", "w", "o", "r", "l", "d", "!"]
```

`flatMapToInt()`, `flatMapToDouble()`, `flatMapToLong()` are analogues of `flatMap()` that return the corresponding numeric stream.

[Back to contents](#java-8)

## Tell about parallel processing in Java 8.
Streams can be sequential and parallel. Operations on sequential streams are executed in one processor thread, while operations on parallel streams use several processor threads. Parallel streams use the common `ForkJoinPool`, available through the static method `ForkJoinPool.commonPool()`. Besides, if the environment is not multi-core, the stream will be executed as a sequential one. In fact, using parallel streams comes down to the data in the stream being divided into parts, each part is processed on a separate processor core, and at the end these parts are joined together and the terminal operations are performed on them.

To create a parallel stream from a collection, the method `parallelStream()` of the `Collection` interface can also be used.

To make an ordinary sequential stream parallel, the method `parallel()` must be called on the `Stream` object. The method `isParallel()` makes it possible to find out whether the stream is parallel.

With the methods `parallel()` and `sequential()` one can define which operations can be parallel and which only sequential. Also, any sequential stream can be made parallel and vice versa:

```java
collection
.stream()
.peek(...) // the operation is sequential
.parallel()
.map(...) // the operation can be executed in parallel,
.sequential()
.reduce(...) // the operation is sequential again
```

As a rule, the elements are passed into the stream in the same order in which they are defined in the data source. When working with parallel streams, the system preserves the order of the elements. The exception is the method `forEach()`, which may output the elements in an arbitrary order. To preserve the order, the method `forEachOrdered()` must be used.

Criteria that can affect the performance of parallel streams:

+ Data size - the more data there is, the harder it is first to split the data and then join it back together.
+ The number of processor cores. Theoretically, the more cores a computer has, the faster the program will work. If the machine has one core, there is no sense in using parallel streams.
+ The simpler the data structure the stream works with, the faster the operations will be. For example, data from an `ArrayList` is easy to use, since the structure of this collection is a sequence of unlinked data. But a collection like `LinkedList` is not the best choice, since in a sequential list all the elements are linked to the previous/next ones. Such data is hard to parallelize.
+ Operations on data of primitive types are performed faster than on objects of classes.
+ It is strongly not recommended to use parallel streams for any long operations (for example, network connections), since all parallel streams work with one ForkJoinPool, such long operations may stop the work of all parallel streams in the JVM because of the lack of available threads in the pool. That is, parallel streams should be used only for short operations, where the time is counted in milliseconds, but not for those where the time may be counted in seconds and minutes;
+ Preserving the order in parallel streams increases the overhead of execution, and if the order is not important, it is possible to disable its preservation and thus increase performance, by using the intermediate operation `unordered()`:

```java
collection.parallelStream()
    .sorted()
    .unordered()
    .collect(Collectors.toList());
```

[Back to contents](#java-8)

## What terminal stream operations do you know?
+ `findFirst()` returns the first element;
+ `findAny()` returns any suitable element;
+ `collect()` represents the results as collections and other data structures;
+ `count()` returns the number of elements;
+ `anyMatch()` returns `true` if the condition is satisfied for at least one element;
+ `noneMatch()` returns `true` if the condition is not satisfied for any element;
+ `allMatch()` returns `true` if the condition is satisfied for all elements;
+ `min()` returns the minimum element, using a `Comparator` as the condition;
+ `max()` returns the maximum element, using a `Comparator` as the condition;
+ `forEach()` applies a function to each object (the order is not guaranteed during parallel execution);
+ `forEachOrdered()` applies a function to each object, preserving the order of the elements;
+ `toArray()` returns an array of values;
+ `reduce()` allows performing aggregate functions and returning one result.

For numeric streams the following are additionally available:

+ `sum()` returns the sum of all numbers;
+ `average()` returns the arithmetic mean of all numbers.

[Back to contents](#java-8)

## What intermediate stream operations do you know?
+ `filter()` filters out records, returning only the records that satisfy the condition;
+ `skip()` makes it possible to skip a certain number of elements at the beginning;
+ `distinct()` returns a stream without duplicates (for the method `equals()`);
+ `map()` transforms each element;
+ `peek()` returns the same stream, applying a function to each element;
+ `limit()` makes it possible to limit the selection to a certain number of the first elements;
+ `sorted()` makes it possible to sort the values either in natural order or by specifying a `Comparator`;
+ `mapToInt()`, `mapToDouble()`, `mapToLong()` - analogues of `map()` that return a stream of numeric primitives;
+ `flatMap()`, `flatMapToInt()`, `flatMapToDouble()`, `flatMapToLong()` - similar to `map()`, but they can create several elements from one element.

For numeric streams the method `mapToObj()` is additionally available, which converts a numeric stream back into an object stream.

[Back to contents](#java-8)

## How do you print 10 random numbers using `forEach()`?
```java
(new Random())
    .ints()
    .limit(10)
    .forEach(System.out::println);
```

[Back to contents](#java-8)

## How can you print unique squares of numbers using the `map()` method?
```java
Stream
    .of(1, 2, 3, 2, 1)
    .map(s -> s * s)
    .distinct()
    .forEach(System.out::println);
```

[Back to contents](#java-8)

## How do you print the number of empty strings using the `filter()` method?
```java
System.out.println(
    Stream
        .of("Hello", "", ", ", "world", "!")
        .filter(String::isEmpty)
        .count());
```

[Back to contents](#java-8)

## How do you print 10 random numbers in ascending order?
```java
(new Random())
    .ints()
    .limit(10)
    .sorted()
    .forEach(System.out::println);
```

[Back to contents](#java-8)

## How do you find the maximum number in a set?
```java
Stream
    .of(5, 3, 4, 55, 2)
    .mapToInt(a -> a)
    .max()
    .getAsInt(); //55
```

[Back to contents](#java-8)

## How do you find the minimum number in a set?
```java
Stream
    .of(5, 3, 4, 55, 2)
    .mapToInt(a -> a)
    .min()
    .getAsInt(); //2
```
[Back to contents](#java-8)

## How do you get the sum of all numbers in a set?
```java
Stream
    .of(5, 3, 4, 55, 2)
    .mapToInt(a -> a)
    .sum(); //69
```
[Back to contents](#java-8)

## How do you get the average value of all numbers?
```java
Stream
    .of(5, 3, 4, 55, 2)
    .mapToInt(a -> a)
    .average()
    .getAsDouble(); //13.8
```
[Back to contents](#java-8)

## What additional methods for working with associative arrays (maps) appeared in Java 8?
+ `putIfAbsent()` adds a "key-value" pair only if the key was absent:

`map.putIfAbsent("a", "Aa");`

+ `forEach()` takes a function that performs an operation on each element:

`map.forEach((k, v) -> System.out.println(v));`

+ `compute()` creates or updates the current value with the result of a computation (the key and the current value can be used):

`map.compute("a", (k, v) -> String.valueOf(k).concat(v)); //["a", "aAa"]`

+ `computeIfPresent()` if the key exists, updates the current value with the result of a computation (the key and the current value can be used):

`map.computeIfPresent("a", (k, v) -> k.concat(v));`

+ `computeIfAbsent()` if the key is absent, creates it with a value that is computed (the key can be used):

`map.computeIfAbsent("a", k -> "A".concat(k)); //["a","Aa"]`

+ `getOrDefault()` returns the passed default value if the key is absent:

`map.getOrDefault("a", "not found");`

+ `merge()` takes a key, a value and a function that combines the passed and the current values. If there is no value under the given key, it writes the passed value there.

`map.merge("a", "z", (value, newValue) -> value.concat(newValue)); //["a","Aaz"]`

[Back to contents](#java-8)

## What is `LocalDateTime`?
`LocalDateTime` combines `LocalDate` and `LocalTime`, and contains a date and time in the ISO-8601 calendar system without binding to a time zone. The time is stored with nanosecond precision. It contains many convenient methods, such as plusMinutes, plusHours, isAfter, toSecondOfDay, etc.

[Back to contents](#java-8)

## What is `ZonedDateTime`?
`java.time.ZonedDateTime` is an analogue of `java.util.Calendar`, a class with the fullest amount of information about the temporal context in the ISO-8601 calendar system. It includes a time zone, so all operations with time shifts are performed by this class taking the zone into account.

[Back to contents](#java-8)

## How do you get the current date using the Date Time API from Java 8?
```java
LocalDate.now();
```

[Back to contents](#java-8)

## How do you add 1 week, 1 month, 1 year, 10 years to the current date using the Date Time API?
```java
LocalDate.now().plusWeeks(1);
LocalDate.now().plusMonths(1);
LocalDate.now().plusYears(1);
LocalDate.now().plus(1, ChronoUnit.DECADES);
```

[Back to contents](#java-8)

## How do you get the next Tuesday using the Date Time API?
```java
LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.TUESDAY));
```

[Back to contents](#java-8)

## How do you get the second Saturday of the current month using the Date Time API?
```java
LocalDate
    .of(LocalDate.now().getYear(), LocalDate.now().getMonth(), 1)
    .with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
    .with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
```

[Back to contents](#java-8)

## How do you get the current time with millisecond precision using the Date Time API?
```java
new Date().toInstant();
```

[Back to contents](#java-8)

## How do you get the current local time with millisecond precision using the Date Time API?
```java
LocalDateTime.ofInstant(new Date().toInstant(), ZoneId.systemDefault());
```

[Back to contents](#java-8)

## How do you define a repeatable annotation?
To define a repeatable annotation, you need to create a container annotation for the list of repeatable annotations, and mark the repeatable one with the meta-annotation `@Repeatable`:

```java
@interface Schedulers
{
    Scheduler[] value();
}

@Repeatable(Schedulers.class)
@interface Scheduler
{
    String birthday() default "Jan 8 1935";
}
```

[Back to contents](#java-8)

## What is `Nashorn`?
__Nashorn__ is a JavaScript engine developed in Java by Oracle. It is designed to make it possible to embed JavaScript code into Java applications. In comparison with _Rhino_, which is supported by the Mozilla Foundation, Nashorn provides from 2 to 10 times higher performance, since it compiles the code and passes the bytecode to the Java virtual machine directly in memory. Nashorn can compile JavaScript code and generate Java classes, which are loaded by a special class loader. It is also possible to call Java code directly from JavaScript.

[Back to contents](#java-8)

## What is `jjs`?
`jjs` is a command-line utility that makes it possible to run programs written in JavaScript directly in the console.

[Back to contents](#java-8)

## What class appeared in Java 8 for encoding/decoding data?
`Base64` is a thread-safe class that implements an encoder and a decoder of data, using the base64 encoding scheme according to _RFC 4648_ and _RFC 2045_.

Base64 contains 6 main methods:

`getEncoder()`/`getDecoder()` - return the base64 encoder/decoder conforming to the _RFC 4648_ standard;
`getUrlEncoder()`/`getUrlDecoder()` - return the URL-safe base64 encoder/decoder conforming to the _RFC 4648_ standard;
`getMimeEncoder()`/`getMimeDecoder()` - return the MIME encoder/decoder conforming to the _RFC 2045_ standard.

[Back to contents](#java-8)

## How do you create a Base64 encoder and decoder?
```java
// Encode
String b64 = Base64.getEncoder().encodeToString("input".getBytes("utf-8")); //aW5wdXQ==
// Decode
new String(Base64.getDecoder().decode("aW5wdXQ=="), "utf-8"); //input
```

[Back to contents](#java-8)

# Sources
+ [Habrahabr - What's new in Java 8](https://habrahabr.ru/post/216431/)
+ [Habrahabr - Java programmer's cheat sheet 4. Java Stream API](https://habrahabr.ru/company/luxoft/blog/270383/)
+ [METANIT.COM](http://metanit.com/java/tutorial/9.1.php)
+ [javadevblog.com](http://javadevblog.com/interfejsy-v-java-8-staticheskie-metody-metody-po-umolchaniyu-funktsional-ny-e-interfejsy.html)

[Interview questions](README.md)
