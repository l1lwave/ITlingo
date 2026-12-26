[Interview questions](README.md)

# Java Core
+ [What are the differences between JRE, JVM and JDK?](#what-are-the-differences-between-jre-jvm-and-jdk)
+ [What access modifiers exist?](#what-access-modifiers-exist)
+ [What does the `final` keyword mean?](#what-does-the-final-keyword-mean)
+ [What values are variables initialized with by default?](#what-values-are-variables-initialized-with-by-default)
+ [What do you know about the `main()` function?](#what-do-you-know-about-the-main-function)
+ [What logical operations and operators do you know?](#what-logical-operations-and-operators-do-you-know)
+ [What is the ternary conditional operator?](#what-is-the-ternary-conditional-operator)
+ [What bitwise operations do you know?](#what-bitwise-operations-do-you-know)
+ [Where and why is the `abstract` modifier used?](#where-and-why-is-the-abstract-modifier-used)
+ [Define the concept of _"interface"_. What default modifiers do interface fields and methods have?](#define-the-concept-of-interface-what-default-modifiers-do-interface-fields-and-methods-have)
+ [How does an abstract class differ from an interface? When should you use an abstract class and when an interface?](#how-does-an-abstract-class-differ-from-an-interface-when-should-you-use-an-abstract-class-and-when-an-interface)
+ [Why do some interfaces not define any methods at all?](#why-do-some-interfaces-not-define-any-methods-at-all)
+ [Why can't an interface method be declared with the `final` modifier?](#why-cant-an-interface-method-be-declared-with-the-final-modifier)
+ [Which has a higher level of abstraction - _class_, _abstract class_ or _interface_?](#which-has-a-higher-level-of-abstraction---class-abstract-class-or-interface)
+ [Can an object access a class member declared as `private`? If so, how?](#can-an-object-access-a-class-member-declared-as-private-if-so-how)
+ [What is the order of calling constructors and initialization blocks with regard to the class hierarchy?](#what-is-the-order-of-calling-constructors-and-initialization-blocks-with-regard-to-the-class-hierarchy)
+ [Why are initialization blocks needed and what kinds are there?](#why-are-initialization-blocks-needed-and-what-kinds-are-there)
+ [To which Java constructs is the `static` modifier applicable?](#to-which-java-constructs-is-the-static-modifier-applicable)
+ [What are static initialization blocks used for in Java?](#what-are-static-initialization-blocks-used-for-in-java)
+ [What happens if an exception occurs in an initialization block?](#what-happens-if-an-exception-occurs-in-an-initialization-block)
+ [Which exception is thrown when an error occurs in a class initialization block?](#which-exception-is-thrown-when-an-error-occurs-in-a-class-initialization-block)
+ [Can a static method be overridden or overloaded?](#can-a-static-method-be-overridden-or-overloaded)
+ [Can non-static methods overload static ones?](#can-non-static-methods-overload-static-ones)
+ [Can the access level or the return type be narrowed when overriding a method?](#can-the-access-level-or-the-return-type-be-narrowed-when-overriding-a-method)
+ [When overriding a method, is it possible to change the access modifier, the return type, the argument types or their number, the argument names or their order; to remove, add or reorder elements of the `throws` clause?](#when-overriding-a-method-is-it-possible-to-change-the-access-modifier-the-return-type-the-argument-types-or-their-number-the-argument-names-or-their-order-to-remove-add-or-reorder-elements-of-the-throws-clause)
+ [How do you access the overridden methods of the parent class?](#how-do-you-access-the-overridden-methods-of-the-parent-class)
+ [Can a method be declared abstract and static at the same time?](#can-a-method-be-declared-abstract-and-static-at-the-same-time)
+ [What is the difference between an instance member of a class and a static member of a class?](#what-is-the-difference-between-an-instance-member-of-a-class-and-a-static-member-of-a-class)
+ [Where is initialization of static and non-static fields allowed?](#where-is-initialization-of-static-and-non-static-fields-allowed)
+ [What types of classes exist in Java?](#what-types-of-classes-exist-in-java)
+ [Tell about nested classes. In what cases are they used?](#tell-about-nested-classes-in-what-cases-are-they-used)
+ [What is a _"static class"_?](#what-is-a-static-class)
+ [What are the features of using nested classes - static and inner? What is the difference between them?](#what-are-the-features-of-using-nested-classes---static-and-inner-what-is-the-difference-between-them)
+ [What is a _"local class"_? What are its features?](#what-is-a-local-class-what-are-its-features)
+ [What are _"anonymous classes"_? Where are they used?](#what-are-anonymous-classes-where-are-they-used)
+ [How can a nested class access a field of the outer class?](#how-can-a-nested-class-access-a-field-of-the-outer-class)
+ [What is the `assert` operator used for?](#what-is-the-assert-operator-used-for)
+ [What are _Heap_ and _Stack_ memory in Java? What is the difference between them?](#what-are-heap-and-stack-memory-in-java-what-is-the-difference-between-them)
+ [Is it true that primitive data types are always stored on the stack, and instances of reference types on the heap?](#is-it-true-that-primitive-data-types-are-always-stored-on-the-stack-and-instances-of-reference-types-on-the-heap)
+ [Are variables passed to methods by value or by reference?](#are-variables-passed-to-methods-by-value-or-by-reference)
+ [What is the garbage collector for?](#what-is-the-garbage-collector-for)
+ [How does the garbage collector work?](#how-does-the-garbage-collector-work)
+ [What kinds of garbage collectors are implemented in the HotSpot virtual machine?](#what-kinds-of-garbage-collectors-are-implemented-in-the-hotspot-virtual-machine)
+ [Describe the working algorithm of one of the garbage collectors implemented in the HotSpot VM.](#describe-the-working-algorithm-of-one-of-the-garbage-collectors-implemented-in-the-hotspot-vm)
+ [What is the "string pool"?](#what-is-the-string-pool)
+ [What is `finalize()`? Why is it needed?](#what-is-finalize-why-is-it-needed)
+ [What happens to the garbage collector if the `finalize()` method takes a noticeably long time, or if an exception is thrown during its execution?](#what-happens-to-the-garbage-collector-if-the-finalize-method-takes-a-noticeably-long-time-or-if-an-exception-is-thrown-during-its-execution)
+ [How do `final`, `finally` and `finalize()` differ?](#how-do-final-finally-and-finalize-differ)
+ [Tell about type casting. What are downcasting and upcasting?](#tell-about-type-casting-what-are-downcasting-and-upcasting)
+ [When can a `ClassCastException` be thrown in an application?](#when-can-a-classcastexception-be-thrown-in-an-application)
+ [What are literals?](#what-are-literals)
+ [What is _autoboxing_ in Java, and what are the rules for boxing primitive types into wrapper classes?](#what-is-autoboxing-in-java-and-what-are-the-rules-for-boxing-primitive-types-into-wrapper-classes)
+ [What are the features of the `String` class?](#what-are-the-features-of-the-string-class)
+ [Why is `String` an immutable and final class?](#why-is-string-an-immutable-and-final-class)
+ [Why is `char[]` preferable to `String` for storing a password?](#why-is-char-preferable-to-string-for-storing-a-password)
+ [Why is a string a popular key in `HashMap` in Java?](#why-is-a-string-a-popular-key-in-hashmap-in-java)
+ [What does the `intern()` method of the `String` class do?](#what-does-the-intern-method-of-the-string-class-do)
+ [Can strings be used in a `switch` statement?](#can-strings-be-used-in-a-switch-statement)
+ [What is the main difference between `String`, `StringBuffer` and `StringBuilder`?](#what-is-the-main-difference-between-string-stringbuffer-and-stringbuilder)
+ [What is the `Object` class? What methods does it have?](#what-is-the-object-class-what-methods-does-it-have)
+ [Define the concept of "constructor".](#define-the-concept-of-constructor)
+ [What is a _"default constructor"_?](#what-is-a-default-constructor)
+ [How do the default constructor, the copy constructor and the constructor with parameters differ?](#how-do-the-default-constructor-the-copy-constructor-and-the-constructor-with-parameters-differ)
+ [Where and how can you use a private constructor?](#where-and-how-can-you-use-a-private-constructor)
+ [Tell about class loaders and dynamic class loading.](#tell-about-class-loaders-and-dynamic-class-loading)
+ [What is _Reflection_?](#what-is-reflection)
+ [What is `equals()` for? How does it differ from the `==` operator?](#what-is-equals-for-how-does-it-differ-from-the--operator)
+ [If you want to override `equals()`, what conditions must be satisfied?](#if-you-want-to-override-equals-what-conditions-must-be-satisfied)
+ [What properties does the equivalence relation defined by `equals()` have?](#what-properties-does-the-equivalence-relation-defined-by-equals-have)
+ [Rules for overriding the `Object.equals()` method.](#rules-for-overriding-the-objectequals-method)
+ [What is the relation between `hashCode()` and `equals()`?](#what-is-the-relation-between-hashcode-and-equals)
+ [If `equals()` is overridden, are there any other methods that should be overridden?](#if-equals-is-overridden-are-there-any-other-methods-that-should-be-overridden)
+ [What will happen if `equals()` is overridden without overriding `hashCode()`? What problems may arise?](#what-will-happen-if-equals-is-overridden-without-overriding-hashcode-what-problems-may-arise)
+ [How are the `hashCode()` and `equals()` methods implemented in the `Object` class?](#how-are-the-hashcode-and-equals-methods-implemented-in-the-object-class)
+ [What is the `hashCode()` method for?](#what-is-the-hashcode-method-for)
+ [What are the rules for overriding the `Object.hashCode()` method?](#what-are-the-rules-for-overriding-the-objecthashcode-method)
+ [Are there any recommendations on which fields should be used when computing `hashCode()`?](#are-there-any-recommendations-on-which-fields-should-be-used-when-computing-hashcode)
+ [Can different objects have the same `hashCode()`?](#can-different-objects-have-the-same-hashcode)
+ [If the class `Point` with fields `x` and `y` implements `equals()` by comparing both fields, but `hashCode()` returns only `x`, will such points be correctly put into and retrieved from a `HashSet`?](#if-the-class-point-with-fields-x-and-y-implements-equals-by-comparing-both-fields-but-hashcode-returns-only-x-will-such-points-be-correctly-put-into-and-retrieved-from-a-hashset)
+ [Can two different references (`ref0` and `ref1`) to different objects have `ref0.equals(ref1)` return `true`?](#can-two-different-references-ref0-and-ref1-to-different-objects-have-ref0equalsref1-return-true)
+ [Can different references to the same object (`ref0` and `ref1`) have `ref0.equals(ref1)` return `false`?](#can-different-references-to-the-same-object-ref0-and-ref1-have-ref0equalsref1-return-false)
+ [Can `equals(Object that)` be implemented by comparing the results of `hashCode()` for `this` and `that`?](#can-equalsobject-that-be-implemented-by-comparing-the-results-of-hashcode-for-this-and-that)
+ [In `equals()` you must check that the argument is of the same type as the object itself. What is the difference between comparing `getClass()` results and using `instanceof`?](#in-equals-you-must-check-that-the-argument-is-of-the-same-type-as-the-object-itself-what-is-the-difference-between-comparing-getclass-results-and-using-instanceof)
+ [Can the `equals()` method of `MyClass` be implemented as `public boolean equals(MyClass that)` that compares `this` with `that` by reference?](#can-the-equals-method-of-myclass-be-implemented-as-public-boolean-equalsmyclass-that-that-compares-this-with-that-by-reference)
+ [Given the class `Point` with `int x, y` fields, why is a hash code computed as 31 times x plus y preferable to x plus y?](#given-the-class-point-with-int-x-y-fields-why-is-a-hash-code-computed-as-31-times-x-plus-y-preferable-to-x-plus-y)
+ [Tell about object cloning.](#tell-about-object-cloning)
+ [What is the difference between _shallow_ and _deep_ cloning?](#what-is-the-difference-between-shallow-and-deep-cloning)
+ [Which cloning method is preferable?](#which-cloning-method-is-preferable)
+ [Why is the `clone()` method declared in the `Object` class rather than in the `Cloneable` interface?](#why-is-the-clone-method-declared-in-the-object-class-rather-than-in-the-cloneable-interface)
+ [Describe the exception hierarchy.](#describe-the-exception-hierarchy)
+ [What kinds of exceptions do you know in Java, and how do they differ?](#what-kinds-of-exceptions-do-you-know-in-java-and-how-do-they-differ)
+ [What are _checked_ and _unchecked exceptions_?](#what-are-checked-and-unchecked-exceptions)
+ [Which operator allows you to throw an exception forcibly?](#which-operator-allows-you-to-throw-an-exception-forcibly)
+ [What does the `throws` keyword mean?](#what-does-the-throws-keyword-mean)
+ [How do you write your own ("custom") exception?](#how-do-you-write-your-own-custom-exception)
+ [Which _unchecked exceptions_ exist?](#which-unchecked-exceptions-exist)
+ [What are the errors of the `Error` class?](#what-are-the-errors-of-the-error-class)
+ [What do you know about `OutOfMemoryError`?](#what-do-you-know-about-outofmemoryerror)
+ [Describe how the _try-catch-finally_ block works.](#describe-how-the-try-catch-finally-block-works)
+ [What is the _try-with-resources_ mechanism?](#what-is-the-try-with-resources-mechanism)
+ [Is it possible to use a _try-finally_ block (without `catch`)?](#is-it-possible-to-use-a-try-finally-block-without-catch)
+ [Can one `catch` block catch several exceptions at once?](#can-one-catch-block-catch-several-exceptions-at-once)
+ [Is the `finally` block always executed?](#is-the-finally-block-always-executed)
+ [Are there situations in which the `finally` block will not be executed?](#are-there-situations-in-which-the-finally-block-will-not-be-executed)
+ [Can the _main()_ method throw an exception outward, and if so, where will this exception be handled?](#can-the-main-method-throw-an-exception-outward-and-if-so-where-will-this-exception-be-handled)
+ [Suppose there is a method that can throw `IOException` and `FileNotFoundException`. In what order should the `catch` blocks go? How many `catch` blocks will be executed?](#suppose-there-is-a-method-that-can-throw-ioexception-and-filenotfoundexception-in-what-order-should-the-catch-blocks-go-how-many-catch-blocks-will-be-executed)
+ [What are _generics_?](#what-are-generics)
+ [What are _"internationalization"_ and _"localization"_?](#what-are-internationalization-and-localization)

## What are the differences between JRE, JVM and JDK?
__JVM__, the Java Virtual Machine, is the main part of the Java Runtime Environment (JRE). The Java virtual machine executes Java bytecode, previously created from the source text of a Java program by the Java compiler. The JVM can also be used to execute programs written in other programming languages.

__JRE__, the Java Runtime Environment, is the minimum implementation of the virtual machine needed to run Java applications. It consists of the JVM and the standard set of Java class libraries.

__JDK__, the Java Development Kit, is the JRE plus a set of developer tools for Java applications, including the Java compiler, the standard Java class libraries, examples, documentation and various utilities.

In short: the __JDK__ is an environment for developing Java programs, which includes the __JRE__ - an environment for running Java programs, which in turn contains the __JVM__ - the interpreter of Java program bytecode.

[Back to contents](#java-core)

## What access modifiers exist?
__private__: class members are accessible only inside the class. The keyword `private` is used to denote it.

__default__, package-private, package level (package-level access): visibility of a class/class members only within the package. This is the default access modifier - no special notation is required.

__protected__: class members are accessible inside the package and in subclasses. The keyword `protected` is used to denote it.

__public__: the class/class members are accessible to everyone. The keyword `public` is used to denote it.

The order of access modifiers by increasing level of closedness: public, protected, default, private.

During inheritance, the access modifiers may be changed in the direction of greater visibility (to maintain conformance to the _Liskov substitution principle_).

[Back to contents](#java-core)

## What does the `final` keyword mean?
The `final` modifier can be applied to variables, method parameters, fields and methods of a class, or to the classes themselves.

+ A class cannot have subclasses;
+ A method cannot be overridden in subclasses;
+ A field cannot change its value after initialization;
+ Method parameters cannot change their value inside the method;
+ Local variables cannot be changed after being assigned a value.

[Back to contents](#java-core)

## What values are variables initialized with by default?
+ `byte` - `(byte)0`;
+ `short` - `(short)0`;
+ `int` - `0`;
+ `long` - `0L`;
+ `float` - `0f`;
+ `double` - `0d`;
+ `char` - `\u0000`;
+ `boolean` - `false`;
+ Objects (including `String`) - `null`.

[Back to contents](#java-core)

## What do you know about the `main()` function?

The `main()` method is the entry point of a program. An application may have several such methods. If the method is absent, compilation is possible, but at startup you will get the error _\`Error: Main method not found\`_.

```java 
public static void main(String[] args) {}
```

[Back to contents](#java-core)

## What logical operations and operators do you know?
+ `&`: Logical _AND_;
+ `&&`: Short-circuit _AND_;
+ `|`: Logical _OR_;
+ `||`: Short-circuit _OR_;
+ `^`: Logical _XOR_ (exclusive _OR_);
+ `!`: Logical unary _NOT_;
+ `&=`: _AND_ with assignment;
+ `|=`: _OR_ with assignment;
+ `^=`: _XOR_ with assignment;
+ `==`: Equals;
+ `!=`: Not equals;
+ `?:`: Ternary (conditional) operator.

[Back to contents](#java-core)

## What is the ternary conditional operator?
The ternary conditional operator `?:` is an operator that can replace some constructions of the `if-then-else` statement.

The expression is written in the following form:
>condition ? expression1 : expression2

If the `condition` is true, `expression1` is evaluated and its result becomes the result of the whole operator. If the `condition` is `false`, `expression2` is evaluated and its value becomes the result of the operator. Both operands `expression1` and `expression2` must return a value of the same (or a compatible) type.

[Back to contents](#java-core)

## What bitwise operations do you know?
+ `~`: Bitwise unary NOT;
+ `&`: Bitwise AND;
+ `&=`: Bitwise AND with assignment;
+ `|`: Bitwise OR;
+ `|=`: Bitwise OR with assignment;
+ `^`: Bitwise exclusive OR (XOR);
+ `^=`: Bitwise exclusive OR (XOR) with assignment;
+ `>>`: Signed right shift (division by 2 to the power of the shift);
+ `>>=`: Right shift with assignment;
+ `>>>`: Unsigned right shift;
+ `>>>=`: Unsigned right shift with assignment;
+ `<<`: Left shift (multiplication by 2 to the power of the shift);
+ `<<=`: Left shift with assignment.

[Back to contents](#java-core)

## Where and why is the `abstract` modifier used?
A class marked with the `abstract` modifier is called an abstract class. Such classes can only serve as ancestors for other classes. Creating instances of an abstract class itself is not allowed. At the same time, the subclasses of an abstract class can be either other abstract classes or classes that allow creating objects.

A method marked with the keyword `abstract` is an abstract method, i.e. a method that has no implementation. If a class contains at least one abstract method, the whole class must be declared abstract.

Using abstract classes and methods makes it possible to describe a template of an object that must be implemented in other classes. The abstract class itself describes only some behavior common to all descendants.

[Back to contents](#java-core)

## Define the concept of _"interface"_. What default modifiers do interface fields and methods have?
The `interface` keyword is used to create fully abstract types. The main purpose of an interface is to define how we can use the class that implements it. The creator of an interface defines the method names, parameter lists and return types, but does not implement their behavior. All methods are implicitly declared as `public`.

Starting with Java 8, interfaces may contain default method implementations (`default`) and static methods (`static`).

An interface may also contain fields. In this case they are automatically `public`, `static` and `final` (immutable).

[Back to contents](#java-core)

## How does an abstract class differ from an interface? When should you use an abstract class and when an interface?
+ In Java a class can implement several interfaces at once, but can inherit from only one class.
+ Abstract classes are used only when an "is a" relationship is present. Interfaces can be implemented by classes that are not related to each other.
+ An abstract class is a means of avoiding writing repeated code, a tool for partial implementation of behavior. An interface is a means of expressing the semantics of a class, a contract describing capabilities. All methods of an interface are implicitly declared as `public abstract` or (starting with Java 8) `default` - methods with a default implementation - and its fields are `public static final`.
+ Interfaces allow creating type structures without a hierarchy.
+ By inheriting from an abstract class, a class "dissolves" its own individuality. By implementing an interface, it extends its own functionality.

Abstract classes contain a partial implementation that is complemented or extended in subclasses. In this case all subclasses are similar to each other in the part of the implementation inherited from the abstract class, and differ only in their own implementation of the parent's abstract methods. Therefore abstract classes are used when building a hierarchy of classes of one type that are very similar to each other. In this case inheriting from an abstract class that implements the default behavior of an object can be useful, since it avoids writing repeated code. In all other cases it is better to use interfaces.

[Back to contents](#java-core)

## Why do some interfaces not define any methods at all?
These are the so-called _marker interfaces_. They simply indicate that a class belongs to a certain type. An example is the `Cloneable` interface, which indicates that the class supports the cloning mechanism.

[Back to contents](#java-core)

## Why can't an interface method be declared with the `final` modifier?
In the case of interfaces, specifying the `final` modifier is meaningless, because all interface methods are implicitly declared abstract, i.e. they cannot be executed without being implemented somewhere else, and this cannot be done if the method is `final`.

[Back to contents](#java-core)

## Which has a higher level of abstraction - _class_, _abstract class_ or _interface_?
The interface.

[Back to contents](#java-core)

## Can an object access a class member declared as `private`? If so, how?
+ Inside the class, access to a private variable is unrestricted;
+ A nested class has full access to all (including private) members of the class containing it;
+ Access to private variables from outside can be organized through non-private methods provided by the class developer. For example: `getX()` and `setX()`.
+ Through the reflection mechanism (Reflection API):

```java
class Victim { 
    private int field = 42;
}
//...
Victim victim = new Victim(); 
Field field = Victim.class.getDeclaredField("field"); 
field.setAccessible(true); 
int fieldValue = (int) field.get(victim);
//...
```

[Back to contents](#java-core)

## What is the order of calling constructors and initialization blocks with regard to the class hierarchy?
First, all static blocks are called, starting from the first static block of the root ancestor and going down the hierarchy chain to the static blocks of the class itself.

Then the non-static initialization blocks of the root ancestor are called, the constructor of the root ancestor, and so on, down to the non-static blocks and the constructor of the class itself.

>Parent static block(s) → Child static block(s) → Grandchild static block(s)
>
> → Parent non-static block(s) → Parent constructor →
>
> → Child non-static block(s) → Child constructor →
>
> → Grandchild non-static block(s) → Grandchild constructor

Example 1:

```java
public class MainClass {

    public static void main(String args[]) {
        System.out.println(TestClass.v);
        new TestClass().a();
    }

}
```

```java
public class TestClass {

    public static String v = "Some val";

    {
        System.out.println("!!! Non-static initializer");
    }

    static {
        System.out.println("!!! Static initializer");
    }

    public void a() {
        System.out.println("!!! a() called");
    }

}
```

Output:

```
!!! Static initializer
Some val
!!! Non-static initializer
!!! a() called
```

Example 2:

```java
public class MainClass {

    public static void main(String args[]) {        
        new TestClass().a();
    }

}
```

```java
public class TestClass {

    public static String v = "Some val";

    {
        System.out.println("!!! Non-static initializer");
    }

    static {
        System.out.println("!!! Static initializer");
    }

    public void a() {
        System.out.println("!!! a() called");
    }

}
```

Output:

```
!!! Static initializer
!!! Non-static initializer
!!! a() called
```

[Back to contents](#java-core)

## Why are initialization blocks needed and what kinds are there?
Initialization blocks are code enclosed in curly braces and placed inside a class, outside the declarations of methods or constructors.

+ There are static and non-static initialization blocks.
+ An initialization block is executed before the class is initialized by the class loader or before an object of the class is created with a constructor.
+ Several initialization blocks are executed in the order in which they appear in the class code.
+ An initialization block can generate exceptions, if their declarations are listed in the `throws` clause of all constructors of the class.
+ An initialization block can also be created in an anonymous class.

[Back to contents](#java-core)

## To which Java constructs is the `static` modifier applicable?
+ fields;
+ methods;
+ nested classes;
+ initialization blocks;
+ members of the `import` section.

[Back to contents](#java-core)

## What are static initialization blocks used for in Java?
Static initialization blocks are used to execute code that should run once when the class is initialized by the class loader, at the moment before objects of this class are created with a constructor. Such a block (unlike non-static ones, which belong to a specific object of the class) belongs only to the class itself (to the metaclass object `Class`).

[Back to contents](#java-core)

## What happens if an exception occurs in an initialization block?
For non-static initialization blocks, if throwing an exception is written explicitly, its declaration must be listed in the `throws` clause of all constructors of the class. Otherwise there will be a compilation error. For a static block, throwing an exception explicitly leads to a compilation error.

In other cases, exceptions behave as they would anywhere else. The class will not be initialized if the error occurs in a static block, and the object of the class will not be created if the error occurs in a non-static block.

[Back to contents](#java-core)

## Which exception is thrown when an error occurs in a class initialization block?
If the exception that occurred is a subclass of `RuntimeException`:

+ for static initialization blocks `java.lang.ExceptionInInitializerError` will be thrown;
+ for non-static blocks the source exception will be propagated.

If the exception that occurred is a subclass of `Error`, then in both cases `java.lang.Error` will be thrown. Exception: `java.lang.ThreadDeath` - the death of a thread. In this case no exception is thrown at all.

[Back to contents](#java-core)

## Can a static method be overridden or overloaded?
Overloaded - yes. Everything works exactly as with ordinary methods: two static methods can have the same name if the number or types of their parameters differ.

Overridden - no. The choice of the static method to call is made by early binding (at compile time, not at run time), and the parent's method will always be executed, although syntactically overriding a static method is a perfectly valid language construct.

In general, it is recommended to access static fields and methods through the class name rather than through an object.

[Back to contents](#java-core)

## Can non-static methods overload static ones?
Yes. As a result there will be two different methods. The static one belongs to the class and is accessible through its name, while the non-static one belongs to a specific object and is accessible through a call on that object.

[Back to contents](#java-core)

## Can the access level or the return type be narrowed when overriding a method?

+ When overriding a method, you cannot narrow the access modifier of the method (for example, from `public` in `MainClass` to `private` in `Class extends MainClass`).
+ You cannot change the return type when overriding a method; this produces the error "attempting to use incompatible return type".
+ The return type can be narrowed if the types are compatible.

For example:

```java
public class Animal {

    public Animal eat() {
        System.out.println("animal eat");
        return null;
    }
    
    public Long calc() {
        return null;
    }

}
public class Dog extends Animal {

    public Dog eat() {
        return new Dog();
    }
/*attempting to use incompatible return type
    public Integer calc() {
        return null;
    }
*/
}
```

[Back to contents](#java-core)

## When overriding a method, is it possible to change the access modifier, the return type, the argument types or their number, the argument names or their order; to remove, add or reorder elements of the `throws` clause?
When overriding a method, narrowing the access modifier is not allowed, because this would violate the _Liskov substitution principle_. Widening the access level is possible.

Everything that does not prevent the compiler from understanding which method of the parent class is meant can be changed:

+ The return type can be changed when overriding a method only in the direction of narrowing (to a subclass of the parent's return type).
+ When the type, number or order of arguments is changed, _overloading_ happens instead of overriding.
+ The `throws` clause of a method may be omitted, but keep in mind that it remains valid if it is already declared in the parent class's method. It is also possible to add new exceptions that are subclasses of already declared ones, or the `RuntimeException`. The order of such elements does not matter when overriding.

[Back to contents](#java-core)

## How do you access the overridden methods of the parent class?
With the `super` keyword we can access any member of the parent class - a method or a field - as long as it is not declared `private`.

```java
super.method();
```

[Back to contents](#java-core)

## Can a method be declared abstract and static at the same time?
No. In this case the compiler will report an error: _"Illegal combination of modifiers: 'abstract' and 'static'"_. The `abstract` modifier says that the method will be implemented in another class, while `static`, on the contrary, indicates that the method is accessible through the class name.

[Back to contents](#java-core)

## What is the difference between an instance member of a class and a static member of a class?
The `static` modifier means that the given method or field belongs to the class itself and can be accessed even without creating an instance of the class. Fields marked `static` are initialized when the class is initialized. Methods declared as `static` are subject to a number of restrictions:

+ They can only call other static methods.
+ They can only access static variables.
+ They cannot refer to the `this` or `super` members.

Unlike static ones, instance fields of a class belong to a specific object and can have different values for each object. An instance method can be called only after an object of the class has been created.

Example:
```java
public class MainClass {

	public static void main(String args[]) {
		System.out.println(TestClass.v);
		new TestClass().a();
		System.out.println(TestClass.v);
	}

}
```

```java
public class TestClass {

	public static String v = "Initial val";

	{
		System.out.println("!!! Non-static initializer");
		v = "Val from non-static";
	}

	static {
		System.out.println("!!! Static initializer");
		v = "Some val";
	}

	public void a() {
		System.out.println("!!! a() called");
	}

}
```

Output:

```
!!! Static initializer
Some val
!!! Non-static initializer
!!! a() called
Val from non-static

```

[Back to contents](#java-core)

## Where is initialization of static and non-static fields allowed?
+ Static fields can be initialized at declaration, in a static initialization block, or in a non-static initialization block.
+ Non-static fields can be initialized at declaration, in a non-static initialization block, or in the constructor.

[Back to contents](#java-core)

## What types of classes exist in Java?
+ _Top level class_ (ordinary class):
    + _Abstract class_;
    + _Final class_.
+ _Interfaces_.
+ _Enum_.
+ _Nested class_:
    + _Static nested class_;
    + _Member inner class_ (simple inner class);
    + _Local inner class_;
    + _Anonymous inner class_.

[Back to contents](#java-core)

## Tell about nested classes. In what cases are they used?
A class is called nested (_Nested class_) if it is defined inside another class. A nested class should be created only to serve the class enclosing it. If the nested class turns out to be useful in some other context, it should become a top-level class. Nested classes have access to all (including private) fields and methods of the outer class, but not vice versa. Because of this permission, the use of nested classes leads to some violation of encapsulation.

There are four categories of nested classes:
+ _Static nested class_;
+ _Member inner class_ (simple inner class);
+ _Local inner class_;
+ _Anonymous inner class_.

Such classes, except the first one, are also called inner classes (_Inner class_). Inner classes are associated not with the outer class, but with an instance of the outer class.

Each category has recommendations on its use. If a nested class must be visible outside a single method, or it is too long to be conveniently placed within a single method, and if each instance of such a class needs a reference to the enclosing instance, then a non-static inner class is used. If a reference to the enclosing class is not required, it is better to make the class static. If a class is needed only inside some method, and instances of this class must be created only in this method, a local class is used. And if, in addition, the class is used in only one place and a type describing this class already exists, it is recommended to make it an anonymous class.

[Back to contents](#java-core)

## What is a _"static class"_?
It is a nested class declared with the `static` keyword. The `static` modifier is not applicable to top-level classes.

[Back to contents](#java-core)

## What are the features of using nested classes - static and inner? What is the difference between them?

+ Nested classes can access all members of the enclosing class, including private ones.
+ To create an object of a static nested class, an object of the outer class is not required.
+ From an object of a static nested class, non-static members of the enclosing class cannot be accessed directly, only through a reference to an instance of the outer class.
+ Ordinary nested classes cannot contain static methods, initialization blocks and classes. Static nested classes can.
+ An object of an ordinary nested class stores a reference to the object of the outer class. A static one has no such reference. Access to the instance of the enclosing class is done by specifying `.this` after its name. For example: `Outer.this`.

[Back to contents](#java-core)

## What is a _"local class"_? What are its features?
__Local inner class__ is a nested class that can be declared in any block where variables may be declared. Like member inner classes, local classes have names and can be used repeatedly. Like anonymous classes, they have an enclosing instance only when they are used in a non-static context.

Local classes have the following features:

+ They are visible only within the block in which they are declared;
+ They cannot be declared as `private`/`public`/`protected` or `static`;
+ They cannot contain static method and class declarations, but they can have final static fields initialized with a constant;
+ They have access to the fields and methods of the enclosing class;
+ They can access local variables and method parameters if those are declared `final`.

[Back to contents](#java-core)

## What are _"anonymous classes"_? Where are they used?
It is a nameless nested local class that may be declared anywhere in the enclosing class where expressions are allowed. The instance of an anonymous class is created at the same time as its declaration. Depending on its location, an anonymous class behaves like a static or a non-static nested class - in a non-static context it has an enclosing instance.

Anonymous classes have several restrictions:

+ They can be used in only one place in the program - the place where they are created;
+ They can be used only if there is no need to refer to the instance after it has been created;
+ They implement only the methods of their interface or superclass, i.e. they cannot declare any new methods, since there is no named type through which to access them.

Anonymous classes are usually used for:

+ creating a function object (_function object_), for example implementing the `Comparator` interface;
+ creating a process object (_process object_), such as instances of the `Thread`, `Runnable` classes and similar;
+ in a static factory method;
+ initializing a public static `final` field that corresponds to a complex enumeration of types, when each instance in the enumeration requires a separate subclass.

[Back to contents](#java-core)

## How can a nested class access a field of the outer class?
A static nested class has direct access only to the static fields of the enclosing class.

A simple inner class can access any field of the outer class directly. If the nested class already has a field with the same name, then such a field should be accessed through a reference to the outer instance. For example: `Outer.this.field`.

[Back to contents](#java-core)

## What is the `assert` operator used for?
__Assert__ is a special construct that allows checking assumptions about the values of arbitrary data at an arbitrary place in the program. An assertion can automatically signal that incorrect data has been detected, which usually leads to an abnormal termination of the program with an indication of where the incorrect data was found.

Assertions greatly simplify locating errors in code. Even checking the results of obviously correct code can be useful later, after refactoring that may make the code less obvious and let an error creep in.

Usually assertions are left enabled during development and testing, but disabled in release versions of programs.

Since assertions may be removed at compile time or at run time, they must not change the behavior of the program. If removing an assertion could change the behavior of the program, that is a clear sign of incorrect use of `assert`. Therefore, inside `assert` one must not call methods that change the state of the program or of its external environment.

In Java, assertions are implemented with the `assert` operator, which has the form:

`assert [boolean expression];` or `assert [boolean expression] : [expression of any type except void];`

When the program runs and assertion checking is enabled, the value of the boolean expression is computed, and if its result is `false`, the `java.lang.AssertionError` exception is thrown. In the case of the second form of the `assert` operator, the expression after the colon gives a detailed message about the error (the computed expression is converted to a string and passed to the `AssertionError` constructor).

[Back to contents](#java-core)

## What are _Heap_ and _Stack_ memory in Java? What is the difference between them?
__Heap__ is used by the Java Runtime to allocate memory for objects and classes. Creating a new object also happens in the heap. This is also the area where the garbage collector works. Any object created in the heap has global access and can be referenced from any part of the application.

__Stack__ is a storage area also located in the common random-access memory (_RAM_). Whenever a method is called, a new block is created in stack memory, which contains the primitives and references to other objects used in the method. As soon as the method finishes, its block is no longer used, thus freeing the space for the next method.
The size of stack memory is much smaller than the size of heap memory. The stack in Java works on the _LIFO_ (Last-In-First-Out) principle.

Differences between _Heap_ and _Stack_ memory:
+ The heap is used by all parts of the application, while the stack is used only by one thread of program execution.
+ Whenever an object is created, it is always stored in the heap, and the stack memory contains only a reference to it. Stack memory contains only local variables of primitive types and references to objects in the heap.
+ Objects in the heap are accessible from any point of the program, while stack memory cannot be accessed by other threads.
+ Stack memory exists only for a certain period of the program's work, while heap memory lives from the start to the end of the program's work.
+ If the stack memory is completely used up, the Java Runtime throws the `java.lang.StackOverflowError` exception. If the heap memory is full, the `java.lang.OutOfMemoryError: Java Heap Space` exception is thrown.
+ The size of the stack memory is much smaller than the heap memory.
+ Because of the simplicity of memory allocation, stack memory works much faster than the heap.

The `-Xms` and `-Xmx` JVM options are used to set the initial and maximum size of the heap. The size of the stack can be set with the `-Xss` option.

[Back to contents](#java-core)

## Is it true that primitive data types are always stored on the stack, and instances of reference types on the heap?
Not quite. A primitive field of a class instance is stored not on the stack but in the heap. Any object (everything that is explicitly or implicitly created with the `new` operator) is stored in the heap.

[Back to contents](#java-core)

## Are variables passed to methods by value or by reference?
In Java, parameters are always passed only by value, which is defined as "copy the value and pass the copy". For primitives this is a copy of the contents. For references it is also a copy of the contents, i.e. a copy of the reference. However, the internal members of reference types can be changed through such a copy, but the reference itself, pointing to the instance, cannot be changed.

[Back to contents](#java-core)

## What is the garbage collector for?
The garbage collector must do only two things:

+ Find garbage - unused objects. (An object is considered unused if none of the entities in the code currently being executed contains a reference to it, or the chain of references that could link the object to some entity of the application is broken);
+ Free memory from the garbage.

There are two approaches to detecting garbage:

+ _Reference counting_;
+ _Tracing_.

__Reference counting__. The essence of this approach is that each object has a counter. The counter stores information about how many references point to the object. When a reference is destroyed, the counter is decremented. If the value of the counter is zero, the object can be considered garbage. The main drawback of this approach is the difficulty of keeping the counter accurate. Also, with this approach it is hard to detect cyclic dependencies (when two objects refer to each other, but no live object refers to either of them), which leads to memory leaks.

The main idea of the __tracing__ approach is that only those objects can be considered alive that can be reached from root points (_GC Roots_), and those objects that are accessible from a live object. Everything else is garbage.

There are 4 types of root points:

+ Local variables and method parameters;
+ Threads;
+ Static variables;
+ References from JNI.

The simplest Java application will have root points:

+ Local variables inside the `main()` method and the parameters of the `main()` method;
+ The thread that executes `main()`;
+ Static variables of the class containing the `main()` method.

Thus, if we represent all objects and references between them as a tree, we need to walk from the root nodes (points) along all the edges. The nodes we can reach are not garbage, all others are garbage. With this approach cyclic dependencies are easily detected. The HotSpot VM uses exactly this approach.

---
There are two main methods for cleaning garbage from memory:

+ _Copying collectors_;
+ _Mark-and-sweep_.

With the __copying collectors__ approach, memory is divided into two parts, "from-space" and "to-space", and the principle of work is as follows:

+ Objects are created in the "from-space";
+ When the "from-space" is full, the application is suspended;
+ The garbage collector starts. The live objects in the "from-space" are found and copied to the "to-space";
+ When all objects have been copied, the "from-space" is completely cleared;
+ The "to-space" and the "from-space" swap roles.

The main advantage of this approach is that objects pack memory tightly. Disadvantages of the approach:

1. The application must be stopped for the time needed to complete the full garbage collection cycle;
2. In the worst case (when all objects are alive) the "from-space" and the "to-space" must be of the same size.

The working algorithm of __mark-and-sweep__ can be described as follows:

+ Objects are created in memory;
+ At the moment when the garbage collector needs to run, the application is suspended;
+ The collector walks through the tree of objects, marking the live objects;
+ The collector walks through all memory, finding all unmarked pieces of memory and saving them to the "free list";
+ When new objects start to be created, they are created in the memory available in the "free list".

Disadvantages of this method:

1. The application does not work while garbage collection is taking place;
2. The pause time depends directly on the size of memory and the number of objects;
3. If "compacting" is not used, memory will be used inefficiently.

The HotSpot VM garbage collectors use the combined approach __Generational Garbage Collection__, which allows using different algorithms for different stages of garbage collection. This approach relies on the facts that:

+ most of the created objects quickly become garbage;
+ there are few references between objects that were created in the past and objects that were just created.

[Back to contents](#java-core)

## How does the garbage collector work?
The garbage collection mechanism is the process of freeing space in the heap so that new objects can be added.

Objects are created with the `new` operator, which assigns a reference to the object. To finish working with an object, it is enough to stop referring to it, for example by assigning another object or the value `null` to the variable, or by finishing a method so that its local variables cease to exist naturally. Objects that have no references are commonly called garbage (_garbage_), which will be removed.

The Java virtual machine, using the garbage collection mechanism, guarantees that any object that has references remains in memory - all objects that are unreachable from the executing code, due to the absence of references to them, are deleted with the release of the memory allocated for them. More precisely, an object does not fall within the scope of the garbage collection process if it is reachable through a chain of references starting from a root (_GC Root_) reference, i.e. a reference that exists directly in the executing code.

Memory is freed by the garbage collector at its own discretion. A program may finish successfully without exhausting the free memory or even approaching that limit, and therefore it may never need the "services" of the garbage collector.

Garbage is collected by the system automatically, without intervention from the user or the programmer, but this does not mean that the process requires no attention at all. The need to create and delete a large number of objects significantly affects application performance, and if the speed of the program is an important factor, decisions related to creating objects should be thought through carefully - this, in turn, will reduce the volume of garbage to be recycled.

[Back to contents](#java-core)

## What kinds of garbage collectors are implemented in the HotSpot virtual machine?
Java HotSpot VM offers developers a choice of four different garbage collectors:

+ __Serial__ - the simplest option for applications with a small amount of data that are not sensitive to latency. It is used relatively rarely now, but on weak computers it may be chosen by the virtual machine as the default collector. Serial GC is enabled with the option `-XX:+UseSerialGC`.
+ __Parallel__ - inherits its collection approaches from the serial collector, but adds parallelism to some operations, as well as the ability to automatically adjust to the required performance parameters. The parallel collector is enabled with the option `-XX:+UseParallelGC`.
+ __Concurrent Mark Sweep (CMS)__ - aims to reduce maximum pauses by performing part of the garbage collection work in parallel with the main threads of the application. Suitable for working with relatively large volumes of data in memory. CMS GC is enabled with the option `-XX:+UseConcMarkSweepGC`.
+ __Garbage-First (G1)__ - created to replace CMS, especially in server applications running on multiprocessor servers and handling large volumes of data. _G1_ is enabled with the Java option `-XX:+UseG1GC`.

[Back to contents](#java-core)

## Describe the working algorithm of one of the garbage collectors implemented in the HotSpot VM.
__Serial Garbage Collector__ was one of the first garbage collectors in HotSpot VM. While this collector works, the application is suspended and continues to run only after garbage collection has finished.

The memory of the application is divided into three spaces:

+ _Young generation_. Objects are created in this area of memory.
+ _Old generation_. Objects that survive a "minor garbage collection" are moved to this area of memory.
+ _Permanent generation_. Here the metadata about objects, _Class data sharing (CDS)_ and the _string pool (String pool)_ are stored. The permanent area is divided into two: read-only and read-write. Obviously, in this case the read-only area is never cleaned by the garbage collector.

The Young generation memory area consists of three areas: _Eden_ and two smaller _Survivor spaces_ - _To space_ and _From space_. Most objects are created in the Eden area, except for very large objects that cannot be placed there and are therefore placed immediately in the Old generation. Objects that have survived at least one garbage collection, but have not yet reached the "age" threshold (_tenuring threshold_) to be moved to the Old generation, are moved into the Survivor spaces.

When the Young generation fills up, a light collection (_minor collection_) process starts in this area, as opposed to the process performed over the whole heap (_full collection_). It proceeds as follows: at the beginning of the work, one of the Survivor spaces - To space - is empty, and the other - From space - contains objects that survived the previous collections. The garbage collector looks for live objects in Eden and copies them into To space, and then also copies into it the live "young" objects (that is, those that have not yet survived the specified number of garbage collections) from From space. Old objects from From space are moved to the Old generation. After a light collection, From space and To space swap roles, the Eden area becomes empty, and the number of objects in the Old generation increases.

If, during the copying of live objects, To space overflows, the remaining live objects from Eden and From space that did not fit into To space will be moved to the Old generation, regardless of how many garbage collections they have survived.

Since with this algorithm the garbage collector simply copies all live objects from one memory area to another, such a collector is called _copying_. Obviously, for a copying garbage collector to work, the application must always have a free memory area into which the live objects will be copied, and this algorithm can be applied to memory areas that are relatively small compared to the total memory size of the application. The Young generation satisfies this condition exactly (by default, on client-type machines this area takes about 10% of the heap; the value may vary depending on the platform).

However, for garbage collection in the Old generation, which occupies most of the whole memory, a different algorithm is used.

In the Old generation, garbage collection is performed using the _mark-sweep-compact_ algorithm, which consists of three phases. In the _Mark_ phase, the garbage collector marks all live objects; then, in the _Sweep_ phase, all unmarked objects are deleted; and in the _Compact_ phase, all live objects are moved to the beginning of the Old generation, as a result of which the free memory after the cleanup forms a contiguous area. The compaction phase is performed in order to avoid fragmentation and simplify the process of memory allocation in the Old generation.

When the free memory is a contiguous area, a very fast (about a dozen machine instructions) _bump-the-pointer_ algorithm can be used to allocate memory for a newly created object: the address of the beginning of the free memory is stored in a special pointer, and when a request to create a new object arrives, the code checks that there is enough space for the new object and, if so, simply increments the pointer by the size of the object.

The serial garbage collector is well suited for most applications that use up to 200 megabytes of heap, run on client-type machines, and do not impose strict requirements on the length of garbage collection pauses. At the same time, the "stop-the-world" model may cause long pauses in the application when large volumes of memory are used. In addition, the serial algorithm does not allow making optimal use of the computer's computing resources, and the serial garbage collector can become a bottleneck when the application runs on multiprocessor machines.

[Back to contents](#java-core)

## What is the "string pool"?
The __string pool__ is a set of strings stored in the _Heap_.

+ The string pool is possible thanks to the immutability of strings in Java and the implementation of the idea of string interning;
+ The string pool helps to save memory, but for the same reason creating a string takes more time;
+ When a string is created using `"`, first a string with the same value is searched for in the pool; if it is found, its reference is simply returned, otherwise a new string is created in the pool, and then a reference to it is returned;
+ When the `new` operator is used, a new `String` object is created. Then, using the `intern()` method, this string can be placed into the pool, or a reference to another `String` object with the same value can be obtained from the pool;
+ The string pool is an example of the _Flyweight_ pattern.

[Back to contents](#java-core)

## What is `finalize()`? Why is it needed?
Through the call of the `finalize()` method (which is inherited from `java.lang.Object`), the JVM implements functionality similar to the destructors in C++, which are used to clean up memory before control is returned to the operating system. This method is called when the object is destroyed by the garbage collector, and by overriding `finalize()` you can program the actions necessary for the correct removal of a class instance - for example, closing network connections, database connections, releasing file locks, and so on.

After this method has been executed, the object must be collected by the garbage collector again (and this is considered a serious problem of the `finalize()` method, because it prevents the garbage collector from freeing memory). The call of this method is not guaranteed, because the application may terminate before garbage collection is started.

The object will not necessarily become available for collection immediately - the `finalize()` method may save a reference to the object somewhere. Such a situation is called "resurrection" of the object and is considered an anti-pattern. The main problem of such a trick is that an object can be "resurrected" only once.

Example:
```java
public class MainClass {

	public static void main(String args[]) {
		TestClass a = new TestClass();
		a.a();
		a = null;
		a = new TestClass();
		a.a();
		System.out.println("!!! done");
	}
}
```
```java

public class TestClass {

	public void a() {
		System.out.println("!!! a() called");
	}

	@Override
	protected void finalize() throws Throwable {
		System.out.println("!!! finalize() called");
		super.finalize();
	}
}
```
Since in this case the garbage collector may not be invoked at all (because of the simplicity of the application), the output of the program will most likely be the following:
```
!!! a() called
!!! a() called
!!! done
```
Now let's make the program a bit more complicated by adding a forced call of the Garbage Collector:
```java
public class MainClass {

	public static void main(String args[]) {
		TestClass a = new TestClass();
		a.a();
		a = null;
		System.gc(); // Force a call of the garbage collector
		a = new TestClass();
		a.a();
		System.out.println("!!! done");
	}

}
```
As was said earlier, the Garbage Collector may run at different times, so the output may differ from run to run:
Variant a:
```
!!! a() called
!!! a() called
!!! done
!!! finalize() called
```
Variant b:
```
!!! a() called
!!! a() called
!!! finalize() called
!!! done
```


[Back to contents](#java-core)

## What happens to the garbage collector if the `finalize()` method takes a noticeably long time, or if an exception is thrown during its execution?
The `finalize()` calls themselves happen in a separate thread called _Finalizer_ (`java.lang.ref.Finalizer.FinalizerThread`), which is created when the virtual machine starts (in the static section when the `Finalizer` class is loaded). The `finalize()` methods are called sequentially in the order in which the garbage collector added them to the list. Accordingly, if some `finalize()` hangs, it will hang the _Finalizer_ thread, but not the garbage collector. This means, in particular, that objects without a `finalize()` method will be removed as usual, while objects that have one will be added to the queue until the _Finalizer_ thread is freed, the application terminates, or memory runs out.

The same applies to exceptions thrown during `finalize()`: the `runFinalizer()` method of the _Finalizer_ thread ignores all exceptions thrown while `finalize()` is executed. Thus, the occurrence of an exceptional situation does not affect the operability of the garbage collector in any way.

[Back to contents](#java-core)

## How do `final`, `finally` and `finalize()` differ?
The `final` modifier:

+ A class cannot have subclasses;
+ A method cannot be overridden in subclasses;
+ A field cannot change its value after initialization;
+ Local variables cannot be changed after being assigned a value;
+ Method parameters cannot change their value inside the method.

The `finally` clause guarantees that the code in it will be executed regardless of which exceptions were thrown and caught in the `try-catch` block.

The `finalize()` method is called before the garbage collector deletes the object.

Example:
```java

public class MainClass {

	public static void main(String args[]) {
		TestClass a = new TestClass();
		System.out.println("result of a.a() is " + a.a());
		a = null;
		System.gc(); // Force a call of the garbage collector
		a = new TestClass();
		System.out.println("result of a.a() is " + a.a());
		System.out.println("!!! done");
	}

}
```

```java
public class TestClass {

	public int a() {
		try {
			System.out.println("!!! a() called");
			throw new Exception("");
		} catch (Exception e) {
			System.out.println("!!! Exception in a()");
			return 2;
		} finally {
			System.out.println("!!! finally in a() ");
		}
	}

	@Override
	protected void finalize() throws Throwable {
		System.out.println("!!! finalize() called");
		super.finalize();
	}
}
```

Output:

```
!!! a() called
!!! Exception in a()
!!! finally in a() 
result of a.a() is 2
!!! a() called
!!! Exception in a()
!!! finally in a() 
!!! finalize() called
result of a.a() is 2
!!! done
```

[Back to contents](#java-core)

## Tell about type casting. What are downcasting and upcasting?
Java is a strongly typed programming language, which means that every expression and every variable has a strictly defined type already at compile time. However, a mechanism of _type casting_ is defined - a way of converting the value of a variable of one type into a value of another type.

Java has several kinds of casting:

+ __Identity__. Conversion of an expression of any type to exactly the same type is always allowed and happens automatically.
+ __Widening primitive conversion (upcasting)__. Means a transition from a less capacious type to a more capacious one. For example, from the `byte` type (length 1 byte) to the `int` type (length 4 bytes). Such conversions are safe in the sense that the new type always guaranteed to hold all the data stored in the old type, so no data is lost. This kind of casting is always allowed and happens automatically.
+ __Narrowing primitive conversion (downcasting)__. Means a transition from a more capacious type to a less capacious one. In such a conversion there is a risk of losing data. For example, if an `int` number was greater than `127`, then when it is cast to `byte`, the values of the bits above the eighth will be lost. In Java such a conversion must be performed explicitly, and all high-order bits that do not fit into the new type are simply discarded - no rounding or other actions are performed to obtain a more correct result.
+ __Widening reference conversion__. Means implicit upward casting, or a transition from a more specific type to a less specific one, i.e. a transition from a descendant to an ancestor. It is always allowed and happens automatically.
+ __Narrowing reference conversion__. Means downward casting, that is, casting from an ancestor to a descendant (subtype). It is possible only if the source variable is a subtype of the type being cast to. If the types do not match at run time, a `ClassCastException` is thrown. It requires an explicit indication of the type.
+ __Conversion to String__. Any type can be converted to a string, i.e. to an instance of the `String` class.
+ __Forbidden conversions__. Not all casts between arbitrary types are allowed. For example, forbidden conversions include casts from any reference type to a primitive type and vice versa (except conversion to a string). Moreover, it is impossible to cast classes that are on different branches of the inheritance tree to each other, and so on.

When casting reference types, nothing happens to the object itself - only the type of the reference through which the object is accessed changes.

To check whether a cast is possible, the `instanceof` operator should be used:

```java
Parent parent = new Child();
if (parent instanceof Child) {
    Child child = (Child) parent;
}
```

[Back to contents](#java-core)

## When can a `ClassCastException` be thrown in an application?
`ClassCastException` (a subclass of `RuntimeException`) is an exception that is thrown when a type cast fails.

[Back to contents](#java-core)

## What are literals?
__Literals__ are explicitly given values in the program code - constants of a certain type that are present in the code at the moment the program runs.
```java
class Test {
   int a = 0b1101010110;
   public static void main(String[] args) {
       System.out.println("Hello world!");       
   }
}
```
In this class, "Hello world!" is a literal.

The value `0b1101010110` assigned to the variable `a` is also a literal.

Literals are of different types, which are determined by their purpose and by the way they are written.

[Back to contents](#java-core)

## What is _autoboxing_ in Java, and what are the rules for boxing primitive types into wrapper classes?
__Autoboxing__ is a mechanism of implicit initialization of objects of the wrapper classes (`Byte`, `Short`, `Integer`, `Long`, `Float`, `Double`, `Character`, `Boolean`) with the values of the corresponding source primitive types (`byte`, `short`, `int`...), without an explicit use of the class constructor.

+ Autoboxing happens when a primitive is directly assigned to a wrapper class (using the `=` operator), or when a primitive is passed as a method parameter (of the wrapper class type).

+ Both variables of primitive types and compile-time constants (literals and `final` primitives) can be subject to autoboxing. In this case literals must be syntactically correct for initializing a variable of the source primitive type.

+ Autoboxing of variables of primitive types requires an exact match of the source primitive type with the type of the wrapper class. For example, trying to box a variable of type `byte` into `Short`, without first explicitly casting `byte` to `short`, will cause a compilation error.

+ Autoboxing of primitive constants allows wider matching boundaries. In this case the compiler is able to perform an implicit widening/narrowing of the primitive types beforehand:
    1) an implicit widening/narrowing of the source primitive type to the primitive type corresponding to the wrapper class (to convert `int` to `Byte`, the compiler first implicitly narrows `int` to `byte` itself);
    2) autoboxing of the primitive into the corresponding wrapper class. However, in this case there are two additional restrictions:
        a) the primitive can be assigned to the wrapper only with the `=` operator (such a primitive cannot be passed as a method parameter without an explicit cast);
        b) the type of the left operand must not be wider than `Character`, and the type of the right one must not be wider than `int`: widening/narrowing of `byte` to/from `short`, `byte` to/from `char`, `short` to/from `char`, and only narrowing of `byte` from `int`, `short` from `int`, `char` from `int` are allowed. All other cases require an explicit type cast).

An additional feature of the integer wrapper classes created by autoboxing of constants in the range `-128 ... +127` is that they are cached by the JVM. Therefore such wrappers with the same values will be references to the same object.

[Back to contents](#java-core)

## What are the features of the `String` class?
+ It is an immutable and final data type;
+ String literals, interned `String` objects, are stored by the JVM in the string pool;
+ A `String` object can be obtained by using double quotes;
+ The `+` operator can be used to concatenate strings;
+ Starting with Java 7, strings can be used in a `switch` statement.

[Back to contents](#java-core)

## Why is `String` an immutable and final class?
There are several advantages to strings being immutable:

+ The string pool is possible only because the string is immutable: the virtual machine thus keeps more free space in the _Heap_, since different string variables point to the same object in the pool. If strings were mutable, interning of strings would not be possible, because changing the value of one variable would affect all the other variables referring to this string.
+ If a string were mutable, this would be a serious security threat to the application. For example, the database user name and password are passed as strings to obtain a database connection, and in socket programming the host and port details are passed as strings. Since a string is immutable, its value cannot be changed; otherwise an attacker could change the value of the reference and cause security problems in the application.
+ Immutability avoids the need for synchronization: strings are thread-safe, and one string instance can be shared by different threads.
+ Strings are used by the _classloader_, and immutability ensures the correctness of class loading.
+ Since a string is immutable, its `hashCode()` is cached at the moment of creation and does not need to be calculated again. This makes the string an excellent candidate for a key in a `HashMap`, because its processing is faster.

[Back to contents](#java-core)

## Why is `char[]` preferable to `String` for storing a password?
Once created, a string stays in the pool until it is removed by the garbage collector. Therefore, even after the password has been used, it remains available in memory for some time, and there is no way to avoid this. This poses a certain security risk, because anyone with access to the memory can find the password in plain text.
If an array of characters is used to store the password, it can be cleared immediately after the password is no longer needed, avoiding the security risk inherent in a string.

[Back to contents](#java-core)

## Why is a string a popular key in `HashMap` in Java?
Since strings are immutable, their hash code is computed and cached at the moment of creation, without requiring recalculation during further use. Therefore, as keys of a `HashMap`, they are processed faster.

[Back to contents](#java-core)

## What does the `intern()` method of the `String` class do?
The `intern()` method is used to save a string into the string pool, or to get a reference if such a string is already in the pool.

[Back to contents](#java-core)

## Can strings be used in a `switch` statement?
Yes, starting with Java 7 strings can be used in the `switch` statement; earlier versions of Java do not support this. In this case:

+ the strings involved are case-sensitive;
+ the `equals()` method is used to compare the obtained value with the values of the `case` labels, so to avoid a `NullPointerException` it is worth checking for `null`;
+ according to the documentation, for strings in a `switch` in Java 7, the Java compiler generates more efficient bytecode than for a chain of `if`-`else` conditions.

[Back to contents](#java-core)

## What is the main difference between `String`, `StringBuffer` and `StringBuilder`?
The `String` class is immutable - an object of this class cannot be modified, it can only be replaced by creating a new instance.

The `StringBuffer` class is mutable - `StringBuffer` should be used when the content needs to be modified frequently.

The `StringBuilder` class was added in Java 5 and is identical to the `StringBuffer` class in every respect except that it is not synchronized, and therefore its methods execute significantly faster.

[Back to contents](#java-core)


## What is the `Object` class? What methods does it have?
`Object` is the base class for all other objects in Java. Every class inherits from `Object` and, accordingly, inherits its methods:

`public boolean equals(Object obj)` - used to compare objects by value;

`int hashCode()` - returns the hash code of the object;

`String toString()` - returns the string representation of the object;

`Class getClass()` - returns the class of the object at run time;

`protected Object clone()` - creates and returns a copy of the object;

`void notify()` - resumes a thread waiting on the monitor;

`void notifyAll()` - resumes all threads waiting on the monitor;

`void wait()` - stops the calling thread until another thread calls the `notify()` or `notifyAll()` method for this object;

`void wait(long timeout)` - stops the calling thread for a certain time or until another thread calls the `notify()` or `notifyAll()` method for this object;

`void wait(long timeout, int nanos)` - stops the calling thread for a certain time or until another thread calls the `notify()` or `notifyAll()` method for this object;

`protected void finalize()` - may be called by the garbage collector at the moment of deleting the object during garbage collection.

[Back to contents](#java-core)

## Define the concept of "constructor".
A __constructor__ is a special method that has no return type and has the same name as the class in which it is used. A constructor is called when a new object of the class is created, and it defines the actions necessary for its initialization.

[Back to contents](#java-core)

## What is a _"default constructor"_?
If a class does not define a constructor, the compiler generates a constructor without arguments - the so-called __"default constructor"__.

```java
public ClassName() {}
```

If the class already has some constructor defined, the default constructor is not created, and if it is needed, it must be declared explicitly.

[Back to contents](#java-core)

## How do the default constructor, the copy constructor and the constructor with parameters differ?

The default constructor has no arguments. The copy constructor takes an existing object of the class as an argument in order to subsequently create its clone. A constructor with parameters has arguments in its signature (usually needed to initialize the fields of the class).

[Back to contents](#java-core)

## Where and how can you use a private constructor?
A private constructor (marked with the keyword `private`, hidden) can be used by a public static method that generates objects of this class. Access to it is also allowed to nested classes, which can use it for their needs.

[Back to contents](#java-core)

## Tell about class loaders and dynamic class loading.
The basis of working with classes in Java is class loaders - ordinary Java objects that provide an interface for finding and creating the class object by its name while the application is running.

At the start of the program, 3 main class loaders are created:

+ __Bootstrap (primordial) class loader__. Loads the main system and internal JDK classes (_Core API_ - the `java.*` packages (`rt.jar` and `i18n.jar`)). It is important to note that the bootstrap loader is the _"original"_ or _"root"_ one and is part of the JVM, and therefore it cannot be created inside the program code.
+ __Extension class loader__. Loads various extension packages located in the `<JAVA_HOME>/lib/ext` directory or in another directory described in the system property `java.ext.dirs`. This makes it possible to update and add new extensions without modifying the settings of the applications that use them. The extension class loader is implemented by the class `sun.misc.Launcher$ExtClassLoader`.
+ __System (application) class loader__. Loads classes whose paths are specified in the `CLASSPATH` environment variable or in the JVM launch command line after the `-classpath` or `-cp` keys. The system class loader is implemented by the class `sun.misc.Launcher$AppClassLoader`.

Class loaders are hierarchical: each of them (except the bootstrap one) has a parent loader, and in most cases, before trying to load a class itself, it first sends a request to its parent loader to load the specified class. Such delegation allows a class to be loaded by the loader that is closest to the bootstrap one in the delegation hierarchy. As a consequence, classes are searched for in sources in order of their trustworthiness: first in the _Core API_ library, then in the extensions folder, and then in the local `CLASSPATH` files.

The process of loading a class consists of three parts:

+ _Loading_ - at this phase the class file is searched for and physically loaded from a certain source (depending on the loader). This process defines the basic representation of the class in memory. At this stage such concepts as "methods", "fields", etc. are not yet known.
+ _Linking_ - a process that can be divided into 3 parts:
    + _Bytecode verification_ - checking the bytecode for compliance with the requirements defined in the JVM specification.
    + _Class preparation_ - creation and initialization of the structures needed to represent the fields, methods, implemented interfaces, etc., defined in the loaded class.
    + _Resolving_ - loading the set of classes that the loaded class refers to.
+ _Initialization_ - calling static initialization blocks and assigning default values to the class fields.

Dynamic class loading in Java has a number of features:

+ _lazy loading and linking of classes_. Classes are loaded only when needed, which saves resources and distributes the load.
+ _checking the correctness of the loaded code (type safeness)_. All actions related to type usage control are performed only during class loading, avoiding additional load during code execution.
+ _programmable loading_. A custom loader fully controls the process of obtaining the requested class - whether to search for the bytecode and create the class itself, or to delegate its creation to another loader. In addition, it is possible to set various security attributes for loaded classes, thus allowing the work with code from untrusted sources.
+ _multiple namespaces_. Each loader has its own namespace for the classes it creates. Accordingly, classes loaded by two different loaders from the same bytecode will be different in the system.

There are several ways to initiate loading of the required class:

+ explicit: calling `ClassLoader.loadClass()` or `Class.forName()` (the loader that created the current class is used by default, but an explicit loader can also be specified);
+ implicit: when a class not used before is required for the further work of the application, the JVM initiates its loading.

[Back to contents](#java-core)

## What is _Reflection_?
__Reflection__ is a mechanism for obtaining data about a program during its execution (runtime). In Java, _Reflection_ is carried out with the _Java Reflection API_, which consists of classes from the `java.lang` and `java.lang.reflect` packages.

Capabilities of the Java Reflection API:

+ Determining the class of an object;
+ Obtaining information about the modifiers of the class, its fields, methods, constructors and superclasses;
+ Determining the interfaces implemented by a class;
+ Creating an instance of a class;
+ Getting and setting the values of the fields of an object;
+ Calling the methods of an object;
+ Creating a new array.

[Back to contents](#java-core)

## What is `equals()` for? How does it differ from the `==` operator?
The `equals()` method defines the equivalence relation of objects.

When objects are compared with `==`, only the references are compared. When compared with an `equals()` overridden by the developer - the internal state of the objects is compared.

[Back to contents](#java-core)

## If you want to override `equals()`, what conditions must be satisfied?
## What properties does the equivalence relation defined by `equals()` have?
+ _Reflexivity_: for any reference to a value `x`, `x.equals(x)` returns `true`;
+ _Symmetry_: for any references to values `x` and `y`, `x.equals(y)` must return `true` if and only if `y.equals(x)` returns `true`;
+ _Transitivity_: for any references to values `x`, `y` and `z`, if `x.equals(y)` and `y.equals(z)` return `true`, then `x.equals(z)` also returns `true`;
+ _Consistency_: for any references to values `x` and `y`, if `x.equals(y)` is called several times, it will consistently return `true` or consistently return `false`, provided that no information used in the comparison of the objects has changed.

For any non-null reference to a value `x`, the expression `x.equals(null)` must return `false`.

[Back to contents](#java-core)

## Rules for overriding the `Object.equals()` method.
1. Use the `==` operator to check whether the argument is a reference to the given object. If it is, return `true`. If the object being compared is `null`, `false` must be returned.
2. Use the `getClass()` method to check whether the argument has the correct type. If it does not, return `false`.
3. Cast the argument to the correct type. Since this operation follows the `instanceof` check, it is guaranteed to succeed.
4. Go through all significant fields of the class and check that the value of each field in the current object and the value of the same field in the argument being compared are equal. If the checks for all fields pass successfully, return `true`, otherwise return `false`.

After overriding the `equals()` method, check whether the resulting equivalence relation is reflexive, symmetric, transitive and consistent. If the answer is negative, the method must be corrected accordingly.

[Back to contents](#java-core)

## What is the relation between `hashCode()` and `equals()`?
## If `equals()` is overridden, are there any other methods that should be overridden?
Equal objects must return equal hash codes. When `equals()` is overridden, the `hashCode()` method must also be overridden.

[Back to contents](#java-core)

## What will happen if `equals()` is overridden without overriding `hashCode()`? What problems may arise?
Classes and methods that rely on the rules of this contract may work incorrectly. For example, for `HashMap` this may lead to a "key-value" pair that was put into it not being found when a new instance of the key is used.

[Back to contents](#java-core)

## How are the `hashCode()` and `equals()` methods implemented in the `Object` class?
The implementation of the `Object.equals()` method comes down to checking the equality of two references:

```java
public boolean equals(Object obj) {
  return (this == obj);
}
```

The implementation of the `Object.hashCode()` method is described as `native`, i.e. it is defined not by Java code and in general depends on the implementation of the JVM:

```java 
public native int hashCode();
```

In HotSpot JVM the default hash code is computed using a pseudo-random number generation algorithm - Xorshift.

[Back to contents](#java-core)

## What is the `hashCode()` method for?
The `hashCode()` method is needed to compute the hash code of the object passed as an input parameter. In Java this is an integer; in a broader sense, it is a fixed-length bit string obtained from an array of arbitrary length. This method is implemented so that for the same input object the hash code is always the same. It should be understood that in Java the set of possible hash codes is limited by the `int` type, while the set of objects is not limited at all. Because of this, it is quite possible that the hash codes of different objects coincide:

+ if the hash codes are different, then the objects are guaranteed to be different;
+ if the hash codes are equal, the objects are not necessarily equal (they may be different).

[Back to contents](#java-core)

## What are the rules for overriding the `Object.hashCode()` method?
## Are there any recommendations on which fields should be used when computing `hashCode()`?
General advice: choose fields that with a high probability will differ. For this, use unique fields, preferably primitive ones, such as `id` or `uuid`. At the same time, the rule must be followed: if fields are used in computing `hashCode()`, they must also be used in `equals()`.

[Back to contents](#java-core)

## Can different objects have the same `hashCode()`?
Yes, they can. The `hashCode()` method does not guarantee the uniqueness of the returned value. A situation in which different objects have the same hash codes is called a _collision_. The probability of a collision depends on the algorithm used to generate the hash code.

[Back to contents](#java-core)

## If the class `Point` with fields `x` and `y` implements `equals()` by comparing both fields, but `hashCode()` returns only `x`, will such points be correctly put into and retrieved from a `HashSet`?
`HashSet` uses `HashMap` to store elements. When an element is added to a `HashMap`, the hash code is computed, and it determines the position in the array where the new element will be inserted. All instances of the `Point` class with the same `x` will have the same hash code, which will degenerate the hash table into a list.

When a collision occurs in a `HashMap`, the list is checked for the presence of the element: `e.hash == hash && ((k = e.key) == key || key.equals(k))`. If the element is found, its value is overwritten. In our case, for different objects the `equals()` method will return `false`. Accordingly, the new element will be successfully added to the `HashSet`. Retrieving the element will also succeed. But the performance of such code will be low, because of the inefficiency of the hash function, which can produce a large number of collisions.
[Back to contents](#java-core)

## Can two different references (`ref0` and `ref1`) to different objects have `ref0.equals(ref1)` return `true`?
Yes, they can. For this, the `equals()` method must be overridden in the class of these objects.

If the `Object.equals()` method is used, then for two references `x` and `y` the method returns `true` if and only if both references point to the same object (i.e. `x == y` returns `true`).

[Back to contents](#java-core)

## Can different references to the same object (`ref0` and `ref1`) have `ref0.equals(ref1)` return `false`?
In general - yes, if the `equals()` method is implemented incorrectly and does not satisfy the reflexivity property: for any non-null reference `x`, the call `x.equals(x)` must return `true`.

[Back to contents](#java-core)

## Can `equals(Object that)` be implemented by comparing the results of `hashCode()` for `this` and `that`?
Strictly speaking, no, because the `hashCode()` method does not guarantee the uniqueness of the value for each object. For comparing instances of the `Object` class such code is also unacceptable, because the standard `hashCode()` method of the `Object` class does not guarantee unique values for different objects, even when a pseudo-random number generation algorithm is used, due to the limited range of `int` numbers.

[Back to contents](#java-core)

## In `equals()` you must check that the argument is of the same type as the object itself. What is the difference between comparing `getClass()` results and using `instanceof`?
The `instanceof` operator compares an object and a specified type. It can be used to check whether a given object is an instance of some class, or an instance of its child class, or an instance of a class that implements the specified interface.

`this.getClass() == that.getClass()` checks two classes for identity, so for a correct implementation of the `equals()` contract, an exact comparison using the `getClass()` method must be used.

[Back to contents](#java-core)

## Can the `equals()` method of `MyClass` be implemented as `public boolean equals(MyClass that)` that compares `this` with `that` by reference?
It can be implemented, but this method does not override the `equals()` method of the `Object` class; it overloads it.

[Back to contents](#java-core)

## Given the class `Point` with `int x, y` fields, why is a hash code computed as 31 times x plus y preferable to x plus y?
The multiplier makes the value of the hash code depend on the order in which the fields are processed, which ultimately produces a better hash function.

[Back to contents](#java-core)

## Tell about object cloning.
Using the assignment operator does not create a new object, but only copies the reference to the object. Thus, two references point to the same memory area, to the same object. To create a new object with the same state, object cloning is used.

The `Object` class contains the `protected` method `clone()`, which performs a bitwise copy of an object of a derived class. However, the `clone()` method must first be overridden as `public` to make it callable. In the overridden method one should call the base version of the method `super.clone()`, which performs the actual cloning.

To finally make an object cloneable, the class must implement the `Cloneable` interface. The `Cloneable` interface contains no methods and belongs to the marker interfaces; its implementation guarantees that the `clone()` method of the `Object` class will return an exact copy of the object calling it, with the values of all its fields reproduced. Otherwise the method throws a `CloneNotSupportedException`. It should be noted that when using this mechanism the object is created without calling a constructor.

This solution is effective only if the fields of the cloned object are values of primitive types and their wrappers, or immutable object types. If a field of the cloned type is a mutable reference type, then a different approach is required for correct cloning. The reason is that when the copy is created, the original and the copy represent a reference to the same object. In this situation the object of the field itself should also be cloned.

Such cloning is possible only if the type of the class attribute also implements the `Cloneable` interface and overrides the `clone()` method, because otherwise the method call is impossible due to its inaccessibility. It follows that if the class has a superclass, then for the implementation of the cloning mechanism of the current subclass, a correct implementation of such a mechanism must exist in the superclass. In this case one should refrain from using the `final` declaration for fields of object types, because their values cannot be changed when implementing cloning.

In addition to the built-in cloning mechanism in Java, the following can be used to clone an object:

+ __A specialized copy constructor__ - a constructor is described in the class that takes an object of the same class and initializes the fields of the created object with the values of the fields of the passed object.
+ __A factory method__ - a static method that returns an instance of its class.
+ __The serialization mechanism__ - saving an object to a byte stream and restoring it from one.

[Back to contents](#java-core)

## What is the difference between _shallow_ and _deep_ cloning?
__Shallow copying__ copies as little information about the object as possible. By default, cloning in Java is shallow, i.e. the `Object` class does not know the structure of the class it copies. Cloning of this type is performed by the JVM according to the following rules:

+ If the class has only members of primitive types, a completely new copy of the object will be created and a reference to this object will be returned.
+ If the class contains members of reference types in addition to members of primitive types, then the references to the objects of these classes are copied. Consequently, both objects will have the same references.

__Deep copying__ duplicates absolutely all the information of the object:

+ There is no need to copy the primitive data separately;
+ All members of reference type in the original class must support cloning. For each such member, `super.clone()` must be called when overriding the `clone()` method;
+ If some member of the class does not support cloning, then the cloning method must create a new instance of this class and copy each of its members with all attributes into the new object of the class, one by one.

[Back to contents](#java-core)

## Which cloning method is preferable?
The safest, and therefore preferred, way of cloning is using a specialized copy constructor:

+ No inheritance errors (there is no need to worry that subclasses will have new fields that will not be cloned by the `clone()` method);
+ The fields to clone are specified explicitly;
+ The ability to clone even `final` fields.

[Back to contents](#java-core)

## Why is the `clone()` method declared in the `Object` class rather than in the `Cloneable` interface?
The `clone()` method is declared in the `Object` class with the `native` modifier, to provide access to the standard mechanism of shallow copying of objects. At the same time it is declared `protected`, so that this method cannot be called on objects that have not overridden it. The `Cloneable` interface itself is a marker (it contains no method declarations) and is needed only to denote the fact that the given object is ready to be cloned. Calling the overridden `clone()` method on an object that is not `Cloneable` will throw a `CloneNotSupportedException`.

[Back to contents](#java-core)

## Describe the exception hierarchy.
Exceptions are divided into several classes, but all of them have a common ancestor - the `Throwable` class, whose descendants are the `Exception` and `Error` classes.

__Errors__ represent more serious problems which, according to the Java specification, should not be handled in one's own program, since they are related to problems at the JVM level. For example, exceptions of this kind occur when the memory available to the virtual machine has run out.

__Exceptions__ are the result of problems in the program that are in principle solvable, predictable, and whose consequences can be eliminated inside the program. For example, division of an integer by zero.

[Back to contents](#java-core)

## What kinds of exceptions do you know in Java, and how do they differ?
## What are _checked_ and _unchecked exceptions_?
In Java all exceptions are divided into two types:

+ __checked__ exceptions must be handled by a `catch` block or declared in the method header (for example, `throws IOException`). The presence of such a handler or modifier in the method header is checked at compile time;
+ __unchecked__ exceptions include the errors `Error` (for example, `OutOfMemoryError`), which are not recommended to be handled, and run-time exceptions represented by the `RuntimeException` class and its subclasses (for example, `NullPointerException`), which may be left unhandled by a `catch` block and not declared in the method header.

[Back to contents](#java-core)

## Which operator allows you to throw an exception forcibly?
It is the `throw` operator:

```java
throw new Exception();
```

[Back to contents](#java-core)

## What does the `throws` keyword mean?
The `throws` modifier is written in the method header and indicates that the method can potentially throw an exception of the specified type.

[Back to contents](#java-core)

## How do you write your own ("custom") exception?
You need to inherit from the base class of the required type of exceptions (for example, from `Exception` or `RuntimeException`).

```java
class CustomException extends Exception {
    public CustomException() {
        super();
    }

    public CustomException(final String string) {
        super(string + " is invalid");
    }

    public CustomException(final Throwable cause) {
        super(cause);
    }
}
```

[Back to contents](#java-core)

## Which _unchecked exceptions_ exist?
The most common ones: `ArithmeticException`, `ClassCastException`, `ConcurrentModificationException`, `IllegalArgumentException`, `IllegalStateException`, `IndexOutOfBoundsException`, `NoSuchElementException`, `NullPointerException`, `UnsupportedOperationException`.

[Back to contents](#java-core)

## What are the errors of the `Error` class?
Errors of the `Error` class represent the most serious problems at the JVM level. For example, exceptions of this kind occur when the memory available to the virtual machine has run out. Handling such errors is not forbidden, but it is not recommended.

[Back to contents](#java-core)

## What do you know about `OutOfMemoryError`?
`OutOfMemoryError` is thrown when the Java virtual machine cannot create (allocate) an object because of a lack of memory, and the garbage collector cannot free enough of it.

The memory area occupied by a Java process consists of several parts. The type of `OutOfMemoryError` depends on which of them ran out of space:

+ `java.lang.OutOfMemoryError: Java heap space`: there is not enough space in the heap, namely in the memory area where the objects created programmatically by the application are placed. Usually the problem lies in a memory leak. The size is set with the `-Xms` and `-Xmx` parameters.
+ `java.lang.OutOfMemoryError: PermGen space`: (before Java 8) This error occurs when there is not enough space in the _Permanent_ area, whose size is set with the `-XX:PermSize` and `-XX:MaxPermSize` parameters.
+ `java.lang.OutOfMemoryError: GC overhead limit exceeded`: This error can occur when either the first or the second area overflows. It is related to the fact that little memory is left and the garbage collector runs constantly, trying to free a little space. This error can be disabled with the `-XX:-UseGCOverheadLimit` parameter.
+ `java.lang.OutOfMemoryError: unable to create new native thread`: thrown when it is not possible to create new threads.

[Back to contents](#java-core)

## Describe how the _try-catch-finally_ block works.
`try` - this keyword marks the beginning of a block of code that may potentially cause an error.
`catch` - a keyword marking the beginning of a block of code intended to catch and handle exceptions if they occur.
`finally` - a keyword marking the beginning of an additional block of code. This block is placed after the last `catch` block. Control is passed to the `finally` block in any case, whether an exception was thrown or not.

The general form of the construct for handling an exceptional situation looks like this:

```java
try { 
    //code that may potentially lead to an exceptional situation
} 
catch(SomeException e ) { //the class of the specific expected error is specified in parentheses
    //code for handling the exceptional situation
} 
finally {
    //optional block, whose code is executed in any case
}
```

[Back to contents](#java-core)

## What is the _try-with-resources_ mechanism?
This construct, which appeared in Java 7, allows using a _try-catch_ block without worrying about closing the resources used in this segment of code.
Resources are declared in parentheses immediately after `try`, and the compiler itself implicitly creates a `finally` section in which the resources occupied in the block are released. Resources are objects implementing the `java.lang.AutoCloseable` interface.

The general form of the construct:

```java
try(/*resource declarations*/) {
    //...
} catch(Exception ex) {
    //...
} finally {
    //...
}
```

It is worth noting that the `catch` blocks and the explicit `finally` are executed only after the resources have been closed in the implicit `finally`.

[Back to contents](#java-core)

## Is it possible to use a _try-finally_ block (without `catch`)?
Such a construct is valid, but it makes little sense; it is still better to have a `catch` block in which the necessary exception will be handled.

[Back to contents](#java-core)

## Can one `catch` block catch several exceptions at once?
In Java 7 a new language construct became available, which allows catching several exceptions with one `catch` block:

```java
try {  
    //...
} catch(IOException | SQLException ex) {
    //...
}
```

[Back to contents](#java-core)

## Is the `finally` block always executed?
The code in the `finally` block will always be executed, regardless of whether an exception was thrown or not.

[Back to contents](#java-core)

## Are there situations in which the `finally` block will not be executed?
For example, when the JVM "dies" - in such a situation `finally` is unreachable and will not be executed, because a forced system exit from the program occurs:

```java
try { 
    System.exit(0); 
} catch(Exception e) { 
    e.printStackTrace(); 
} finally { }
```

[Back to contents](#java-core)

## Can the _main()_ method throw an exception outward, and if so, where will this exception be handled?
It can, and the exception will be passed to the Java virtual machine (JVM).

[Back to contents](#java-core)

## Suppose there is a method that can throw `IOException` and `FileNotFoundException`. In what order should the `catch` blocks go? How many `catch` blocks will be executed?
The general rule: exceptions must be handled from the "most specific" to the "most general". I.e. you cannot put `catch(Exception ex) {}` in the first block, otherwise all subsequent `catch()` blocks would be unable to handle anything, because any exception would match the `catch(Exception ex)` handler.

Thus, based on the fact that `FileNotFoundException extends IOException`, `FileNotFoundException` must be handled first, and then `IOException`:

```java
void method() {
    try {
        //...
    } catch (FileNotFoundException ex) {
        //...
    } catch (IOException ex) {
        //...
    }
}
```

[Back to contents](#java-core)    

## What are _generics_?
__Generics__ is a technical term denoting a set of language features that allow defining and using generic types and methods. Generic types or methods differ from ordinary ones in that they have typed parameters.

An example of using generic types is the _Java Collection Framework_. For instance, the class `LinkedList<E>` is a typical generic type. It contains the parameter `E`, which represents the type of the elements that will be stored in the collection. Objects of generic types are created by substituting the parameterized types with real data types. Instead of simply using `LinkedList` without saying anything about the type of the element in the list, you are advised to specify the exact type, such as `LinkedList<String>`, `LinkedList<Integer>`, and so on.

[Back to contents](#java-core)

## What are _"internationalization"_ and _"localization"_?
__Internationalization__ is a way of creating applications so that they can be easily adapted for different audiences speaking different languages.

__Localization__ is the adaptation of the application's interface to several languages. Adding a new language may introduce certain difficulties into the localization of the interface.

[Back to contents](#java-core)

# Sources
+ [Quizful](http://www.quizful.net/interview/java/)
+ [JavaStudy.ru](http://javastudy.ru/interview/java-oop2/)
+ [ggenikus.github.io](https://ggenikus.github.io/blog/2014/05/04/gc/)
+ [St. Petersburg JVM testing group](https://blogs.oracle.com/vmrobot/entry/основы_сборки_мусора_в_hotspot)
+ [Object-oriented programming](http://oop-java.blogspot.ru/2006/02/blog-post_21.html)
+ [JavaRush](http://info.javarush.ru/)

[Interview questions](README.md)
