[Interview questions](README.md)

# Databases
+ [What is a _"database"_?](#what-is-a-database)
+ [What is a _"database management system"_?](#what-is-a-database-management-system)
+ [What is the _"relational data model"_?](#what-is-the-relational-data-model)
+ [Define the terms _"simple key"_, _"composite key"_, _"candidate key"_ and _"alternate key"_.](#define-the-terms-simple-key-composite-key-candidate-key-and-alternate-key)
+ [What is a _"primary key"_? What are the criteria for choosing it?](#what-is-a-primary-key-what-are-the-criteria-for-choosing-it)
+ [What is a _"foreign key"_?](#what-is-a-foreign-key)
+ [What is _"normalization"_?](#what-is-normalization)
+ [What normal forms exist?](#what-normal-forms-exist)
+ [What is _"denormalization"_? What is it used for?](#what-is-denormalization-what-is-it-used-for)
+ [What types of relationships exist in a database? Give examples.](#what-types-of-relationships-exist-in-a-database-give-examples)
+ [What are _"indexes"_? What are they used for? What are their advantages and disadvantages?](#what-are-indexes-what-are-they-used-for-what-are-their-advantages-and-disadvantages)
+ [What types of indexes exist?](#what-types-of-indexes-exist)
+ [What is the difference between clustered and non-clustered indexes?](#what-is-the-difference-between-clustered-and-non-clustered-indexes)
+ [Does it make sense to index data that has a small number of possible values?](#does-it-make-sense-to-index-data-that-has-a-small-number-of-possible-values)
+ [When is a full scan of a data set more beneficial than index access?](#when-is-a-full-scan-of-a-data-set-more-beneficial-than-index-access)
+ [What is a _"transaction"_?](#what-is-a-transaction)
+ [Name the main properties of a transaction.](#name-the-main-properties-of-a-transaction)
+ [What transaction isolation levels exist?](#what-transaction-isolation-levels-exist)
+ [What problems can arise with concurrent access using transactions?](#what-problems-can-arise-with-concurrent-access-using-transactions)

## What is a _"database"_?
__A database__ is an organized set of information, structured and adapted for processing by a computer system.

[Back to contents](#databases)

## What is a _"database management system"_?
__A database management system (DBMS)__ is a set of general-purpose or special-purpose tools that provides the creation of a database, access to its contents and its management.

The main functions of a DBMS:

+ data management;
+ logging of data changes;
+ backup and recovery of data;
+ support of a language for defining and manipulating data.

[Back to contents](#databases)

## What is the _"relational data model"_?
__The relational data model__ is a logical data model and an applied theory for building relational databases.

The relational data model includes the following components:

+ _Structural aspect_ - the data is a set of relations.
+ _Integrity aspect_ - the relations satisfy certain integrity conditions: at the level of the domain (data type), at the level of the relation and at the level of the database.
+ _Processing (manipulation) aspect_ - support for operators that manipulate relations (relational algebra, relational calculus).
+ _Normal form_ - a property of a relation in the relational data model, characterizing it from the point of view of redundancy, defined as a set of requirements that the relation must satisfy.

[Back to contents](#databases)

## Define the terms _"simple key"_, _"composite key"_, _"candidate key"_ and _"alternate key"_.
__A simple key__ consists of one attribute (field). __A composite key__ consists of two or more.

__A candidate key__ is a simple or composite key that uniquely identifies each record of a data set. A candidate key must also have the criterion of non-redundancy: when any of its fields is removed, the set of fields stops uniquely identifying the record.

From the set of all candidate keys of a data set, the primary key is chosen; all the other keys are called __alternate keys__.

[Back to contents](#databases)

## What is a _"primary key"_? What are the criteria for choosing it?
__A primary key__ in the relational data model is one of the _candidate keys_ of a relation, chosen as the main key (the default key).

If a relation has a single candidate key, it is also the primary key. If there are several candidate keys, one of them is chosen as the primary one, and the others are called _"alternate"_.

As the primary key, usually the candidate key that is most convenient is chosen. Therefore, as a rule, the one chosen as the primary key is the one with the smallest size (in physical storage) and/or with the smallest number of attributes. Another criterion for choosing the primary key is the preservation of its uniqueness over time. Therefore one tries to choose as the primary key the candidate key that is most likely never to lose its uniqueness.

[Back to contents](#databases)

## What is a _"foreign key"_?
__A foreign key__ is a subset of the attributes of some relation A, whose values must match the values of some candidate key of some relation B.

[Back to contents](#databases)

## What is _"normalization"_?
_Normalization_ is the process of transforming the relations of a database into a form that satisfies the normal forms (a step-by-step, reversible process of replacing the original schema with another schema, in which the data sets have a simpler and more logical structure).

Normalization is intended to bring the structure of a database to a form that provides minimal logical redundancy; it does not aim to decrease or increase the performance of work, or to decrease or increase the physical volume of the database. The ultimate goal of normalization is to reduce the potential inconsistency of the information stored in the database.

[Back to contents](#databases)

## What normal forms exist?
__First normal form (1NF)__ - a relation is in 1NF if the values of all its attributes are atomic (indivisible).

__Second normal form (2NF)__ - a relation is in 2NF if it is in 1NF and all its non-key attributes depend on the whole key, rather than on some part of it.

__Third normal form (3NF)__ - a relation is in 3NF if it is in 2NF and all its non-key attributes do not depend on each other.

__Fourth normal form (4NF)__ - a relation is in 4NF if it is in 3NF and does not contain independent groups of attributes between which a "many-to-many" relationship exists.

__Fifth normal form (5NF)__ - a relation is in 5NF when every nontrivial join dependency in it is implied by the candidate key(s) of this relation.

__Sixth normal form (6NF)__ - a relation is in 6NF when it satisfies all nontrivial join dependencies, that is, when it is irreducible, i.e. it cannot be decomposed further without loss. Every relation variable that is in 6NF is also in 5NF. It was introduced as a generalization of the fifth normal form for a chronological database.

__Boyce-Codd normal form, a strengthened 3rd normal form (BCNF)__ - a relation is in BCNF when each of its nontrivial and left-irreducible functional dependencies has as its determinant some candidate key.

__Domain-key normal form (DKNF)__ - a relation is in DKNF when every constraint imposed on it is a logical consequence of the domain constraints and the key constraints imposed on this relation.

[Back to contents](#databases)

## What is _"denormalization"_? What is it used for?
__Database denormalization__ is the process of deliberately bringing a database into a form in which it does not conform to the normalization rules. Usually this is necessary to increase performance and the speed of data retrieval, at the cost of increased data redundancy.

[Back to contents](#databases)

## What types of relationships exist in a database? Give examples.
+ __One to one__ - each value of attribute A corresponds to only one value of attribute B, and vice versa.

>Each university is guaranteed to have 1 rector: _1 university → 1 rector_.

+ __One to many__ - each value of attribute A corresponds to 0, 1 or several values of attribute B.

>Each university has several faculties: _1 university → many faculties_.

+ __Many to many__ - each value of attribute A corresponds to 0, 1 or several values of attribute B, and each value of attribute B corresponds to 0, 1 or several values of attribute A.

>1 professor can teach at several faculties, and at the same time several professors can teach at 1 faculty: _Several professors ↔ Several faculties_.

[Back to contents](#databases)

## What are _"indexes"_? What are they used for? What are their advantages and disadvantages?
__An index__ is a database object created in order to increase the performance of data selection.

Data sets may have a large number of records stored in arbitrary order, and searching them by a given criterion by sequentially scanning the data set record by record may take a long time. An index is formed from the values of one or several fields and pointers to the corresponding records of the data set - in this way a significant increase in the speed of selecting this data is achieved.

Advantages:

+ speeding up searching and sorting by a certain field or set of fields.
+ ensuring the uniqueness of data.

Disadvantages:

+ the need for additional space on disk and in RAM, and the bigger/longer the key, the bigger the size of the index.
+ slowing down the insert, update and delete operations, since the indexes themselves must be updated in this case.

Indexes are preferable for:

+ A counter field, including, among other things, to avoid repetition of values in this field;
+ A field by which the data is sorted;
+ Fields by which data sets are often joined. Because in this case the data is arranged in ascending order of the index, and the join happens much faster;
+ A field that is declared as the primary key;
+ A field in which the data is selected from some range. In this case, as soon as the first record with the needed value is found, all the subsequent values will be located nearby.

Using indexes is not expedient for:

+ Fields that are rarely used in queries;
+ Fields that contain only two or three values, for example: _male_, _female_, or the values _"yes"_, _"no"_.

[Back to contents](#databases)

## What types of indexes exist?

__By sort order__
+ _ordered_ - indexes in which the elements are ordered;
+ _ascending_;
+ _descending_;
+ _unordered_ - indexes in which the elements are not ordered.

__By data source__
+ _indexes on a view_;
+ _indexes on expressions_.

__By effect on the data source__
+ _clustered index_ - when it is defined in a data set, the physical arrangement of the data is rebuilt in accordance with the structure of the index. The logical structure of the data set in this case is more like a dictionary than an index. The data in the dictionary is physically ordered, for example alphabetically. Clustered indexes can give a substantial increase in data search performance even compared with ordinary indexes. The increase in performance is especially noticeable when working with sequential data.
+ _non-clustered index_ - the most typical representatives of the family of indexes. Unlike clustered ones, they do not rebuild the physical structure of the data set, but only organize references to the corresponding records. To identify the required record in the data set, a non-clustered index organizes special pointers that include: information about the identification number of the file in which the record is stored; the identification number of the page of the corresponding data; the number of the required record on the corresponding page; the contents of the column.

__By structure__
+ _B*-trees_;
+ _B+-trees_;
+ _B-trees_;
+ _Hashes_.

__By number of keys__
+ _simple index (index with one key)_ - built on one field;
+ _composite (multi-key, compound) index_ - built on several fields, where the order in which they follow is important;
+ _index with included columns_ - a non-clustered index that additionally contains, besides the key columns, also non-key columns;
+ _primary index (index on the primary key)_ - the index key under whose control the data set is currently located. A data set cannot be sorted by several index keys at the same time. However, if the same data set is opened simultaneously in several work areas, each copy of the data set can have its own primary index.

__By content characteristics__
+ _unique index_ - consists of a set of unique values of a field;
+ _dense index_ (NoSQL) - an index in which each document of the indexed collection has a record in the index, even if the document does not have the indexed field;
+ _sparse index_ (NoSQL) - an index that includes only those documents for which the indexed key has some specific value (exists);
+ _spatial index_ - optimized for describing geographic location. It is a multi-key index consisting of latitude and longitude;
+ _compound spatial index_ - an index that includes, besides latitude and longitude, some other metadata (for example, tags). But the geographic coordinates must come first;
+ _full-text (inverted) index_ - a dictionary that lists all the words and indicates in which places they occur. With such an index it is enough to search for the needed words in it, and then the list of documents in which they occur is obtained immediately;
+ _hash index_ stores not the values themselves but their hashes, which reduces the size (and therefore increases the speed of processing) of indexes built from large fields. Thus, in queries using hash indexes, the sought value is not compared with the field values; instead, the hash of the sought value is compared with the hashes of the fields.
Because hash functions are non-linear, this index cannot be sorted by value, which makes it impossible to use comparisons "greater than/less than" and "is null". Besides, since hashes are not unique, collision resolution methods are applied to matching hashes.
+ _bitmap index_ - the bitmap index method consists of creating separate bitmaps (sequences of 0s and 1s) for each possible value of a column, where each bit corresponds to a record, and the value 1 means that the record corresponding to the position of the bit contains the indexed value for this column or property.
+ _reverse index_ - a B-tree index but with a reversed key, used mainly for monotonically increasing values (for example, an auto-increment identifier) in OLTP systems, in order to remove contention for the last leaf block of the index, because thanks to the reversal of the value, two adjacent index entries fall into different index blocks. It cannot be used for range searches.
+ _function-based index, index on a computed field_ - an index whose keys store the result of user-defined functions. Function-based indexes are often built for fields whose values undergo preliminary processing before comparison in an SQL command. For example, when comparing string data without regard to character case, the UPPER function is often used. Besides, a function-based index can help implement any other index type that is missing in the given DBMS.
+ _primary index_ - a unique index on the field of the primary key.
+ _secondary index_ - an index on other fields (apart from the primary key field).
+ _XML index_ - a shredded materialized view of large binary XML objects (BLOB) in a column with the xml data type.

__By update mechanism__
+ _fully rebuilt_ - when an element is added, the whole index is rebuilt again.
+ _extendable (balanced)_ - when elements are added, the index is rebuilt partially (for example, one of the branches) and is periodically balanced.

__By coverage of the indexed content__
+ _fully covering (full) index_ - covers all the content of the indexed object.
+ _partial index_ - an index built on the part of the data set that satisfies a certain condition of the index itself. This index is created to reduce the size of the index.
+ _incremental (delta) index_ - a small part of the data (the delta) is indexed, as a rule, after a certain period of time. It is used with intensive writing. For example, the full index is rebuilt once a day, and the delta index is built every hour. In essence, it is a partial index by timestamp.
+ _real-time index_ - a special kind of incremental index, characterized by high speed of building. It is intended for frequently changing data.

__Indexes in cluster systems__
+ _global index_ - an index over the entire content of all the segments of the database (shards).
+ _segment index_ - a global index on the field of the segmentation key (shard key). It is used to quickly determine the segment on which the data is stored, during the routing of a query in the database cluster.
+ _local index_ - an index over the content of only one segment of the database.

[Back to contents](#databases)

## What is the difference between clustered and non-clustered indexes?
Non-clustered indexes - the data is physically located in arbitrary order, but is logically ordered according to the index. This type of index is suitable for a frequently changing data set.

With clustered indexing, the data is physically ordered, which seriously increases the speed of data selection (but only in the case of sequential access to the data). Only one clustered index can be created for one data set.

[Back to contents](#databases)

## Does it make sense to index data that has a small number of possible values?
An approximate rule that can be followed when creating an index: if the volume of information (in bytes) that does NOT satisfy the selection condition is smaller than the size of the index (in bytes) for this selection condition, then, in general, the optimization will slow down the selection.

[Back to contents](#databases)

## When is a full scan of a data set more beneficial than index access?
A full scan is performed by multi-block reads. A scan by index is performed by single-block reads. Also, when accessing by index, the index itself is scanned first, and then the blocks are read from the data set. The number of blocks that must be read from the set depends on the clustering factor. If the total cost of all the necessary single-block reads is greater than the cost of a full scan with multi-block reads, then the full scan is more beneficial, and it is chosen by the optimizer.

Thus, a full scan is chosen when the query predicates have low selectivity and/or the data has weak clustering, or in the case of very small data sets.

[Back to contents](#databases)

## What is a _"transaction"_?
__A transaction__ is an action on the database that moves it from one consistent state to another, expressed as a change of the data stored in the database.

[Back to contents](#databases)

## Name the main properties of a transaction.
__Atomicity__ guarantees that no transaction will be committed to the system partially. Either all of its sub-operations will be performed, or none of them.

__Consistency__. A transaction that reaches its normal completion and thereby commits its results preserves the consistency of the database.

__Isolation__. While a transaction is being executed, parallel transactions must not affect its result.

__Durability__. Regardless of problems at lower levels (for example, a power outage or hardware failures), the changes made by a successfully completed transaction must remain saved after the system is brought back into operation.

[Back to contents](#databases)

## What transaction isolation levels exist?
In order of increasing isolation of transactions and, accordingly, increasing reliability of working with data:

+ __Reading uncommitted data (dirty read) (read uncommitted, dirty read)__ - reading of uncommitted changes, both of one's own transaction and of parallel transactions. There is no guarantee that data changed by other transactions will not be changed at any moment as a result of their rollback, so such reading is a potential source of errors. Lost updates are impossible, but non-repeatable reads and phantoms are possible.
+ __Reading committed data (read committed)__ - reading of all changes of one's own transaction and of the committed changes of parallel transactions. Lost updates and dirty reads are not allowed, but non-repeatable reads and phantoms are possible.
+ __Repeatable read (repeatable read, snapshot)__ - reading of all changes of one's own transaction; any changes made by parallel transactions after the start of one's own transaction are not available. Lost updates, dirty and non-repeatable reads are impossible, phantoms are possible.
+ __Serializability (serializable)__ - the result of the parallel execution of a serializable transaction with other transactions must be logically equivalent to the result of some sequential execution of them. Synchronization problems do not arise.

[Back to contents](#databases)

## What problems can arise with concurrent access using transactions?
When transactions are executed in parallel, the following problems are possible:

+ __Lost update__ - when one block of data is changed simultaneously by different transactions, one of the changes is lost;
+ __Dirty read__ - reading data added or changed by a transaction that will later not be confirmed (will be rolled back);
+ __Non-repeatable read__ - when data is read again within the same transaction, the previously read data turns out to have been changed;
+ __Phantom reads__ - one transaction, during its execution, several times selects a set of records by the same criteria. Another transaction, between these selections, adds or deletes records or changes columns of some records used in the selection criteria of the first transaction, and completes successfully. As a result, the same selections in the first transaction give different sets of records.

Suppose there are two transactions opened by different applications, in which the following SQL statements are executed:

| Transaction 1 | Transaction 2 |
|--------------|--------------|
| | SELECT SUM(f2) FROM tbl1; |
| INSERT INTO tbl1 (f1,f2) VALUES (15,20); | |
| COMMIT; | |
| | SELECT SUM(f2) FROM tbl1; |

In transaction 2 an SQL statement is executed that uses all the values of the field f2. Then in transaction 1 an insert of a new row is executed, which leads to the repeated execution of the SQL statement in transaction 2 giving a different result. Such a situation is called a phantom read (phantom reading). It differs from a non-repeatable read in that the result of the repeated access to the data changed not because of a change or deletion of these very data, but because of the appearance of new (phantom) data.

[Back to contents](#databases)

# Sources
+ [Wikipedia](https://ru.wikipedia.org/wiki/)
+ [tokarchuk.ru](http://tokarchuk.ru/2012/08/indexes-classification/)
+ [Quizful](http://www.quizful.net/interview/sql/)

[Interview questions](README.md)
