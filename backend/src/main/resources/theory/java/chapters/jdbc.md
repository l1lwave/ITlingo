[Interview questions](README.md)

# JDBC
+ [What is _JDBC_?](#what-is-jdbc)
+ [What are the advantages of using JDBC?](#what-are-the-advantages-of-using-jdbc)
+ [What is a JDBC URL?](#what-is-a-jdbc-url)
+ [What parts does JDBC consist of?](#what-parts-does-jdbc-consist-of)
+ [List the main classes and interfaces of JDBC.](#list-the-main-classes-and-interfaces-of-jdbc)
+ [Describe the main stages of working with a database using JDBC.](#describe-the-main-stages-of-working-with-a-database-using-jdbc)
+ [List the main data types used in JDBC. How are they related to Java types?](#list-the-main-data-types-used-in-jdbc-how-are-they-related-to-java-types)
+ [How do you register a JDBC driver?](#how-do-you-register-a-jdbc-driver)
+ [How do you establish a connection to a database?](#how-do-you-establish-a-connection-to-a-database)
+ [What transaction isolation levels are supported in JDBC?](#what-transaction-isolation-levels-are-supported-in-jdbc)
+ [What are database queries formed with?](#what-are-database-queries-formed-with)
+ [How does `Statement` differ from `PreparedStatement`?](#how-does-statement-differ-from-preparedstatement)
+ [How is a query to the database executed and the results processed?](#how-is-a-query-to-the-database-executed-and-the-results-processed)
+ [How do you call a stored procedure?](#how-do-you-call-a-stored-procedure)
+ [How do you close a database connection?](#how-do-you-close-a-database-connection)

## What is _JDBC_?
__JDBC, Java DataBase Connectivity__ - an industry standard for the interaction of Java applications with various DBMSs. It is implemented as the package `java.sql`, which is part of Java SE.

JDBC is based on the concept of drivers, which make it possible to obtain a connection to a database by a specially formatted URL. When loaded, a driver registers itself in the system and is then called automatically when the program requests a URL containing the protocol for which this driver is responsible.

[Back to contents](#jdbc)

## What are the advantages of using JDBC?
The advantages of JDBC are considered to be:

+ Ease of development: the developer may not know the specifics of the database he works with;
+ The code practically does not change if the company switches to another database (the number of changes depends solely on the differences between the SQL dialects);
+ There is no need to install an additional client program;
+ One can connect to any database through an easily written URL.

[Back to contents](#jdbc)

## What is a JDBC URL?
__JDBC URL__ consists of:

+ `<protocol>:` (the protocol) - always `jdbc:`.
+ `<subprotocol>:` (the subprotocol) - the name of the driver or the name of the database connection mechanism. A subprotocol may be supported by one or several drivers. The most obvious example of a subprotocol is "odbc", reserved for URLs that denote the name of an ODBC data source. If it is necessary to use a naming service (i.e. the database name in the JDBC URL will not be a valid database name), the naming service can act as the subprotocol.
+ `<subname>` (the subname) - the identifier of the database. The value of the subname may vary depending on the subprotocol, and may also have a sub-subname with syntax defined by the driver developer. The purpose of the subname is to provide all the information needed to find the database. For example, if the database is on the Internet, the subname of the JDBC URL must include a network address following the convention: `//<hostname>:<port>/<subsubname>`.

Example of a JDBC URL for connecting to the MySQL database "Test" located at localhost and listening for connections on port 3306: `jdbc:mysql://localhost:3306/Test`

[Back to contents](#jdbc)

## What parts does JDBC consist of?
JDBC consists of two parts:

+ __JDBC API__, which contains a set of classes and interfaces that define access to databases. These classes and methods are declared in two packages - `java.sql` and `javax.sql`;
+ __JDBC driver__, a component specific to each database.

JDBC converts API-level calls into the "native" commands of a particular database server.

[Back to contents](#jdbc)

## List the main classes and interfaces of JDBC.
+ `java.sql.DriverManager` - allows loading and registering the necessary JDBC driver, and then obtaining a connection to the database.

+ `javax.sql.DataSource` - solves the same tasks as _DriverManager_, but in a more convenient and universal way. There are also `javax.sql.ConnectionPoolDataSource` and `javax.sql.XADataSource`, whose task is to provide support for a connection pool.

+ `java.sql.Connection` - provides the formation of queries to the data source and transaction management. The interfaces `javax.sql.PooledConnection` and `javax.sql.XAConnection` are also provided.

+ `java.sql.Statement`, `java.sql.PreparedStatement` and `java.sql.CallableStatement` - these interfaces allow sending a query to the data source.

+ `java.sql.ResultSet` - declares methods that allow moving through a data set and reading the values of individual fields in the current record.

+ `java.sql.ResultSetMetaData` - allows obtaining information about the structure of a data set.

+ `java.sql.DatabaseMetaData` - allows obtaining information about the structure of the data source.

[Back to contents](#jdbc)

## List the main data types used in JDBC. How are they related to Java types?

| JDBC Type | Java Object Type |
|---------------:|---------------------------|
| __CHAR__ | `String` |
| __VARCHAR__ | `String` |
| __LONGVARCHAR__ | `String` |
| __NUMERIC__ | `java.math.BigDecimal` |
| __DECIMAL__ | `java.math.BigDecimal` |
| __BIT__ | `Boolean` |
| __TINYINT__ | `Integer` |
| __SMALLINT__ | `Integer` |
| __INTEGER__ | `Integer` |
| __BIGINT__ | `Long` |
| __REAL__ | `Float` |
| __FLOAT__ | `Double` |
| __DOUBLE__ | `Double` |
| __BINARY__ | `byte[]` |
| __VARBINARY__ | `byte[]` |
| __LONGVARBINARY__ | `byte[]` |
| __DATE__ | `java.sql.Date` |
| __TIME__ | `java.sql.Time` |
| __TIMESTAMP__ | `java.sql.Timestamp` |
| __CLOB__ | `Clob` |
| __BLOB__ | `Blob` |
| __ARRAY__ | `Array` |
| __STRUCT__ | `Struct`|
| __REF__ | `Ref` |
| __DISTINCT__ | mapping of the underlying type |
| __JAVA_OBJECT__ | Java base class |

[Back to contents](#jdbc)

## Describe the main stages of working with a database using JDBC.
+ Registering the drivers;
+ Establishing a connection to the database;
+ Creating the query(ies) to the database;
+ Executing the query(ies) to the database;
+ Processing the result(s);
+ Closing the connection to the database.

[Back to contents](#jdbc)

## How do you register a JDBC driver?
The driver can be registered in several ways:

+ `java.sql.DriverManager.registerDriver(%driver class object%)`.

+ `Class.forName("fully qualified driver class name").newInstance()`.

+ `Class.forName("fully qualified driver class name")`;

[Back to contents](#jdbc)

## How do you establish a connection to a database?
To establish a connection to a database, the static call `java.sql.DriverManager.getConnection(...)` is used.

The following can be passed as a parameter:

+ the database URL
```java
static Connection getConnection(String url)
```

+ the database URL and a set of properties for initialization
```java
static Connection getConnection(String url, Properties info)
```

+ the database URL, user name and password
```java
static Connection getConnection(String url, String user, String password)
```

As a result of the call, a connection to the database is established and an object of the class `java.sql.Connection` is created - a kind of "session" within whose context all further work with the database will take place.

[Back to contents](#jdbc)

## What transaction isolation levels are supported in JDBC?
__Transaction isolation level__ is a value that determines the level at which inconsistent data is allowed in a transaction, that is, the degree to which one transaction is isolated from another. A higher isolation level increases the accuracy of data, but may reduce the number of transactions that can be executed in parallel. On the other hand, a lower isolation level allows more parallel transactions, but reduces the accuracy of data.

While using transactions, to ensure data integrity, the DBMS uses locks to block other access to the data participating in the transaction. Such locks are necessary to prevent:

+ _dirty read_ - reading data added or changed by a transaction that will later not be confirmed (will be rolled back);

+ _non-repeatable read_ - when data is read again within the same transaction, the previously read data turns out to have been changed;

+ _phantom reads_ - a situation where, when a read is repeated within one transaction, the same selection gives a different set of rows.

The transaction isolation levels are defined as constants of the interface `java.sql.Connection`:

+ `TRANSACTION_NONE` - the driver does not support transactions;

+ `TRANSACTION_READ_UNCOMMITTED` - allows transactions to see uncommitted changes of data: allows dirty, non-repeatable and phantom reads;

+ `TRANSACTION_READ_COMMITTED` - any change made in a transaction is not visible outside of it until it is committed: prevents dirty reads, but allows non-repeatable and phantom reads;

+ `TRANSACTION_REPEATABLE_READ` - prohibits dirty and non-repeatable reads; phantom reads are allowed;

+ `TRANSACTION_SERIALIZABLE` - dirty, non-repeatable and phantom reads are prohibited.

> __NB!__ The database server may not support all isolation levels. The interface `java.sql.DatabaseMetaData` provides information about the transaction isolation levels supported by the given DBMS.

The isolation level used by the DBMS can be set with the method `setTransactionIsolation()` of the object `java.sql.Connection`. Information about the isolation level in use can be obtained with the method `getTransactionIsolation()`.

[Back to contents](#jdbc)

## What are database queries formed with?

Three interfaces are used in Java to execute queries to a database:

+ `java.sql.Statement` - for SQL statements without parameters;
+ `java.sql.PreparedStatement` - for SQL statements with parameters and for frequently executed statements;
+ `java.sql.CallableStatement` - for executing procedures stored in the database.

The objects implementing the interfaces are created with methods of the object `java.sql.Connection`:

+ `java.sql.Connection.createStatement()` returns a _Statement_ object;
+ `java.sql.Connection.prepareStatement()` returns a _PreparedStatement_ object;
+ `java.sql.Connection.prepareCall()` returns a _CallableStatement_ object;

[Back to contents](#jdbc)

## How does `Statement` differ from `PreparedStatement`?
+ __Statement__: used for simple cases of a query without parameters.
+ __PreparedStatement__: precompiles a query that may contain input parameters and can be executed several times with different sets of these parameters.

Before execution, the DBMS parses each query, optimizes it and creates a "query plan" for its execution. If the same query is executed several times, the DBMS is able to cache its execution plan and not perform the parsing and optimization steps again. Because of this, the query runs faster.

In summary: _PreparedStatement_ compares favorably with _Statement_ in that, when reused with one or several sets of parameters, it gives the advantages of a precompiled and cached query, while also helping to avoid SQL Injection.

[Back to contents](#jdbc)

## How is a query to the database executed and the results processed?
Queries are executed by calling the methods of an object implementing the interface `java.sql.Statement`:

+ __`executeQuery()`__ - for queries whose result is a single set of values, for example `SELECT` queries. The result of the execution is an object of the class `java.sql.ResultSet`;

+ __`executeUpdate()`__ - for executing `INSERT`, `UPDATE` or `DELETE` statements, as well as for _DDL (Data Definition Language)_ statements. The method returns an integer showing how many records were modified;

+ __`execute()`__ - executes SQL commands that may return different results. For example, it can be used for the `CREATE TABLE` operation. Returns `true` if the first result contains a _ResultSet_, and `false` if the first result is the number of modified records or there is no result. To get the first result, you need to call the method `getResultSet()` or `getUpdateCount()`. The remaining results are available through the call to `getMoreResults()`, which can be called repeatedly if necessary.

An object with the interface `java.sql.ResultSet` holds the result of a query to the database - a certain set of data, inside which there is a cursor pointing to one of the elements of the data set - the current record.

Using the cursor, you can move through the data set with the method `next()`.

> __NB!__ Immediately after obtaining a data set, its cursor is positioned before the first record, and to make it the current one you need to call the method `next()`.

The contents of the fields of the current record are available through calls to the methods `getInt()`, `getFloat()`, `getString()`, `getDate()` and similar ones.

[Back to contents](#jdbc)

## How do you call a stored procedure?
__Stored procedures__ are a named set of SQL statements stored on the server. Such a procedure can be called from a Java class by calling the methods of an object implementing the interface `java.sql.Statement`.

The choice of object depends on the characteristics of the stored procedure:

+ without parameters → `Statement`
+ with input parameters → `PreparedStatement`
+ with input and output parameters → `CallableStatement`

> If it is not known how the stored procedure was defined, information about it (for example, the names and types of its parameters) can be obtained with the methods of `java.sql.DatabaseMetaData`, which provide information about the structure of the data source.

Example of calling a stored procedure with input and output parameters:

```java
public void runStoredProcedure(final Connection connection) throws Exception {
    // describe the stored procedure
    String procedure = "{ call procedureExample(?, ?, ?) }";
    
    // prepare the query
    CallableStatement cs = connection.prepareCall(procedure);
    
    // set the input parameters
    cs.setString(1, "abcd");
    cs.setBoolean(2, true);
    cs.setInt(3, 10);
    
    // describe the output parameters
    cs.registerOutParameter(1, java.sql.Types.VARCHAR);
    cs.registerOutParameter(2, java.sql.Types.INTEGER);
    
    // start the execution of the stored procedure
    cs.execute();
    
    // get the results
    String parameter1 = cs.getString(1);
    int parameter2 = cs.getInt(2);
    
    // finish working with the query
    cs.close();
}
```

[Back to contents](#jdbc)

## How do you close a database connection?
A connection to the database is closed by calling the method `close()` of the corresponding `java.sql.Connection` object, or by using the try-with-resources mechanism when creating such an object, which appeared in Java 7.

> __NB!__ All the statements created by this connection must be closed beforehand.

[Back to contents](#jdbc)

# Sources
+ [Wikipedia - JDBC](https://ru.wikipedia.org/wiki/Java_Database_Connectivity)
+ [IBM developerWorks®](http://www.ibm.com/developerworks/ru/library/dm-1209storedprocedures/)
+ [Documentation for the java.sql package](https://docs.oracle.com/javase/7/docs/api/java/sql/package-summary.html)
+ [Wikipedia - Transaction isolation level](https://ru.wikipedia.org/wiki/Уровень_изолированности_транзакций)

[Interview questions](README.md)
