[Interview questions](README.md)

# Java Persistence API (JPA) (part 2)

+ [What is EntityManager and what are its main functions?](#what-is-entitymanager-and-what-are-its-main-functions)
+ [What four life cycle states of an Entity object (Entity Instance's Life Cycle) can you list?](#what-four-life-cycle-states-of-an-entity-object-entity-instances-life-cycle-can-you-list)
+ [How does the merge operation affect Entity objects in each of the four states?](#how-does-the-merge-operation-affect-entity-objects-in-each-of-the-four-states)
+ [How does the remove operation affect Entity objects in each of the four states?](#how-does-the-remove-operation-affect-entity-objects-in-each-of-the-four-states)
+ [How does the persist operation affect Entity objects in each of the four states?](#how-does-the-persist-operation-affect-entity-objects-in-each-of-the-four-states)
+ [How does the refresh operation affect Entity objects in each of the four states?](#how-does-the-refresh-operation-affect-entity-objects-in-each-of-the-four-states)
+ [How does the detach operation affect Entity objects in each of the four states?](#how-does-the-detach-operation-affect-entity-objects-in-each-of-the-four-states)
+ [What is the Access annotation for?](#what-is-the-access-annotation-for)
+ [What is the Basic annotation for?](#what-is-the-basic-annotation-for)
+ [Which annotations can override entity relationships or attributes inherited from a superclass, or defined in an embeddable class, when this embeddable class is used in one of the entity classes but not overridden in the others?](#which-annotations-can-override-entity-relationships-or-attributes-inherited-from-a-superclass-or-defined-in-an-embeddable-class-when-this-embeddable-class-is-used-in-one-of-the-entity-classes-but-not-overridden-in-the-others)
+ [Which annotations specify a converter class that converts a basic attribute of an Entity to another type when saving/loading data from the database (for example, working with a boolean Entity attribute but storing it in the database as a number)?](#which-annotations-specify-a-converter-class-that-converts-a-basic-attribute-of-an-entity-to-another-type-when-savingloading-data-from-the-database-for-example-working-with-a-boolean-entity-attribute-but-storing-it-in-the-database-as-a-number)
+ [Which annotation can control JPA caching for a given Entity?](#which-annotation-can-control-jpa-caching-for-a-given-entity)
+ [Which annotation specifies a class whose methods must be executed during certain JPA operations on a given Entity or Mapped Superclass (such as deletion, data change, etc.)?](#which-annotation-specifies-a-class-whose-methods-must-be-executed-during-certain-jpa-operations-on-a-given-entity-or-mapped-superclass-such-as-deletion-data-change-etc)
+ [What are callback methods in JPA for? To which entities are callback method annotations applied? List the seven callback methods (or the equivalent callback method annotations).](#what-are-callback-methods-in-jpa-for-to-which-entities-are-callback-method-annotations-applied-list-the-seven-callback-methods-or-the-equivalent-callback-method-annotations)
+ [Which annotation excludes properties and fields of an Entity from mapping (property or field is not persistent)?](#which-annotation-excludes-properties-and-fields-of-an-entity-from-mapping-property-or-field-is-not-persistent)
+ [Which annotations set the order in which the elements of Entity collections are returned?](#which-annotations-set-the-order-in-which-the-elements-of-entity-collections-are-returned)
+ [Which six lock types are described in the JPA specification (or what values does the LockModeType enum have in JPA)?](#which-six-lock-types-are-described-in-the-jpa-specification-or-what-values-does-the-lockmodetype-enum-have-in-jpa)
+ [Which two kinds of cache do you know in JPA and what are they for?](#which-two-kinds-of-cache-do-you-know-in-jpa-and-what-are-they-for)
+ [What settings for the second-level cache are there in JPA, or, equivalently, describe the values the shared-cache-mode element can take in persistence.xml.](#what-settings-for-the-second-level-cache-are-there-in-jpa-or-equivalently-describe-the-values-the-shared-cache-mode-element-can-take-in-persistencexml)
+ [How can the fetch strategy of any Entity attributes be changed for individual queries or find methods, if an Entity has an attribute with fetchType = LAZY but for a specific query it must be EAGER, or vice versa?](#how-can-the-fetch-strategy-of-any-entity-attributes-be-changed-for-individual-queries-or-find-methods-if-an-entity-has-an-attribute-with-fetchtype--lazy-but-for-a-specific-query-it-must-be-eager-or-vice-versa)
+ [How can JPA metadata be obtained (information about Entity types, Embeddable and Managed classes, etc.)?](#how-can-jpa-metadata-be-obtained-information-about-entity-types-embeddable-and-managed-classes-etc)
+ [How can the second-level cache be managed in code (remove all or specific Entities from the cache, check whether a given Entity is cached, etc.)?](#how-can-the-second-level-cache-be-managed-in-code-remove-all-or-specific-entities-from-the-cache-check-whether-a-given-entity-is-cached-etc)
+ [What is the difference between Hibernate's requirements for Entities and the requirements for Entities stated in the JPA specification?](#what-is-the-difference-between-hibernates-requirements-for-entities-and-the-requirements-for-entities-stated-in-the-jpa-specification)
+ [What unique inheritance strategy does Hibernate have that is not in the JPA specification?](#what-unique-inheritance-strategy-does-hibernate-have-that-is-not-in-the-jpa-specification)
+ [What main new features appeared in the JPA 2.1 specification compared with JPA 2.0 (list at least five or six new features)?](#what-main-new-features-appeared-in-the-jpa-21-specification-compared-with-jpa-20-list-at-least-five-or-six-new-features)

## What is EntityManager and what are its main functions?

EntityManager is an interface that describes the API for all the main operations on Entities, retrieving data and other JPA entities. In essence, it is the main API for working with JPA. Main operations:

+ For operations on Entities: persist (bringing an Entity under JPA management), merge (update), remove (deletion), refresh (refreshing the data), detach (removing from JPA management), lock (locking an Entity against changes from other threads);
+ Retrieving data: find (searching for and retrieving an Entity), createQuery, createNamedQuery, createNativeQuery, contains, createNamedStoredProcedureQuery, createStoredProcedureQuery;
+ Retrieving other JPA objects: getTransaction, getEntityManagerFactory, getCriteriaBuilder, getMetamodel, getDelegate;
+ Working with EntityGraph: createEntityGraph, getEntityGraph;
+ General operations on the EntityManager or on all Entities: close, isOpen, getProperties, setProperty, clear.

[Back to contents](#java-persistence-api-jpa-part-2)

## What four life cycle states of an Entity object (Entity Instance's Life Cycle) can you list?

An Entity object has four life cycle states: new, managed, detached, or removed. Their descriptions:

+ new - the object is created, but does not yet have generated primary keys and has not yet been saved in the database;
+ managed - the object is created, managed by JPA, and has generated primary keys;
+ detached - the object was created but is not managed (or is no longer managed) by JPA;
+ removed - the object is created and managed by JPA, but will be deleted after the transaction commit.

[Back to contents](#java-persistence-api-jpa-part-2)

## How does the merge operation affect Entity objects in each of the four states?

1. If the state is detached, either the data will be copied into an existing managed entity with the same primary key, or a new managed entity will be created into which the data is copied;

2. If the Entity state is new, a new managed entity will be created, into which the data of the previous object will be copied;

3. If the state is managed, the operation is ignored, but the merge operation will be applied to cascade-dependent Entities if their state is not managed;

4. If the state is removed, an exception will be thrown either immediately or at the transaction commit stage.

[Back to contents](#java-persistence-api-jpa-part-2)

## How does the remove operation affect Entity objects in each of the four states?

1. If the Entity state is new, the operation is ignored, but dependent Entities may change their state to removed if they have cascade annotations and they were in the managed state;

2. If the state is managed, the state changes to removed, and the object's record in the database will be deleted at the transaction commit (remove operations will also be performed for all cascade-dependent objects);

3. If the state is removed, the operation is ignored;

4. If the state is detached, an exception will be thrown either immediately or at the transaction commit stage.

[Back to contents](#java-persistence-api-jpa-part-2)

## How does the persist operation affect Entity objects in each of the four states?

1. If the Entity state is new, it changes to managed, and the object will be saved to the database at the transaction commit or as a result of flush operations;

2. If the state is already managed, the operation is ignored, but dependent Entities may change their state to managed if they have cascade annotations;

3. If the state is removed, it changes to managed;

4. If the state is detached, an exception will be thrown either immediately or at the transaction commit stage.

[Back to contents](#java-persistence-api-jpa-part-2)

## How does the refresh operation affect Entity objects in each of the four states?

1. If the Entity state is managed, as a result of the operation all changes of this Entity are restored from the database, and all cascade-dependent objects are refreshed as well;

2. If the state is new, removed or detached, an exception will be thrown.

[Back to contents](#java-persistence-api-jpa-part-2)

## How does the detach operation affect Entity objects in each of the four states?

1. If the Entity state is managed or removed, as a result of the operation the state of the Entity (and of all cascade-dependent objects) becomes detached.

2. If the state is new or detached, the operation is ignored.

[Back to contents](#java-persistence-api-jpa-part-2)

## What is the Access annotation for?

It defines the access type for an entity class, a superclass, an embeddable class or individual attributes, that is, how JPA will access the attributes of an entity: as the fields of the class (FIELD) or as the properties of the class (PROPERTY), which have getters and setters.

[Back to contents](#java-persistence-api-jpa-part-2)

## What is the Basic annotation for?

Basic indicates the simplest type of data mapping to a database table column. Its parameters can also specify the fetch strategy for accessing the field and whether the field is required or not.

[Back to contents](#java-persistence-api-jpa-part-2)

## Which annotations can override entity relationships or attributes inherited from a superclass, or defined in an embeddable class, when this embeddable class is used in one of the entity classes but not overridden in the others?

For such overriding there are four annotations:

+ AttributeOverride to override fields, properties and primary keys,
+ AttributeOverrides, similarly, to override fields, properties and primary keys with multiple values,
+ AssociationOverride to override entity relationships,
+ AssociationOverrides to override multiple relationships.

[Back to contents](#java-persistence-api-jpa-part-2)

## Which annotations specify a converter class that converts a basic attribute of an Entity to another type when saving/loading data from the database (for example, working with a boolean Entity attribute but storing it in the database as a number)?

Convert and Converts - allow specifying a class for converting a Basic attribute of an Entity (Converts allows specifying several conversion classes). Conversion classes must implement the AttributeConverter interface and may be marked (but this is not required) with the Converter annotation.

[Back to contents](#java-persistence-api-jpa-part-2)

## Which annotation can control JPA caching for a given Entity?

Cacheable - allows enabling or disabling the use of the second-level cache for this Entity (if the JPA provider supports caching and the second-level cache setting is ENABLE_SELECTIVE or DISABLE_SELECTIVE, see the question on shared-cache-mode below). Note that this property is inherited, and if it is not overridden in subclasses, caching will change for them as well.

[Back to contents](#java-persistence-api-jpa-part-2)

## Which annotation specifies a class whose methods must be executed during certain JPA operations on a given Entity or Mapped Superclass (such as deletion, data change, etc.)?

The EntityListeners annotation allows specifying a Listener class, which will contain the event handling methods (callback methods) of the given Entity or Mapped Superclass.

[Back to contents](#java-persistence-api-jpa-part-2)

## What are callback methods in JPA for? To which entities are callback method annotations applied? List the seven callback methods (or the equivalent callback method annotations).

Callback methods are invoked on certain Entity events (that is, they add handling of, for example, the deletion of an Entity by JPA methods). They can be added to an entity class, to a mapped superclass, or to a callback listener class specified by the EntityListeners annotation (see the previous question). There are seven callback methods (and annotations with the same names):

+ PrePersist
+ PostPersist
+ PreRemove
+ PostRemove
+ PreUpdate
+ PostUpdate
+ PostLoad

[Back to contents](#java-persistence-api-jpa-part-2)

## Which annotation excludes properties and fields of an Entity from mapping (property or field is not persistent)?

The Transient annotation is used for this.

[Back to contents](#java-persistence-api-jpa-part-2)

## Which annotations set the order in which the elements of Entity collections are returned?

The OrderBy and OrderColumn annotations are used for this.

[Back to contents](#java-persistence-api-jpa-part-2)

## Which six lock types are described in the JPA specification (or what values does the LockModeType enum have in JPA)?

JPA has six lock types; let us list them in order of increasing reliability (from the least reliable and fastest to the most reliable and slowest):

+ NONE - no lock
+ OPTIMISTIC (or the synonym READ, left over from JPA 1) - optimistic lock
+ OPTIMISTIC_FORCE_INCREMENT (or the synonym WRITE, left over from JPA 1) - optimistic lock with forced increment of the version field
+ PESSIMISTIC_READ - pessimistic read lock
+ PESSIMISTIC_WRITE - pessimistic write (and read) lock
+ PESSIMISTIC_FORCE_INCREMENT - pessimistic write (and read) lock with forced increment of the version field.

[Back to contents](#java-persistence-api-jpa-part-2)

## Which two kinds of cache do you know in JPA and what are they for?

JPA mentions two kinds of cache:

+ first-level cache - caches the data of one transaction;
+ second-level cache - caches data for longer than one transaction. A JPA provider may, but is not required to, implement the second-level cache. This kind of cache saves access time and improves performance, but its downside is the possibility of getting stale data.

[Back to contents](#java-persistence-api-jpa-part-2)

## What settings for the second-level cache are there in JPA, or, equivalently, describe the values the shared-cache-mode element can take in persistence.xml.

JPA defines five values of shared-cache-mode in persistence.xml, which determines how the second-level cache will be used:

+ ALL - all Entities can be cached in the second-level cache
+ NONE - caching is disabled for all Entities
+ ENABLE_SELECTIVE - caching works only for those Entities that have the Cacheable(true) annotation or its xml equivalent; for all others caching is disabled
+ DISABLE_SELECTIVE - caching works for all Entities, except those that have the Cacheable(false) annotation or its xml equivalent
+ UNSPECIFIED - caching is not defined; each JPA provider uses its own default value for caching

[Back to contents](#java-persistence-api-jpa-part-2)

## How can the fetch strategy of any Entity attributes be changed for individual queries or find methods, if an Entity has an attribute with fetchType = LAZY but for a specific query it must be EAGER, or vice versa?

For this there is the EntityGraph API. It is used like this: with the NamedEntityGraph annotation on an Entity, named EntityGraph objects are created that contain the list of attributes whose fetchType must be changed to EAGER; then this name is specified in the hints of a query or of the find method. As a result, the fetchType of the Entity attributes changes, but only for this query. There are two standard properties for specifying an EntityGraph in a hint:

+ javax.persistence.fetchgraph - all attributes listed in the EntityGraph change their fetchType to EAGER, all others to LAZY;
+ javax.persistence.loadgraph - all attributes listed in the EntityGraph change their fetchType to EAGER, all others keep their fetchType (that is, if an attribute not listed in the EntityGraph had fetchType EAGER, it remains EAGER). With NamedSubgraph you can also change the fetchType of nested Entity objects.

[Back to contents](#java-persistence-api-jpa-part-2)

## How can JPA metadata be obtained (information about Entity types, Embeddable and Managed classes, etc.)?

To obtain such information, JPA uses the Metamodel interface. An object of this interface can be obtained with the getMetamodel method of EntityManagerFactory or EntityManager.

[Back to contents](#java-persistence-api-jpa-part-2)

## How can the second-level cache be managed in code (remove all or specific Entities from the cache, check whether a given Entity is cached, etc.)?

For working with the second-level cache, JPA defines the Cache interface, containing a large number of methods for managing the second-level cache, if it is supported by the JPA provider, of course. An object of this interface can be obtained with the getCache method of EntityManagerFactory.

[Back to contents](#java-persistence-api-jpa-part-2)

## What is the difference between Hibernate's requirements for Entities and the requirements for Entities stated in the JPA specification?

1. The constructor without arguments does not have to be public or protected; it is recommended that it be at least package-visible, but this is only a recommendation. If Java security settings allow access to private fields, it may be private;

2. JPA categorically requires not using final classes; Hibernate only recommends not using such classes, so that it can create proxies for lazy loading. However, it allows either disabling proxies with Proxy(lazy=false), or using as a proxy an interface that contains all the mapping methods of the given class (with the Proxy(proxyClass=interface.class) annotation).

[Back to contents](#java-persistence-api-jpa-part-2)

## What unique inheritance strategy does Hibernate have that is not in the JPA specification?

Unlike JPA, Hibernate has a unique inheritance strategy called implicit polymorphism.

[Back to contents](#java-persistence-api-jpa-part-2)

## What main new features appeared in the JPA 2.1 specification compared with JPA 2.0 (list at least five or six new features)?

The JPA 2.1 specification introduced:

+ Entity Graphs - a mechanism for dynamically changing the fetchType for each query
+ Converters - a mechanism for defining converters, i.e. conversion functions for mapping Entity attributes to database fields
+ DDL generation - automatic generation of tables, indexes and schemas
+ Stored Procedures - a mechanism for calling stored procedures from JPA
+ Criteria Update/Delete - a mechanism for bulk updates or deletes using the Criteria API
+ Unsynchronized persistence contexts - the ability to specify a SynchronizationType
+ New features in JPQL/Criteria API: arithmetic subqueries, generic database functions, join ON clause, the TREAT function
+ Dynamic creation of named queries
+ The EntityManager interface received new methods createStoredProcedureQuery, isJoinedToTransaction and createQuery(CriteriaUpdate or CriteriaDelete)
+ The AbstractQuery abstract class started to inherit from the CommonAbstractCriteria class; the new interfaces CriteriaUpdate and CriteriaDelete, inheriting from CommonAbstractCriteria, appeared
+ PersistenceProvider received a new generateSchema function for generating schemas
+ EntityManagerFactory received the methods addNamedQuery, unwrap, addNamedEntityGraph, createEntityManager (with a SynchronizationType parameter)
+ A new SynchronizationType enum appeared, together with Entity Graphs, StoredProcedureQuery and AttributeConverter interfaces.

[Back to contents](#java-persistence-api-jpa-part-2)


[Interview questions](README.md)
