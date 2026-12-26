[Interview questions](README.md)

# Design Patterns
+ [What is a _"design pattern"_?](#what-is-a-design-pattern)
+ [Name the main characteristics of patterns.](#name-the-main-characteristics-of-patterns)
+ [Types of design patterns.](#types-of-design-patterns)
+ [Give examples of the main design patterns.](#give-examples-of-the-main-design-patterns)
+ [Give examples of creational design patterns.](#give-examples-of-creational-design-patterns)
+ [Give examples of structural design patterns.](#give-examples-of-structural-design-patterns)
+ [Give examples of behavioral design patterns.](#give-examples-of-behavioral-design-patterns)
+ [What is an _"anti-pattern"_? What anti-patterns do you know?](#what-is-an-anti-pattern-what-anti-patterns-do-you-know)
+ [What is _Dependency Injection_?](#what-is-dependency-injection)

## What is a _"design pattern"_?
__A design pattern__ is a proven, ready-to-use solution. It is not a class or a library that can be attached to a project; it is something bigger. It does not depend on the programming language, it is not a finished sample that can be directly converted into code, and it can be implemented in different ways in different programming languages.

Advantages of using patterns:
+ reducing development complexity thanks to ready-made abstractions for solving a whole class of problems.
+ making communication between developers easier, by allowing them to refer to well-known patterns.
+ unifying the details of solutions: modules and elements of the project.
+ having found a good solution, the ability to use it again and again.
+ helping to choose the most suitable design option.

Disadvantages:
+ blindly following some chosen pattern can make the program more complicated.
+ the desire to try some pattern in practice without any particular reason.

[Back to contents](#design-patterns)

## Name the main characteristics of patterns.
+ __Name__ - all patterns have a unique name that serves to identify them;
+ __Purpose__ - the purpose of the given pattern;
+ __Problem__ - the problem that the pattern allows to solve;
+ __Solution__ - the approach proposed by the pattern for solving the problem in the context where this pattern was found;
+ __Participants__ - the entities that take part in solving the problem;
+ __Consequences__ - the results of using the pattern, as a result of the actions performed in the pattern;
+ __Implementation__ - a possible way of implementing the pattern.

[Back to contents](#design-patterns)

## Types of design patterns.
+ Fundamental - the basic building blocks of other patterns. Most other patterns use these patterns in one form or another.
+ Creational patterns - design patterns that abstract the process of creating an instance. They make the system independent of the way objects are created, composed and represented. A class-creating pattern uses inheritance to change the created object, while an object-creating pattern delegates the creation of objects to another object.
+ Structural patterns describe various complex structures that change the interface or the implementation of already existing objects, making development easier and the program more optimal.
+ Behavioral patterns describe the interaction between objects, thereby increasing its flexibility.

[Back to contents](#design-patterns)

## Give examples of the main design patterns.
+ __Delegation pattern__ - an entity outwardly exposes some behavior, but in reality passes the responsibility for performing this behavior to an associated object.
+ __Functional design__ - guarantees that each entity has only one responsibility and performs it with minimal side effects on others.
+ __Immutable interface__ - creating an immutable object.
+ __Interface__ - a general method of structuring entities that makes them easier to understand.
+ __Marker interface__ - the presence or absence of the implementation of a marker interface is used as an attribute (as a mark of an object entity). In modern programming languages, attributes or annotations are used instead.
+ __Property container__ - allows adding additional properties of an entity to a container inside it, instead of extending the entity with new properties.
+ __Event channel__ - creates a centralized channel for events. It uses a representative entity for subscribing and a representative entity for publishing an event to the channel. The representative exists separately from the real publisher or subscriber. A subscriber can receive published events from more than one entity, even if it is registered on only one channel.

[Back to contents](#design-patterns)

## Give examples of creational design patterns.
+ __Abstract factory__ - a class that is an interface for creating other classes.
+ __Builder__ - a class that is an interface for creating a complex object.
+ __Factory method__ - delegates the creation of objects to the subclasses of the parent class. This makes it possible to use not specific classes in the program code, but to manipulate abstract objects at a higher level.
+ __Prototype__ - defines an interface for creating an object by cloning another object instead of creating it through a constructor.
+ __Singleton__ - a class that can have only one instance.

[Back to contents](#design-patterns)

## Give examples of structural design patterns.
+ __Adapter__ - an object that enables the interaction of two other objects, one of which uses an interface that is incompatible with the interface provided by the other.
+ __Bridge__ - a structure that allows the abstraction interface and the implementation interface of a class to be changed independently.
+ __Composite__ - an object that combines objects similar to itself.
+ __Decorator__ - a class that extends the functionality of another class without using inheritance.
+ __Facade__ - an object that abstracts the work with several classes, combining them into a single whole.
+ __Flyweight__ - an object that appears as a unique instance in different places of the program, but in fact is not one.
+ __Proxy__ - an object that is an intermediary between two other objects, and that implements/restricts access to the object that is accessed through it.

[Back to contents](#design-patterns)

## Give examples of behavioral design patterns.
+ __Chain of responsibility__ - designed to organize levels of responsibility in the system.
+ __Command__ - represents an action. The command object encapsulates the action itself and its parameters.
+ __Interpreter__ - solves a frequently occurring, but changeable, problem.
+ __Iterator__ - an object that allows sequential access to the elements of an aggregate object without exposing the details of each of the objects included in the aggregation.
+ __Mediator__ - provides the interaction of many objects, creating loose coupling and freeing the objects from the need to refer to each other explicitly.
+ __Memento__ - allows capturing and saving the internal state of an object without violating encapsulation, so that it can later be restored to that state.
+ __Observer__ - defines a one-to-many dependency between objects, so that when the state of one object changes, all objects that depend on it are notified of this event.
+ __State__ - used in cases when, during program execution, an object must change its behavior depending on its state.
+ __Strategy__ - designed to define a family of algorithms, encapsulate each of them, and make them interchangeable.
+ __Template method__ - defines the skeleton of an algorithm and allows subclasses to override some steps of the algorithm without changing its overall structure.
+ __Visitor__ - describes an operation that is performed on objects of other classes. When the Visitor class changes, there is no need to change the classes it serves.

[Back to contents](#design-patterns)

## What is an _"anti-pattern"_? What anti-patterns do you know?
__Anti-pattern__ is a common approach to solving a class of frequently occurring problems that is ineffective, risky or unproductive.

__Poltergeists__ are classes with a limited responsibility and role in the system, whose only purpose is to pass information to other classes. Their effective life cycle is short. Poltergeists break the harmony of the software architecture by creating redundant (superfluous) abstractions; they are overly tangled, hard to understand and difficult to maintain. Usually such classes are conceived as controller classes that exist only to call the methods of other classes, often in a predefined sequence.

Signs of the appearance and consequences of the anti-pattern:
+ Redundant inter-class connections.
+ Temporary associations.
+ Classes without state (containing only methods and constants).
+ Temporary objects and classes (with a short lifetime).
+ Classes with a single method, which is intended only to create or call other classes through a temporary association.
+ Classes with "control"-style method names, such as startProcess.

Typical causes:
+ Lack of object-oriented architecture (the architect does not understand the object-oriented paradigm).
+ Wrong choice of the way to solve the problem.
+ Assumptions about the application architecture made at the stage of requirements analysis (before object-oriented analysis) can also lead to problems like this anti-pattern.

__Introduced complexity__: unnecessary complexity of the design. Instead of one simple class, a whole hierarchy of interfaces and classes is built. A typical example is "Interface - Abstract class - The only class implementing the interface on the basis of the abstract one".

__Abstraction inversion__: hiding part of the functionality from external use, in the hope that nobody will use it.

__Ambiguous viewpoint__: presenting a model without specifying its point of view.

__Big ball of mud__: a system with an unrecognizable structure.

__God object__: concentration of too many functions in one part of the system (class).

__Input kludge__: negligence in specifying and implementing support for possible incorrect input.

__Interface bloat__: developing an interface that is very powerful and very complicated to implement.

__Magic pushbutton__: implementing the results of user actions in an unsuitable (insufficiently abstract) interface. For example, writing application logic in button-click handlers.

__Re-coupling__: the process of introducing an unnecessary dependency.

__Stovepipe system__: a rarely maintained assembly of loosely connected components.

__Race hazard__: failure to foresee the possibility that events occur in an order different from the expected one.

__Mutilation__: excessive "sharpening" of an object for a very narrow task, so that it is not able to work with any other, even very similar, tasks.

__Save or die__: saving changes only when the application terminates.

[Back to contents](#design-patterns)

## What is _Dependency Injection_?
__Dependency Injection__ is a set of software design patterns and principles that make it possible to write loosely coupled code. In full accordance with the single responsibility principle, an object delegates the task of building the dependencies it needs to an external, general-purpose mechanism designed specifically for this.

[Back to contents](#design-patterns)

# Sources
+ [Wikipedia](https://ru.wikipedia.org/wiki/Шаблон_проектирования)
+ [Javenue](http://www.javenue.info/post/56)

[Interview questions](README.md)
