[Interview questions](README.md)

# UML
+ [What is _UML_?](#what-is-uml)
+ [What are _"diagram"_, _"notation"_ and _"metamodel"_ in UML?](#what-are-diagram-notation-and-metamodel-in-uml)
+ [What types of diagrams exist?](#what-types-of-diagrams-exist)
+ [What types of relationships exist in a structural class diagram?](#what-types-of-relationships-exist-in-a-structural-class-diagram)

## What is _UML_?
__UML__ is a unified graphical modeling language for describing, visualizing, designing and documenting object-oriented systems. UML is meant to support the modeling process based on the object-oriented approach, to organize the relationship between conceptual and software notions, and to reflect the problems of scaling complex systems.

A distinctive feature of UML is that the vocabulary of this language is formed by graphical elements. Each graphical symbol has a specific semantics, so a model created by one person can be unambiguously understood by another person or by a software tool that interprets UML. It follows, in particular, that a system model presented in UML can be automatically translated into an object-oriented programming language: with a good visual modeling tool that supports UML, once the model is built, we also get a code skeleton corresponding to this model.

[Back to contents](#uml)

## What are _"diagram"_, _"notation"_ and _"metamodel"_ in UML?
__Diagram__ is a graphical representation of a set of model elements in the form of a connected graph, whose vertices and edges (arcs) are given a specific semantics.

__Notation__ is a set of symbols and the rules for applying them, used to represent concepts and the relationships between them.
The notation of a diagram defines the way of representing associations and multiplicities. These concepts must be precisely defined.

__Metamodel__ is a diagram that defines the notation.
A metamodel helps to understand what a well-organized, i.e. syntactically correct, model is.

[Back to contents](#uml)

## What types of diagrams exist?
## Structural diagrams:
__Class diagram__ describes the structure of a system, showing the classes of the system, their attributes, methods and the dependencies between classes.

__Object diagram__ shows a complete or partial snapshot of the modeled system at a given moment in time. The diagram shows the instances of classes (objects) of the system, with their current attribute values and the links between objects.

__Component diagram__ shows the breakdown of a software system into structural components and the connections (dependencies) between components.

+ __Deployment diagram__ is used to model the running nodes and the artifacts deployed on them.

+ __Package diagram__ is used to organize elements into groups by some criterion, in order to simplify the structure and make the system model easier to work with.

+ __Profile diagram__ operates at the metamodel level and shows the stereotype of a class or package.

+ __Composite structure diagram__ shows the internal structure of a class and, where possible, the interaction of the elements (parts) of its internal structure.

    + __Collaboration diagram__ shows the roles and the interaction of classes within a collaboration.

## Behavioral diagrams:
__Activity diagram__ shows the decomposition of some activity into its component parts. An activity is understood as a specification of executable behavior in the form of coordinated sequential and parallel execution of subordinate elements - nested activities and individual actions connected by flows that go from the outputs of one node to the inputs of another. Activity diagrams are used to model business processes, technological processes, and sequential and parallel computations.

__State machine diagram__ represents a finite state machine with simple states, transitions and composite states. A state machine is a specification of the sequence of states through which an object or an interaction passes in response to events of its life, as well as the object's reactions to these events. A state machine is attached to an element (a class, a collaboration or a method) and serves to define the behavior of its instances.

__Use case diagram__ shows the relationships between actors and use cases. Its main task is to serve as a single tool that allows the customer, the end user and the developer to discuss the functionality and behavior of the system together.

__Interaction diagrams__:

+ __Communication diagram__ depicts the interaction between parts of a composite structure or roles of a collaboration; the relationships between elements (objects) are shown explicitly, and time is not used as a separate dimension (sequence numbers of calls are used instead).

+ __Sequence diagram__ shows the interaction of objects, ordered by the time at which they occur.

+ __Interaction overview diagram__ is a variant of the activity diagram that includes fragments of sequence diagrams and control flow constructs.

+ __Timing diagram__ is an alternative representation of the sequence diagram that explicitly shows changes of state on a lifeline against a given time scale. It can be useful in real-time applications.

[Back to contents](#uml)

## What types of relationships exist in a structural class diagram?
## Relationships between classes
__Generalization__ shows that one of two related classes (the subtype) is a specialized form of the other (the supertype), which is called the generalization of the first. In practice this means that any instance of the subtype is also an instance of the supertype. Generalization is also known as _inheritance_, the _"is a" relationship_, or the _"is-a" relation_.

> "Stool" is a subtype of "Furniture".

__Implementation__ is a relationship between two model elements, in which one element (the client) implements the behavior specified by another (the supplier). The supplier is usually an abstract class or an interface class.

> "Bed" implements the behavior of "Sleeping furniture".

## Relationships between objects of classes
__Dependency__ denotes a relationship between classes such that a change in the specification of the supplier class may affect the work of the dependent class, but not the other way around.

> "Class schedule" depends on "List of subjects". When the list of subjects changes, the class schedule will have to change. However, changing the class schedule does not affect the list of subjects in any way.

__Association__ shows that objects of one entity (class) are linked to objects of another entity in such a way that one can move from the objects of one class to the other. It is a general case of composition and aggregation.

> "Student" and "University" have an association, because a student can study at a university, and this association can be named "studies at".

__Aggregation__ is a kind of association in a relationship between a whole and its parts. As a type of association, aggregation can be named. One aggregation relationship cannot include more than two classes (the container and the content). Aggregation occurs when one class is a collection or container of other classes. By default, aggregation means aggregation by reference, that is, when the lifetime of the contained classes does not depend on the lifetime of the class that contains them. If the container is destroyed, its contents are not.

> "Student" is not an integral part of "Group", but at the same time a group consists of students, so aggregation should be used.

__Composition__ is a stricter variant of aggregation. It is also known as aggregation by value. Composition has a strict dependency of the lifetimes of the instances of the container class and the instances of the contained classes. If the container is destroyed, all of its contents are destroyed as well.

> "Faculty" is a part of "University", and a faculty cannot exist without a university, therefore composition is appropriate here.

## General relationships
__Dependency__ is a weak form of the "use" relationship, in which a change in the specification of one entails a change in the other, but not necessarily the reverse. It arises when an object appears, for example, as a parameter or a local variable. There are several named variants. A dependency can exist between instances, classes, or an instance and a class.

__Refinement of relationships__ is related to the level of detail. One package refines another if it contains the same elements, but in a more detailed representation.

__Multiplicity/cardinality of a relationship__ means the number of links between each instance of the class (object) at the start of the line and instances of the class at its end. The following typical cases are distinguished:

| notation | explanation | example |
|:----------:|:--------------------------:|:---------------------------------------------:|
| 0..1 | Zero or one instance | a cat has or does not have an owner |
| 1 | Exactly one instance | a cat has one mother |
| 0..* or * | Zero or more instances | a cat may have kittens, or may not |
|  1..* | One or more instances | a cat has at least one place where it sleeps |

[Back to contents](#uml)

# Sources
+ [Wikipedia](https://ru.wikipedia.org/wiki/UML)
+ [Informicus](http://www.informicus.ru/)

[Interview questions](README.md)
