[Interview questions](README.md)

# OOP
+ [What is _OOP_?](#what-is-oop)
+ [Name the main principles of _OOP_.](#name-the-main-principles-of-oop)
+ [What is _"encapsulation"_?](#what-is-encapsulation)
+ [What is _"inheritance"_?](#what-is-inheritance)
+ [What is _"polymorphism"_?](#what-is-polymorphism)
+ [What is _"abstraction"_?](#what-is-abstraction)
+ [What is _"message passing"_?](#what-is-message-passing)
+ [Tell about the basic OOP concepts: _"class"_, _"object"_, _"interface"_.](#tell-about-the-basic-oop-concepts-class-object-interface)
+ [What are the advantages and disadvantages of the object-oriented approach in programming?](#what-are-the-advantages-and-disadvantages-of-the-object-oriented-approach-in-programming)
+ [What do the expressions _"is"_ and _"has"_ mean in terms of OOP principles?](#what-do-the-expressions-is-and-has-mean-in-terms-of-oop-principles)
+ [What is the difference between _composition_ and _aggregation_?](#what-is-the-difference-between-composition-and-aggregation)
+ [What is _static_ and _dynamic binding_?](#what-is-static-and-dynamic-binding)

## What is _OOP_?
__Object-oriented programming (OOP)__ is a programming methodology based on representing a program as a set of objects, each of which is an instance of a certain class, and where the classes form an inheritance hierarchy.

+ object-oriented programming uses objects, rather than algorithms, as its main logical building elements;
+ each object is an instance of a certain class;
+ classes form hierarchies.

A program is considered object-oriented only if all three of these requirements are met. In particular, programming that does not use inheritance is called not object-oriented, but programming with abstract data types.

According to the OOP paradigm, a program consists of objects that exchange messages. Objects can have a state; the only way to change the state of an object is to send it a message, in response to which the object may change its own state.

[Back to contents](#oop)

## Name the main principles of _OOP_.
+ _Encapsulation_ - hiding the implementation.
+ _Inheritance_ - creating a new entity on the basis of an existing one.
+ _Polymorphism_ - the ability of one and the same entity to have different forms.
+ _Abstraction_ - a set of common characteristics.
+ _Message passing_ - a form of communication and interaction between entities.
+ _Reusability_ - everything listed above works toward the reuse of code.

This is the only correct order of the OOP paradigms, since each subsequent one uses the previous ones.

[Back to contents](#oop)

## What is _"encapsulation"_?
__Encapsulation__ is a property of a system that makes it possible to combine data and the methods that work with them in a class, and to hide the implementation details from the user, exposing only what is needed for subsequent use.

The purpose of encapsulation is to get rid of the dependency of the external interface of a class (what other classes can use) on its implementation, so that even the smallest change in the class does not lead to a change in its external behavior.

> Let's imagine for a moment that we are at the end of the nineteenth century, when Henry Ford had not yet invented the assembly line, and the first attempts to build a car met criticism from the authorities, who said these smoking monsters polluted the air and frightened the horses. Let's imagine that to drive the first steam car one had to know how the steam boiler worked, keep throwing coal into it, watch the temperature and the water level. And to turn the wheels one had to use two levers, each of which turned one wheel separately. I think we can agree that driving a car of that time was a very inconvenient and difficult occupation.

> Now let's return to today's miracles of the car industry with automatic transmissions. In fact, essentially nothing has changed. The fuel pump still supplies petrol to the engine, differentials allow the wheels to turn at different angles, the crankshaft converts the reciprocating motion of the pistons into the rotation of the wheels. The progress lies elsewhere. Now all these processes are hidden from the user, and they allow him to turn the steering wheel and press the accelerator without thinking about what is happening at that time with the injector, the throttle valve and the camshaft. It is precisely the hiding of the internal processes of the car that makes it possible to use it effectively even for those who are not professional mechanics with twenty years of experience. In OOP this hiding is called encapsulation.

Example:
```java
public class AbstractPhone {

    private int year;
    private String company;
    public AbstractPhone (int year, String company) {
        this.year = year;
        this.company = company;
    }
    private void openConnection(){
        //findComutator
        //openNewConnection...
    }
    public void call() {
        openConnection();
        System.out.println("Calling the number");
    }

    public void ring() {
        System.out.println("Ding-ding");
    }

}
```
The `private` modifier makes the fields and methods of the class accessible only inside this class. This means that it is impossible to access the private fields from the outside, just as it is impossible to call the private methods.

Hiding access to the method `openConnection` also leaves us free to change the internal implementation of this method, since this method is guaranteed not to be used by other objects and will not break their work.

To work with our object we leave the methods `call` and `ring` open with the `public` modifier. Providing public methods for working with an object is also part of the encapsulation mechanism, because if access to the object is completely closed, it becomes useless.

[Back to contents](#oop)

## What is _"inheritance"_?
__Inheritance__ is a property of a system that makes it possible to describe a new class on the basis of an existing one, partly or fully borrowing its functionality.

The class from which inheritance is performed is called the _ancestor_, _base_ or _parent_ class. The new class is called the _descendant_, _heir_ or _derived_ class.

> Let's imagine for a moment that we are engineers at a car factory. Our task is to develop a modern car. We already have the previous model, which has proven itself excellently over many years of use. Everything would be fine, but times and technologies change, and our modern factory must strive to improve the convenience and comfort of its products and meet modern standards.

> We need to release a whole model line of cars: a sedan, a station wagon and a small hatchback. Obviously, we are not going to design a new car from scratch; taking the previous generation as a basis, we will make a number of design changes. For example, we will add power steering, reduce the gaps between the wings and the hood, and install fog lights. Besides, the body shape will be changed in each model.

> Obviously, all three versions will have most of the properties of the previous model (the good old 1970 engine, the unbreakable chassis that has proven itself excellently on domestic roads, the gearbox, and so on). At the same time, each of the models will implement some new functionality or design feature. In this case we are dealing with inheritance.

Example:
Let's consider an example of creating a smartphone class using inheritance. All cordless phones work on rechargeable batteries that have a certain operating time in hours. Therefore, we add this property to the class of cordless phones:
```java
public abstract class WirelessPhone extends AbstractPhone {

    private int hour;

    public WirelessPhone(int year, int hour) {
        super(year);
        this.hour = hour;
    }
}
```
Cell phones inherit the properties of the cordless phone; we also added an implementation of the methods call and ring to this class:
```java
public class CellPhone extends WirelessPhone {
    public CellPhone(int year, int hour) {
        super(year, hour);
    }

    @Override
    public void call(int outputNumber) {
        System.out.println("Calling the number " + outputNumber);
    }

    @Override
    public void ring(int inputNumber) {
        System.out.println("You have a call from subscriber " + inputNumber);
    }
}
```
And finally, the smartphone class, which, unlike classic cell phones, has a full-fledged operating system. New programs supported by this operating system can be added to the smartphone, thus extending its functionality. The class can be described in code like this:
```java
public class Smartphone extends CellPhone {

    private String operationSystem;

    public Smartphone(int year, int hour, String operationSystem) {
        super(year, hour);
        this.operationSystem = operationSystem;
    }
    
    public void install(String program){
        System.out.println("Installing " + program + " for " + operationSystem);
    }

}
```
As you can see, to describe the Smartphone class we created quite a little new code, but we got a new class with new functionality. Using this OOP principle in Java makes it possible to significantly reduce the amount of code, and therefore to make the programmer's work easier.

[Back to contents](#oop)

## What is _"polymorphism"_?
__Polymorphism__ is a property of a system that makes it possible to use objects with the same interface without information about the type and internal structure of the object.

The advantage of polymorphism is that it helps reduce the complexity of programs, allowing the same interface to be used to define a single set of actions. The choice of a specific action, depending on the situation, is left to the programming language compiler. Hence the key feature of polymorphism: an object of a derived class can be used instead of an object of the base class (descendants can change the parent behavior, even if they are accessed through a reference of the parent type).

> Any driving training would make no sense if a person who learned to drive, say, a VAZ 2106 could not then drive a VAZ 2110 or a BMW X3. On the other hand, it is hard to imagine a person who could normally control a car in which the accelerator pedal is to the left of the brake pedal and the steering wheel is replaced by a joystick.

> The point is that the main controls of a car have the same design and the same principle of operation. The driver knows exactly that to turn left he must turn the steering wheel, regardless of whether there is power steering or not.
If the person needs to drive from work to home, he will sit behind the wheel and perform the same actions, regardless of the type of car he uses. In essence, one can say that all cars have the same interface, and the driver, abstracting from the essence of the car, works precisely with this interface. If the driver is going to drive on a German autobahn, he will probably choose a fast car with a low seating position, but if he has to return from a remote hunting lodge in the Gorny Altai after the rain, most likely he will choose a UAZ with army axles. But regardless of how the movement is implemented and how the car works internally, the interface will remain the same.

A _polymorphic variable_ is a variable that can take values of different types, and a _polymorphic function_ is a function with at least one argument that is a polymorphic variable.
Two kinds of polymorphic functions are distinguished:

+ _ad hoc_: the function behaves differently for arguments of different types (for example, the function `draw()` draws figures of different types differently);
+ _parametric_: the function behaves the same for arguments of different types (for example, the function `add()` puts elements of different types into a container in the same way).

The principle in OOP, when a program can use objects with the same interface without information about the internal structure of the object, is called polymorphism.

Example:

Let's imagine that in our program we need to describe a user who can use any model of phone to call another user. Here is how it can be done:

```java
public class User {
    private String name;

    public User(String name) {
        this.name = name;
    }

    public void callAnotherUser(int number, AbstractPhone phone) {
// This is polymorphism - using the abstract type AbstractPhone phone in the code!
        phone.call(number);
    }
}
```

Now let's describe different phone models. One of the first phone models:
```java
public class ThomasEdisonPhone extends AbstractPhone {

    public ThomasEdisonPhone(int year) {
        super(year);
    }

    @Override
    public void call(int outputNumber) {
        System.out.println("Turn the crank");
        System.out.println("Tell me the subscriber's number, sir");
    }

    @Override
    public void ring(int inputNumber) {
        System.out.println("The phone is ringing");
    }
}
```

An ordinary landline phone:

```java
public class Phone extends AbstractPhone {

    public Phone(int year) {
        super(year);
    }

    @Override
    public void call(int outputNumber) {
        System.out.println("Calling the number " + outputNumber);
    }

    @Override
    public void ring(int inputNumber) {
        System.out.println("The phone is ringing");
    }
}
```

And finally, a cool videophone:

```java
public class VideoPhone extends AbstractPhone {

    public VideoPhone(int year) {
        super(year);
    }

    @Override
    public void call(int outputNumber) {
        System.out.println("Connecting the video channel for subscriber " + outputNumber);
    }

    @Override
    public void ring(int inputNumber) {
        System.out.println("You have an incoming video call..." + inputNumber);
    }
}
```

Let's create the objects in the main() method and test the callAnotherUser method:

```java
AbstractPhone firstPhone = new ThomasEdisonPhone(1879);
AbstractPhone phone = new Phone(1984);
AbstractPhone videoPhone=new VideoPhone(2018);
User user = new User("Andrew");
user.callAnotherUser(224466,firstPhone);
// Turn the crank
// Tell me the subscriber's number, sir
user.callAnotherUser(224466,phone);
// Calling the number 224466
user.callAnotherUser(224466,videoPhone);
// Connecting the video channel for subscriber 224466
```

Using a call of the same method of the user object, we got different results. The choice of the specific implementation of the call method inside the callAnotherUser method was made dynamically, based on the specific type of the object calling it, during program execution. This is the main advantage of polymorphism - choosing the implementation during program execution.

In the examples of phone classes given above, we used method overriding - a technique in which the implementation of a method defined in the base class is changed without changing the method signature. In essence, this is a replacement of the method, and it is the new method defined in the subclass that is called during program execution.

Usually, when overriding a method, the `@Override` annotation is used, which tells the compiler to check the signatures of the overridden and overriding methods.

[Back to contents](#oop)

## What is _"abstraction"_?
_Abstracting_ is a way of singling out a set of common characteristics of an object, excluding private and insignificant ones from consideration. Accordingly, __abstraction__ is the set of all such characteristics.

> Imagine that a driver is driving a car along a busy stretch of road. Clearly, at that moment he will not think about the chemical composition of the car's paint, the peculiarities of how the gears interact in the gearbox, or the influence of the body shape on the speed (unless the car is stuck in a dead traffic jam and the driver has absolutely nothing else to do). However, the steering wheel, the pedals and the turn signal he will use regularly.

Example:
```java
// Abstract class
abstract class Animal {
    // Abstract method (does not have a body)
    public abstract void animalSound();

    // Regular method
    public void sleep() {
        System.out.println("Zzz");
    }
}

// Subclass (inherit from Animal)
class Pig extends Animal {
    public void animalSound() {
        // The body of animalSound() is provided here
        System.out.println("The pig says: wee wee");
    }
}

class MyMainClass {
    public static void main(String[] args) {
        Pig myPig = new Pig(); // Create a Pig object
        myPig.animalSound();
        myPig.sleep();
    }
}
```

[Back to contents](#oop)

## What is _"message passing"_?
Objects interact by sending and receiving messages. A message is a request to perform an action, supplemented by a set of arguments that may be needed to perform the action. In OOP, sending a message (calling a method) is the only way to transfer control to an object. If an object must "respond" to this message, it must have a method corresponding to the message. Also, objects, using their methods, can themselves send messages to other objects. Message passing is implemented with dynamic calls, which leads to extremely late binding (extreme late binding).

> Suppose we need to create a physical model describing colliding balls of different sizes. The traditional approach to solving this problem is roughly as follows: a set of data describing each ball is defined (for example, its coordinates, mass and acceleration); each ball is assigned a unique identifier (for example, an array is organized whose index value corresponds to the number of the ball), which allows distinguishing each of the balls from all the others. Finally, a subroutine is written, say, called `bounce`; this procedure must, based on the number of the ball and its initial parameters, change the data describing the ball accordingly. In contrast to the traditional approach, the object-oriented version of the program models each of the balls by means of an object. The object corresponding to a specific ball contains not only its parameters, but also all the code describing the behavior of the ball during various interactions. Thus, each ball will have its own method `bounce()`. Instead of calling the subroutine `bounce` with an argument specifying, say, ball No. 3, it will be necessary to send the object "ball No. 3" a message instructing it to perform a collision.

[Back to contents](#oop)

## Tell about the basic OOP concepts: _"class"_, _"object"_, _"interface"_.
__Class__ is a way of describing an entity that defines the state and the behavior that depends on this state, as well as the rules for interacting with this entity (a contract).

From the programming point of view, a class can be regarded as a set of data (fields, attributes, class members) and functions for working with them (methods).

From the point of view of the program structure, a class is a complex data type.

__Object (instance)__ is an individual representative of a class, with a specific state and behavior fully defined by the class. Each object has specific attribute values and methods that work with these values based on the rules defined in the class.

__Interface__ is the set of methods of a class that are available for use. The interface of a class is the set of all its public methods together with the set of public attributes. In essence, an interface specifies the class, clearly defining all the possible actions on it.

[Back to contents](#oop)

## What are the advantages and disadvantages of the object-oriented approach in programming?
Advantages:

+ The object model is quite natural, because it is primarily oriented toward human perception of the world, not toward computer implementation.
+ Classes allow construction from useful components that have simple tools, which makes it possible to abstract from implementation details.
+ Data and the operations on them form a certain entity, and they are not scattered throughout the program, as often happens in procedural programming, but are described together. The localization of code and data improves clarity and ease of maintaining the software.
+ Encapsulation makes it possible to bring in the property of modularity, which makes it easier to divide the execution of a task among several performers and to update individual components.
+ The ability to create extensible systems.
+ The use of polymorphism is useful when:
    + Processing heterogeneous data structures. Programs can work without distinguishing the kind of objects, which significantly simplifies the code. New kinds can be added at any time.
    + Changing behavior at run time. During execution, one object can be replaced by another, which makes it easy, without changing the code, to adapt the algorithm depending on which object is used.
    + Implementing work with descendants. Algorithms can be generalized so far that they can already work with more than one kind of object.
    + Describing the parts of the domain that do not depend on the application as a set of universal classes, or a framework, which will later be extended by adding parts specific to a particular application.
+ Code reuse:
    + Development time is reduced, and it can be given to other tasks.
    + Reusable components usually contain far fewer errors than newly developed ones, because they have already been tested many times.
    + When a component is used by several clients at once, improvements to its code have a positive effect on all the programs that work with it.
    + If a program relies on standard components, its structure and user interface become more unified, which makes it easier to understand and simpler to use.

Disadvantages:

+ In complex class hierarchies, fields and methods are usually inherited from different levels. And it is not always easy to determine which fields and methods actually belong to a given class.
+ The code for handling a message is sometimes "smeared" across many methods (in other words, handling a message requires not one but many methods, which may be described in different classes).
+ Documenting classes is a harder task than it was in the case of procedures and modules. Since any method can be overridden, the documentation must say not only what the given method does, but also in what context it is called.
+ Inefficiency and wasteful memory allocation at run time (because of the overhead of dynamic binding and run-time type checks).
+ Excessive universality. There are often more methods than the current program really needs. And since the extra methods cannot be removed, they become dead weight.

[Back to contents](#oop)

## What do the expressions _"is"_ and _"has"_ mean in terms of OOP principles?
__"is"__ implies inheritance.
__"has"__ implies association (aggregation or composition).

[Back to contents](#oop)

## What is the difference between _composition_ and _aggregation_?
An association denotes a relationship between objects. Composition and aggregation are special cases of the whole-part association.

_Composition_ - the nested object cannot exist without its owner (the owner creates and destroys it):

```java
class Engine {
    private final int horsepower;
    
    Engine(int horsepower) {
      this.horsepower = horsepower;
    }
}

class Car {
    private final Engine engine; // Engine lives and dies together with Car
    
    Car(int horsepower) {
        this.engine = new Engine(horsepower); // Car creates the Engine itself
    }
}
```

_Aggregation_ - the nested object exists independently and is passed in from outside:

```java
class Driver {
    private final String name;
    
    Driver(String name) {
      this.name = name;
    }
}

class Car {
    private Driver driver; // Driver can exist without Car
    
    Car(Driver driver) {
        this.driver = driver; // Car receives the Driver from outside
    }
}
```

In short: if `new` is called inside the class, it is composition; if the object comes from outside, it is aggregation.

It is preferable to use aggregation and inject dependencies through the constructor. This automatically makes the code testable and follows the Dependency Inversion principle from SOLID. Composition should be used when there is a clear reason to "hide" the creation of an object inside the class.

[Back to contents](#oop)

## What is _static_ and _dynamic binding_?

_Binding_ is the matching of the called method with the specific implementation (the memory area) that will be executed.

_Early binding (static/compile-time)_ - binding happens at the compilation stage. The compiler can determine exactly which method to call from the type of the variable, that is, from the type of the reference to the object. It is used in the following cases:

- calling a `static`, `private` or `final` method
- calling an overloaded method
- accessing a field of an object

```java
class Animal {
    static void staticMethod() { System.out.println("Animal static"); }
    private void privateMethod() { System.out.println("Animal private"); }
    final void finalMethod() { System.out.println("Animal final"); }
    void say(int a) { System.out.println("Animal says " + a); }
    void say(String s) { System.out.println("Animal says " + s); }
}

class Dog extends Animal {
    static void staticMethod() { System.out.println("Dog static"); }
}

Animal a = new Dog();
a.staticMethod(); // "Animal static"
a.say("hello"); // "Animal says hello" - compiler chose the implementation
```

_Late binding (dynamic/runtime)_ - binding happens during program execution, based on the type of the object rather than the type of the reference. This kind of binding is used when calling overridden methods. Late binding provides polymorphism.

```java
class Animal {
    void sound() { System.out.println("Some sound"); }
}

class Dog extends Animal {
    @Override
    void sound() { System.out.println("Woof"); }
}

Animal a = new Dog();
a.sound(); // "Woof"
```

Methods are called with late binding through a vtable (virtual method table). The _vtable_ is a table of pointers to method implementations, which the JVM creates for each class at compilation time. The access happens by index into the table of the class of the object on which the method was called.

Important: the vtable is not part of the JVM specification; it is a concrete implementation of dynamic dispatch used in most JVMs.

[Back to contents](#oop)

# Sources
+ [DevColibri](https://devcolibri.com/%d1%87%d1%82%d0%be-%d1%82%d0%b0%d0%ba%d0%be%d0%b5-%d0%be%d0%be%d0%bf-%d0%b8-%d1%81-%d1%87%d0%b5%d0%bc-%d0%b5%d0%b3%d0%be-%d0%b5%d0%b4%d1%8f%d1%82/)
+ [Habrahabr](https://habrahabr.ru/post/87119/)
+ [Wikipedia](https://ru.wikipedia.org/wiki/Объектно-ориентированное_программирование)

[Interview questions](README.md)
