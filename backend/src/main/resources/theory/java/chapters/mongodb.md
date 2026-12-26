[Interview questions](README.md)

# MongoDB

+ [What is NoSQL?](#what-is-nosql)
+ [What types of data stores are there in NoSQL?](#what-types-of-data-stores-are-there-in-nosql)
+ [What is MongoDB?](#what-is-mongodb)
+ [What language is MongoDB written in?](#what-language-is-mongodb-written-in)
+ [What programming languages can be used with MongoDB?](#what-programming-languages-can-be-used-with-mongodb)
+ [Does the MongoDB database use tables to store data?](#does-the-mongodb-database-use-tables-to-store-data)
+ [What are the advantages of MongoDB?](#what-are-the-advantages-of-mongodb)
+ [What are the disadvantages of MongoDB?](#what-are-the-disadvantages-of-mongodb)
+ [What is a namespace in MongoDB?](#what-is-a-namespace-in-mongodb)
+ [What is replication?](#what-is-replication)
+ [Does MongoDB support foreign key constraints?](#does-mongodb-support-foreign-key-constraints)
+ [How can we achieve a primary key - foreign key relationship in MongoDB?](#how-can-we-achieve-a-primary-key---foreign-key-relationship-in-mongodb)
+ [Explain the structure of ObjectID in MongoDB.](#explain-the-structure-of-objectid-in-mongodb)
+ [If you delete a document from the database, is it removed from the disk?](#if-you-delete-a-document-from-the-database-is-it-removed-from-the-disk)
+ [What are indexes in MongoDB?](#what-are-indexes-in-mongodb)
+ [How many indexes are created by default in MongoDB for a new collection?](#how-many-indexes-are-created-by-default-in-mongodb-for-a-new-collection)
+ [What is a covered query in MongoDB?](#what-is-a-covered-query-in-mongodb)
+ [Does MongoDB support text search?](#does-mongodb-support-text-search)
+ [Which command returns all indexes of a given collection?](#which-command-returns-all-indexes-of-a-given-collection)
+ [What is sharding in MongoDB?](#what-is-sharding-in-mongodb)
+ [By default, MongoDB writes and reads data from the primary and secondary replica sets. Is this true or false?](#by-default-mongodb-writes-and-reads-data-from-the-primary-and-secondary-replica-sets-is-this-true-or-false)
+ [Why is MongoDB not the preferred solution for 32-bit systems?](#why-is-mongodb-not-the-preferred-solution-for-32-bit-systems)
+ [Which command allows you to check whether you are on the primary server or not?](#which-command-allows-you-to-check-whether-you-are-on-the-primary-server-or-not)
+ [What is GridFS?](#what-is-gridfs)
+ [What is Map/Reduce?](#what-is-mapreduce)
+ [How do you create/delete a collection in MongoDB?](#how-do-you-createdelete-a-collection-in-mongodb)
+ [What is the role of the profiler in MongoDB?](#what-is-the-role-of-the-profiler-in-mongodb)
+ [Which command allows you to insert a document?](#which-command-allows-you-to-insert-a-document)
+ [Give an example of using an index in MongoDB.](#give-an-example-of-using-an-index-in-mongodb)
+ [Which method returns a list of all documents in a collection?](#which-method-returns-a-list-of-all-documents-in-a-collection)
+ [What are query selectors in MongoDB?](#what-are-query-selectors-in-mongodb)
+ [What do you know about update/insert in MongoDB?](#what-do-you-know-about-updateinsert-in-mongodb)
+ [What do you know about conditional operators in MongoDB?](#what-do-you-know-about-conditional-operators-in-mongodb)
+ [How do you delete a document in MongoDB?](#how-do-you-delete-a-document-in-mongodb)

## What is NoSQL?

NoSQL (Not only SQL) is a set of technologies, approaches and projects aimed at implementing database models that differ significantly from traditional DBMSs working with the SQL language. The NoSQL concept does not reject SQL; it only seeks to solve problems and questions that relational DBMSs do not handle well enough. Most often data in a NoSQL solution is represented as hash tables, trees, documents, etc.

[Back to contents](#mongodb)

## What types of data stores are there in NoSQL?

Depending on the data model and the approaches to distribution and replication, four types of stores can be distinguished:

"key-value" store

document-oriented (document store)

column family stores (column database)

graph databases (graph database).

[Back to contents](#mongodb)

## What is MongoDB?

MongoDB is a document-oriented database. In contrast to traditional relational databases, such as MySQL or PostgreSQL, it does not use a tabular representation with links through foreign keys. It is based on the principle of storing documents in BSON (Binary JSON) format. That is, each record is a document with no rigidly defined schema, which can contain nested documents.

[Back to contents](#mongodb)

## What language is MongoDB written in?

MongoDB is written and implemented in C++.

[Back to contents](#mongodb)

## What programming languages can be used with MongoDB?

MongoDB client drivers support all popular programming languages, so the choice of language is not a problem. You can use any language you want.

[Back to contents](#mongodb)

## Does the MongoDB database use tables to store data?

No. Instead of tables, MongoDB uses "Collections" to store data.

[Back to contents](#mongodb)

## What are the advantages of MongoDB?

The main features of MongoDB:

Document-oriented storage (a simple and powerful JSON-like data model)

A flexible query language

Dynamic queries

Full index support

Query profiling

Fast "in-place" updates

Efficient storage of large volumes of binary data, e.g., photos and videos

Journaling of operations that modify data in the database

Support for fault tolerance and scalability: asynchronous replication, replica sets and sharding

Can work in accordance with the MapReduce paradigm

Has distributed access to data located on several servers

[Back to contents](#mongodb)

## What are the disadvantages of MongoDB?

Disadvantages:

There is no "join" operator. Data can usually be organized in a more denormalized way, but developers bear the additional burden of ensuring data consistency.

There is no concept of a "transaction". Atomicity is guaranteed only at the level of a whole document, i.e. a partial update of a document cannot happen.

There is no concept of "isolation". Any data read by one client can be changed in parallel by another client.

It is less stable than more mature systems; it is not recommended for billing.

It is demanding on resources - memory and disk space.

[Back to contents](#mongodb)

## What is a namespace in MongoDB?

A namespace in MongoDB is the concatenation of the database name and the collection name. For example, school.students, where school is the database name and students is the collection name.

[Back to contents](#mongodb)

## What is replication?

Replication is the process of synchronizing data between several servers. It makes it possible to achieve greater scalability and to increase the availability and safety of data. Replication also makes it possible to restore data after a hardware failure. With additional copies of data, you can dedicate one server to disaster recovery, reporting or backup. MongoDB supports 2 forms of replication:

replica sets

master-slave.

[Back to contents](#mongodb)

## Does MongoDB support foreign key constraints?

No.

[Back to contents](#mongodb)

## How can we achieve a primary key - foreign key relationship in MongoDB?

By default MongoDB does not support primary key - foreign key relationships. However, we can achieve this concept by embedding one document inside another. For example, an "address" document can be embedded inside a "client" document.

[Back to contents](#mongodb)

## Explain the structure of ObjectID in MongoDB.

ObjectID is a 12-byte BSON type with the following structure:

The first 4 bytes, representing seconds since the Unix epoch

The next 3 bytes are a machine identifier

The next 2 bytes are a process identifier

The last 3 bytes are a random counter value:

MongoDB uses ObjectID as the default value of the _id field of each document; it is generated when any document is created. ObjectID makes all _id fields unique.

To create a new ObjectID, the following code is used: NewObjectId = ObjectId()

[Back to contents](#mongodb)

## If you delete a document from the database, is it removed from the disk?

Yes. Deleting a document from the database leads to its removal from the disk.

[Back to contents](#mongodb)

## What are indexes in MongoDB?

Indexes are a special data structure that stores a small part of the data set. An index stores the value of a specific field or set of fields, ordered by the value of the field, as specified in the index.

Indexes support efficient query execution. Without indexes, MongoDB must scan every document in a collection to select those documents that match the query statement. Such a scan is extremely inefficient and requires MongoDB to process a large volume of data.

Indexes in MongoDB work in a similar way to indexes in relational databases: they speed up data selection and sorting. Indexes are created with ensureIndex.

[Back to contents](#mongodb)

## How many indexes are created by default in MongoDB for a new collection?

By default, MongoDB creates only _id for each collection.

[Back to contents](#mongodb)

## What is a covered query in MongoDB?

According to the official MongoDB documentation, a covered query is a query in which:

all the fields in the query are part of an index used by the query

all the fields returned by the query are in the same index

[Back to contents](#mongodb)

## Does MongoDB support text search?

Yes. MongoDB supports creating text indexes to support searching text inside a string. This feature was introduced in version 2.6.

[Back to contents](#mongodb)

## Which command returns all indexes of a given collection?

[Back to contents](#mongodb)

## What is sharding in MongoDB?

Sharding is an approach to scalability in which separate parts of the data are stored on different servers. Sharding solves the problem of horizontal scaling. A simple example: store the data of users whose names begin with the letters A-M on one server, and the rest on another.

[Back to contents](#mongodb)

## By default, MongoDB writes and reads data from the primary and secondary replica sets. Is this true or false?

False. MongoDB writes data only to the primary replica set.

[Back to contents](#mongodb)

## Why is MongoDB not the preferred solution for 32-bit systems?

When working with a 32-bit build of MongoDB, the total storage size for the server, including data and indexes, is 2 gigabytes. For this reason, it is not recommended to deploy MongoDB for production on 32-bit machines.

If you use a 64-bit build of MongoDB, there are practically no limits on storage size.

[Back to contents](#mongodb)

## Which command allows you to check whether you are on the primary server or not?

[Back to contents](#mongodb)

## What is GridFS?

GridFS is a specification defined in the MongoDB database for storing and retrieving files whose size exceeds 16 MB. This size limit is due to the use of the BSON format in MongoDB.

According to the GridFS specification, a file is split into several fragments (chunks), each of which cannot be larger than 255 KB. Each such fragment is stored as a separate document and can be accessed as a separate file.

To ensure that a file split into fragments can be correctly assembled, GridFS keeps a collection of metadata - separate documents containing information about the documents stored in the file system.

[Back to contents](#mongodb)

## What is Map/Reduce?

Map/Reduce is an approach to processing large volumes of data, which consists of two phases: Map - preliminary processing of the input data, and Reduce - processing in one way or another the selection obtained at the Map stage. Map/Reduce is not a property exclusive to NoSQL solutions. Large volumes of data can be processed in the same way in an RDBMS. But most NoSQL systems (with the possible exception of the simplest key-value stores) implement Map/Reduce in one form or another.

Map/Reduce has two serious advantages over traditional solutions. The first and most important advantage is performance. In theory MapReduce can be parallelized, which makes it possible to process huge arrays of data on many cores/processors/machines. This is not yet an advantage of MongoDB. The second advantage of MapReduce is the ability to describe data processing with normal code. Compared with what can be done with SQL, the capabilities of code inside MapReduce are much richer and make it possible to extend the boundaries of what is possible even without specialized solutions.

[Back to contents](#mongodb)

## How do you create/delete a collection in MongoDB?

db.createCollection(name,options) - to create a collection in MongoDB

db.collection.drop() - to delete a collection in MongoDB

[Back to contents](#mongodb)

## What is the role of the profiler in MongoDB?

The MongoDB database profiler shows the performance characteristics of each database operation. For example, using the profiler you can find queries that are actually slower than they should be.

The MongoDB profiler can be enabled with the following call: db.setProfilingLevel(2); to turn the profiler off, call setProfilingLevel again, passing 0 as the argument.

[Back to contents](#mongodb)

## Which command allows you to insert a document?

database.collection.insert(document) - to insert a document into a collection.

[Back to contents](#mongodb)

## Give an example of using an index in MongoDB.

A simple example:

[Back to contents](#mongodb)

## Which method returns a list of all documents in a collection?

[Back to contents](#mongodb)

## What are query selectors in MongoDB?

A selector is a JSON object; in the simplest case it can even be {}, which means selecting all documents (null works in the same way). The MongoDB query selector is similar to the where clause of an SQL query. As such, it is used to find, count, update and delete documents in collections.

[Back to contents](#mongodb)

## What do you know about update/insert in MongoDB?

One of the pleasant surprises of the update operation is the ability to do an update/insert (upsert, from update - update and insert - insert). An update/insert updates a document if it is found, or creates a new one if it is not found. Update/insert is a useful thing in some cases; when you run into such a case, you will immediately understand it. To allow insertion during an update, set the third parameter to true.

A real-life example: a page-view counter for a website. If we want to see the number of visits to a page in real time, we must check whether a record exists and - depending on the result - perform an update or an insert.

[Back to contents](#mongodb)

## What do you know about conditional operators in MongoDB?

In MongoDB, the following conditional operators can be used in queries:

+ $gt - greater than
+ $lt - less than
+ $gte - greater than or equal to
+ $lte - less than or equal to
+ $ne - retrieves all documents that do not match a certain condition
+ $or - defines a set of key-value pairs that should be present in a document. If a document has at least one such key-value pair, it matches this query and is retrieved from the database
+ $size - used to find documents in which arrays have a number of elements equal to the value of $size
+ $exists - allows retrieving only those documents in which a certain key is present or absent
+ $regex - specifies a regular expression that the value of the field must match

Searching arrays and the operators $in, $nin, $all

+ $in - defines an array of possible values and searches for the documents whose key value is in the array
+ $nin - defines an array of possible values and searches for the documents whose key value is not in this array
+ $all - similar to $in: it also defines an array of possible values, but requires the documents to contain the whole defined set of values

Usage examples:

[Back to contents](#mongodb)

## How do you delete a document in MongoDB?

To delete documents, MongoDB provides the remove method:

As a result, all found documents with name=Tom will be deleted.

[Back to contents](#mongodb)

[Interview questions](README.md)
