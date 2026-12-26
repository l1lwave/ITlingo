[Interview questions](README.md)

# Java Persistence API (JPA) (part 1)

+ [What is JPA?](#what-is-jpa)
+ [What does JPA consist of?](#what-does-jpa-consist-of)
+ [How does JPA differ from Hibernate?](#how-does-jpa-differ-from-hibernate)
+ [How does JPA differ from JDO?](#how-does-jpa-differ-from-jdo)
+ [Can JPA be used with NoSQL databases?](#can-jpa-be-used-with-nosql-databases)
+ [What is JPQL (Java Persistence Query Language) and how does it differ from SQL?](#what-is-jpql-java-persistence-query-language-and-how-does-it-differ-from-sql)
+ [What does polymorphism mean in JPQL (Java Persistence Query Language) queries and how can it be "turned off"?](#what-does-polymorphism-mean-in-jpql-java-persistence-query-language-queries-and-how-can-it-be-turned-off)
+ [What is the Criteria API and what is it used for?](#what-is-the-criteria-api-and-what-is-it-used-for)
+ [What is an Entity?](#what-is-an-entity)
+ [Can a non-Entity class inherit from an Entity class?](#can-a-non-entity-class-inherit-from-an-entity-class)
+ [Can an Entity class inherit from other Entity classes?](#can-an-entity-class-inherit-from-other-entity-classes)
+ [Can an Entity be an abstract class?](#can-an-entity-be-an-abstract-class)
+ [Can an Entity class inherit from non-entity classes?](#can-an-entity-class-inherit-from-non-entity-classes)
+ [What requirements does JPA place on Entity classes? List at least six.](#what-requirements-does-jpa-place-on-entity-classes-list-at-least-six)
+ [What is an attribute of an Entity class in JPA terminology?](#what-is-an-attribute-of-an-entity-class-in-jpa-terminology)
+ [What two kinds of elements do Entity classes have? In other words, name the two types of access to the elements of Entity classes.](#what-two-kinds-of-elements-do-entity-classes-have-in-other-words-name-the-two-types-of-access-to-the-elements-of-entity-classes)
+ [What data types are allowed in the attributes of an Entity class (fields or properties)?](#what-data-types-are-allowed-in-the-attributes-of-an-entity-class-fields-or-properties)
+ [What data types can be used in the attributes that make up the primary key of an Entity class (composite or simple), so that the resulting primary key can be used with any database? What about generated primary keys?](#what-data-types-can-be-used-in-the-attributes-that-make-up-the-primary-key-of-an-entity-class-composite-or-simple-so-that-the-resulting-primary-key-can-be-used-with-any-database-what-about-generated-primary-keys)
+ [What is an Embeddable class?](#what-is-an-embeddable-class)
+ [Can an Embeddable class contain another Embeddable class?](#can-an-embeddable-class-contain-another-embeddable-class)
+ [Can an Embeddable class contain relationships with other Entities or collections of Entities? If so, are there any restrictions on such relationships?](#can-an-embeddable-class-contain-relationships-with-other-entities-or-collections-of-entities-if-so-are-there-any-restrictions-on-such-relationships)
+ [What requirements does JPA set for Embeddable classes?](#what-requirements-does-jpa-set-for-embeddable-classes)
+ [What types of relationships between Entities do you know? (List eight types, or name four types of relationships, each of which can be further divided into two kinds.)](#what-types-of-relationships-between-entities-do-you-know-list-eight-types-or-name-four-types-of-relationships-each-of-which-can-be-further-divided-into-two-kinds)
+ [What is a Mapped Superclass?](#what-is-a-mapped-superclass)
+ [What two fetch strategies in JPA do you know?](#what-two-fetch-strategies-in-jpa-do-you-know)
+ [What three inheritance mapping strategies are described in JPA?](#what-three-inheritance-mapping-strategies-are-described-in-jpa)

## What is JPA?

JPA is a technology that provides object-relational mapping of simple JAVA objects and offers an API for saving, retrieving and managing such objects.

JPA is a specification (a document approved as a standard that describes all aspects of the technology), part of the EJB3 specification.

JPA itself cannot save or manage objects; JPA only defines the rules of the game: how things will work. JPA also defines the interfaces that providers must implement. In addition, JPA defines the rules for how mapping metadata must be described and how providers must work. Next, each provider, implementing JPA, defines how objects are retrieved, saved and managed. Each provider's implementation is different.

+ JPA implementations:
+ Hibernate
+ Oracle TopLink
+ Apache OpenJPA

[Back to contents](#java-persistence-api-jpa-part-1)

## What does JPA consist of?

JPA consists of three main parts:

API - interfaces in the javax.persistence package. A set of interfaces that make it possible to organize interaction with an ORM provider.

JPQL - an object query language. It is very similar to SQL, but queries are executed against objects.

Metadata - annotations on objects. A set of annotations with which we describe the mapping metadata. Then JPA knows which object must be saved into which table. Metadata can be described in two ways: with an XML file or with annotations.

[Back to contents](#java-persistence-api-jpa-part-1)

## How does JPA differ from Hibernate?

Hibernate is one of the most popular open-source implementations of the latest version of the specification (JPA 2.1). That is, JPA only describes the rules and the API, while Hibernate implements these descriptions. However, Hibernate (like many other JPA implementations) has additional capabilities not described in JPA (and not portable to other JPA implementations).

[Back to contents](#java-persistence-api-jpa-part-1)

## How does JPA differ from JDO?

JPA (Java Persistence API) and Java Data Objects (JDO) are two specifications for storing Java objects in databases. While JPA focuses only on relational databases, JDO is a more general specification that describes ORM for any possible databases and storages. The "developers" of the specifications also differ: JPA is developed as a JSR, while JDO was originally developed as a JSR and is now developed as an Apache JDO project.

[Back to contents](#java-persistence-api-jpa-part-1)

## Can JPA be used with NoSQL databases?

The JPA specification only covers mapping Java objects to tables of relational databases, but there are a number of implementations of this standard for NoSQL databases: Kundera, DataNucleus, ObjectDB and several others. Of course, not all features of the specification that are specific to relational databases are fully carried over to NoSQL databases.

[Back to contents](#java-persistence-api-jpa-part-1)

## What is JPQL (Java Persistence Query Language) and how does it differ from SQL?

JPQL (Java Persistence Query Language) is a query language that is practically the same as SQL, but instead of database table names and columns it uses the names of Entity classes and their attributes. The parameters of queries also use the data types of Entity attributes, not database fields. Unlike SQL, JPQL has automatic polymorphism. JPQL also uses functions that do not exist in SQL, such as KEY (the key of a Map), VALUE (the value of a Map), TREAT (for casting a superclass to its subclass object, downcasting), ENTRY, and so on.

[Back to contents](#java-persistence-api-jpa-part-1)

## What does polymorphism mean in JPQL (Java Persistence Query Language) queries and how can it be "turned off"?

Unlike SQL, JPQL queries have automatic polymorphism: each query to an Entity returns not only objects of this Entity, but also objects of all its subclasses, regardless of the inheritance strategy (for example, the query select * from Animal will return not only Animal objects, but also objects of the Cat and Dog classes that inherit from Animal). To exclude this behavior, the TYPE function is used in the where condition (for example, select * from Animal a where TYPE(a) IN (Animal, Cat) will no longer return Dog objects).

[Back to contents](#java-persistence-api-jpa-part-1)

## What is the Criteria API and what is it used for?

The Criteria API is also a query language, analogous to JPQL (Java Persistence Query Language), but its queries are based on methods and objects, that is, queries look like this:

[Back to contents](#java-persistence-api-jpa-part-1)

## What is an Entity?

An Entity is a lightweight persistent domain object (persistent domain object). The main programming entity is the entity class, which may also use additional classes that serve as auxiliary classes or for storing the state of the entity.

[Back to contents](#java-persistence-api-jpa-part-1)

## Can a non-Entity class inherit from an Entity class?

It can.

[Back to contents](#java-persistence-api-jpa-part-1)

## Can an Entity class inherit from other Entity classes?

It can.

[Back to contents](#java-persistence-api-jpa-part-1)

## Can an Entity be an abstract class?

It can; in this case it keeps all the properties of an Entity, except that it cannot be instantiated directly.

[Back to contents](#java-persistence-api-jpa-part-1)

## Can an Entity class inherit from non-entity classes?

It can.

[Back to contents](#java-persistence-api-jpa-part-1)

## What requirements does JPA place on Entity classes? List at least six.

1. An Entity class must be marked with the Entity annotation or described in the JPA XML configuration file.

2. An Entity class must have a public or protected constructor without arguments (it may also have constructors with arguments).

3. An Entity class must be a top-level class.

4. An Entity class cannot be an enum or an interface.

5. An Entity class cannot be a final class.

6. An Entity class cannot contain final fields or methods if they take part in the mapping (persistent final methods or persistent final instance variables).

7. If an object of an Entity class is passed by value as a separate object (a detached object), for example through a remote interface, it must also implement the Serializable interface.

8. The fields of an Entity class must be directly accessible only to the methods of the Entity class itself and must not be directly accessible to other classes that use this Entity. Such classes must access it only through methods (getter/setter methods or other business logic methods in the Entity class).

9. An Entity class must have a primary key, that is, an attribute or a group of attributes that uniquely identify the record of this Entity class in the database.

[Back to contents](#java-persistence-api-jpa-part-1)

## What is an attribute of an Entity class in JPA terminology?

JPA specifies that it can work both with class properties designed in the JavaBeans style, and with fields, that is, the instance variables of the class. Both kinds of elements of an Entity class are called attributes of the Entity class.

[Back to contents](#java-persistence-api-jpa-part-1)

## What two kinds of elements do Entity classes have? In other words, name the two types of access to the elements of Entity classes.

JPA specifies that it can work both with class properties designed in the JavaBeans style, and with fields, that is, the instance variables of the class. Accordingly, the type of access will be either property access or field access.

[Back to contents](#java-persistence-api-jpa-part-1)

## What data types are allowed in the attributes of an Entity class (fields or properties)?

Allowed types of attributes of Entity classes:

primitive types and their Java wrappers,

strings,

any serializable Java types (implementing the Serializable interface),

enums;

entity types;

embeddable classes

and collections of types 1-6

[Back to contents](#java-persistence-api-jpa-part-1)

## What data types can be used in the attributes that make up the primary key of an Entity class (composite or simple), so that the resulting primary key can be used with any database? What about generated primary keys?

Allowed types of attributes that make up the primary key:

primitive types and their Java wrappers,

strings,

BigDecimal and BigInteger,

java.util.Date and java.sql.Date.

For generated primary keys (generated primary keys) only numeric types are allowed. If other data types are used in the primary key, it may work only for some databases, that is, it becomes non-portable (not portable).

[Back to contents](#java-persistence-api-jpa-part-1)

## What is an Embeddable class?

An Embeddable class is a class that is not used on its own, only as a part of one or several Entity classes. Entity classes can contain both single embeddable classes and collections of such classes. Such classes can also be used as keys or values of a map. At run time each embeddable class belongs to only one object of an Entity class and cannot be used to transfer data between Entity objects (that is, such a class is not a common data structure for different Entity objects). In general, such a class serves to move the definition of common attributes shared by several Entities out into one place; you can think of JPA as simply embedding, into the Entity instead of an object of such a class, the attributes it contains.

[Back to contents](#java-persistence-api-jpa-part-1)

## Can an Embeddable class contain another Embeddable class?

Yes, it can.

[Back to contents](#java-persistence-api-jpa-part-1)

## Can an Embeddable class contain relationships with other Entities or collections of Entities? If so, are there any restrictions on such relationships?

It can, but only if such a class is not used as a primary key or as a map key.

[Back to contents](#java-persistence-api-jpa-part-1)

## What requirements does JPA set for Embeddable classes?

1. Such classes must satisfy the same rules as Entity classes, except that they are not required to contain a primary key and to be marked with the Entity annotation.

2. An Embeddable class must be marked with the Embeddable annotation or described in the JPA XML configuration file.

[Back to contents](#java-persistence-api-jpa-part-1)

## What types of relationships between Entities do you know? (List eight types, or name four types of relationships, each of which can be further divided into two kinds.)

There are the following four types of relationships:

OneToOne (a one-to-one relationship, that is, one Entity object can be related to no more than one object of another Entity),

OneToMany (a one-to-many relationship, one Entity object can be related to a whole collection of other Entities),

ManyToOne (a many-to-one relationship, the inverse side of OneToMany),

ManyToMany (a many-to-many relationship).

Each of which can be further divided into two kinds:

Bidirectional - the reference to the relationship is set in all Entities, that is, in the case of OneToOne A-B, Entity A has a reference to Entity B, and Entity B has a reference to Entity A. Entity A is considered the owner of this relationship (this matters for cascading deletion: when A is deleted, B is deleted too, but not the other way round).

Unidirectional - the reference to the relationship is set only on one side, that is, in the case of OneToOne A-B only Entity A has a reference to Entity B, and Entity B has no reference to A.

[Back to contents](#java-persistence-api-jpa-part-1)

## What is a Mapped Superclass?

A Mapped Superclass is a class from which Entities inherit. It may contain JPA annotations, but the class itself is not an Entity, and it is not required to satisfy all the requirements set for Entities (for example, it may not contain a primary key). Such a class cannot be used in EntityManager or Query operations. Such a class must be marked with the MappedSuperclass annotation or described accordingly in an XML file.

[Back to contents](#java-persistence-api-jpa-part-1)

## What two fetch strategies in JPA do you know?

JPA describes two fetch strategies:

LAZY - the data of the field will be loaded only at the first access to this field,

EAGER - the data of the field will be loaded immediately.

[Back to contents](#java-persistence-api-jpa-part-1)

## What three inheritance mapping strategies are described in JPA?

JPA describes three inheritance mapping strategies, that is, how JPA will work with subclasses of Entities:

a single table per class hierarchy - all entities, with all their subclasses, are written to one table, and a special column called the "discriminator column" is used to identify the type of entity. For example, if there is an entity Animals with subclasses Cats and Dogs, with this strategy all entities are written to the table Animals, but they have an additional column animalType into which the value "cat" or "dog" is written accordingly. The disadvantage is that the common table will contain all the fields unique to each of the subclasses, which will be empty for all other subclasses. For example, the animals table will contain both the climbing speed of cats and whether a dog can fetch slippers, and these will always be null for dogs and cats respectively.

joined subclass strategy - in this strategy each entity class stores its data in its own table, but only its unique columns (not inherited from the ancestor classes) and the primary key, while all inherited columns are stored in the table of the ancestor class. Additionally, relationships are set up between these tables. For example, for the Animals classes (see above) there will be three tables: animals, cats and dogs. The cats table will contain only the key and the climbing speed, the dogs table - the key and whether the dog can bring a stick, and the animals table will contain all the other data of cats and dogs with a reference to the corresponding tables. The disadvantage here is the loss of performance from joining tables for any operations.

table per concrete class strategy - here everything is simple: each individual subclass has its own table, that is, for cats and dogs all data is written simply to the tables cats and dogs, as if they had no common superclass at all. The disadvantage is poor support of polymorphism (polymorphic relationships), and the need for a large number of separate SQL queries or the use of a UNION query to select all classes of the hierarchy.

[Back to contents](#java-persistence-api-jpa-part-1)



[Interview questions](README.md)
