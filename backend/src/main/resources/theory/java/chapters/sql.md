[Interview questions](README.md)

# SQL
+ [What is _"SQL"_?](#what-is-sql)
+ [What SQL statements exist?](#what-sql-statements-exist)
+ [What does `NULL` mean in SQL?](#what-does-null-mean-in-sql)
+ [What is a _"temporary table"_? What is it used for?](#what-is-a-temporary-table-what-is-it-used-for)
+ [What is a _"view"_ and what is it used for?](#what-is-a-view-and-what-is-it-used-for)
+ [What is the general syntax of the `SELECT` statement?](#what-is-the-general-syntax-of-the-select-statement)
+ [What is `JOIN`?](#what-is-join)
+ [What types of `JOIN` exist?](#what-types-of-join-exist)
+ [Is it better to use `JOIN` or subqueries?](#is-it-better-to-use-join-or-subqueries)
+ [What is the `HAVING` clause used for?](#what-is-the-having-clause-used-for)
+ [What is the difference between `HAVING` and `WHERE`?](#what-is-the-difference-between-having-and-where)
+ [What is the `ORDER BY` clause used for?](#what-is-the-order-by-clause-used-for)
+ [What is the `GROUP BY` clause used for?](#what-is-the-group-by-clause-used-for)
+ [How does `GROUP BY` handle the `NULL` value?](#how-does-group-by-handle-the-null-value)
+ [What is the difference between `GROUP BY` and `DISTINCT`?](#what-is-the-difference-between-group-by-and-distinct)
+ [List the main aggregate functions.](#list-the-main-aggregate-functions)
+ [What is the difference between `COUNT(*)` and `COUNT({column})`?](#what-is-the-difference-between-count-and-countcolumn)
+ [What does the `EXISTS` operator do?](#what-does-the-exists-operator-do)
+ [What are the `IN`, `BETWEEN` and `LIKE` operators used for?](#what-are-the-in-between-and-like-operators-used-for)
+ [What is the `UNION` keyword used for?](#what-is-the-union-keyword-used-for)
+ [What data integrity constraints exist in SQL?](#what-data-integrity-constraints-exist-in-sql)
+ [What are the differences between the `PRIMARY` and `UNIQUE` constraints?](#what-are-the-differences-between-the-primary-and-unique-constraints)
+ [Can a value in a column with a `FOREIGN KEY` constraint be `NULL`?](#can-a-value-in-a-column-with-a-foreign-key-constraint-be-null)
+ [How do you create an index?](#how-do-you-create-an-index)
+ [What does the `MERGE` statement do?](#what-does-the-merge-statement-do)
+ [What is the difference between `DELETE` and `TRUNCATE`?](#what-is-the-difference-between-delete-and-truncate)
+ [What is a _"stored procedure"_?](#what-is-a-stored-procedure)
+ [What is a _"trigger"_?](#what-is-a-trigger)
+ [What is a _"cursor"_?](#what-is-a-cursor)
+ [Describe the difference between the `DATETIME` and `TIMESTAMP` data types.](#describe-the-difference-between-the-datetime-and-timestamp-data-types)
+ [For which numeric types is it not allowed to use addition/subtraction operations?](#for-which-numeric-types-is-it-not-allowed-to-use-additionsubtraction-operations)
+ [What is the purpose of the `PIVOT` and `UNPIVOT` operators in Transact-SQL?](#what-is-the-purpose-of-the-pivot-and-unpivot-operators-in-transact-sql)
+ [Tell about the main ranking functions in Transact-SQL.](#tell-about-the-main-ranking-functions-in-transact-sql)
+ [What are the `INTERSECT` and `EXCEPT` operators used for in Transact-SQL?](#what-are-the-intersect-and-except-operators-used-for-in-transact-sql)
+ [Write a query...](#write-a-query)

## What is _"SQL"_?
SQL, Structured Query Language - a formal non-procedural programming language used to create, modify and manage data in an arbitrary relational database controlled by the corresponding database management system (DBMS).

[Back to contents](#sql)

## What SQL statements exist?
__Data Definition Language (DDL) statements__:

+ `CREATE` creates a database object (a database, a table, a view, a user, etc.),
+ `ALTER` changes an object,
+ `DROP` deletes an object;

__Data Manipulation Language (DML) statements__:

+ `SELECT` selects data that satisfies the given conditions,
+ `INSERT` adds new data,
+ `UPDATE` changes existing data,
+ `DELETE` deletes data;

__Data Control Language (DCL) statements__:

+ `GRANT` gives a user (or group) permissions for certain operations on an object,
+ `REVOKE` withdraws previously granted permissions,
+ `DENY` sets a prohibition that takes precedence over a permission;

__Transaction Control Language (TCL) statements__:

+ `COMMIT` applies a transaction,
+ `ROLLBACK` rolls back all changes made within the context of the current transaction,
+ `SAVEPOINT` splits a transaction into smaller parts.

[Back to contents](#sql)

## What does `NULL` mean in SQL?
`NULL` is a special value (a pseudo-value) that can be stored in a field of a database table. NULL corresponds to the concept of an "empty field", that is, a "field that contains no value".

`NULL` means the absence of information or that the information is unknown. The value `NULL` is not a value in the full sense of the word: by definition it means the absence of a value and does not belong to any data type. Therefore `NULL` is not equal to the logical value `FALSE`, nor to an _empty string_, nor to `0`. When `NULL` is compared with any value, the result is `NULL`, not `FALSE` and not `0`. Moreover, `NULL` is not equal to `NULL`!

[Back to contents](#sql)

## What is a _"temporary table"_? What is it used for?
__A temporary table__ is a database object that is stored and managed by the database system on a temporary basis. Temporary tables can be local or global. They are used to save the results of a stored procedure call, to reduce the number of rows in joins, to aggregate data from different sources, or as a replacement for cursors and parameterized views.

[Back to contents](#sql)

## What is a _"view"_ and what is it used for?
__A view__ is a virtual table that represents the data of one or more tables in an alternative way.

In fact, a view is just the result of executing a `SELECT` statement, stored in a memory structure resembling an SQL table. Views work in queries and DML statements exactly like ordinary tables, but do not contain any data of their own. Views greatly extend the possibilities of data management. They are a way to give public access to some (but not all) of the information in a table.

[Back to contents](#sql)

## What is the general syntax of the `SELECT` statement?
`SELECT` is a DML operator of SQL that returns a data set (a selection) from the database that satisfies a given condition. It has the following structure:

```sql
SELECT 
       [DISTINCT | DISTINCTROW | ALL]
       select_expression,...
   FROM table_references
     [WHERE where_definition]
     [GROUP BY {unsigned_integer | column | formula}]
     [HAVING where_definition]
     [ORDER BY {unsigned_integer | column | formula} [ASC | DESC], ...]
```

[Back to contents](#sql)

## What is `JOIN`?
__JOIN__ is an SQL operator that implements the join operation of relational algebra. It is intended to select data from two tables and combine this data into one resulting set.

The features of the join operation are the following:

+ the schema of the resulting table includes the columns of both source tables (operand tables), that is, the schema of the result is a "concatenation" of the schemas of the operands;
+ each row of the resulting table is a "concatenation" of a row from one operand table with a row of the second operand table;
+ if it is necessary to join not two but several tables, the join operation is applied several times (sequentially).

```sql
SELECT
  field_name [,... n]
FROM
  Table1
  {INNER | {LEFT | RIGHT | FULL} OUTER | CROSS } JOIN
  Table2
    {ON <condition> | USING (field_name [,... n])}
```

[Back to contents](#sql)

## What types of `JOIN` exist?
__(INNER) JOIN__
The result of joining the tables is the records common to the left and right tables. The order of the tables does not matter for this operator, since it is symmetric.

__LEFT (OUTER) JOIN__
Selects all records of the first table and the corresponding records of the second table. If no records are found in the second table, an empty result (`NULL`) is substituted instead. The order of the tables matters for this operator, since it is not symmetric.

__RIGHT (OUTER) JOIN__
A `LEFT JOIN` with the operands placed in reverse order. The order of the tables matters for this operator, since it is not symmetric.

__FULL (OUTER) JOIN__
The result of joining the tables is all the records that are present in the tables. The order of the tables does not matter for this operator, since it is symmetric.

__CROSS JOIN (Cartesian product)__
When selecting, each row of one table is combined with each row of the second table, thus giving all possible combinations of rows of the two tables. The order of the tables does not matter for this operator, since it is symmetric.

[Back to contents](#sql)

## Is it better to use `JOIN` or subqueries?
It is usually better to use `JOIN`, since in most cases it is more understandable and is better optimized by the DBMS (although this cannot be guaranteed 100%). Also, `JOIN` has a noticeable advantage over subqueries when the `SELECT` list contains columns from more than one table.

Subqueries are better to use in cases when aggregate values must be calculated and used for comparisons in outer queries.

[Back to contents](#sql)

## What is the `HAVING` clause used for?
`HAVING` is used to filter the result of `GROUP BY` by given logical conditions.

[Back to contents](#sql)

## What is the difference between `HAVING` and `WHERE`?
The main difference between `WHERE` and `HAVING` is that `WHERE` first selects the rows, then groups them and calculates the aggregate functions (thus it selects the rows for which the aggregates are calculated), whereas `HAVING` selects the groups of rows after grouping and calculating the aggregate functions. As a consequence, a `WHERE` clause must not contain aggregate functions; it makes no sense to use aggregate functions to determine the rows for which aggregate functions are calculated. A `HAVING` clause, on the contrary, always contains aggregate functions. (Strictly speaking, you can write a `HAVING` clause without aggregates, but this is rarely useful. The same condition may work more efficiently at the `WHERE` stage.)

[Back to contents](#sql)

## What is the `ORDER BY` clause used for?
__ORDER BY__ sorts the output of a query according to the values of one or more selected columns. Multiple columns are sorted one within another. For each column it is possible to specify ascending `ASC` or descending `DESC` order. By default, ascending order is used.

[Back to contents](#sql)

## What is the `GROUP BY` clause used for?
`GROUP BY` is used to aggregate the records of the result by the given attributes.

[Back to contents](#sql)

## How does `GROUP BY` handle the `NULL` value?
When `GROUP BY` is used, all `NULL` values are considered equal.

[Back to contents](#sql)

## What is the difference between `GROUP BY` and `DISTINCT`?
`DISTINCT` specifies that only unique values of a column are used for calculations. `NULL` is counted as a separate value.
`GROUP BY` creates a separate group for all possible values (including the `NULL` value).

If you only need to remove duplicates, it is better to use `DISTINCT`; `GROUP BY` is better used to define groups of records to which aggregate functions can be applied.

[Back to contents](#sql)

## List the main aggregate functions.
__Aggregate functions__ are functions that take groups of values and reduce them to a single value.

SQL provides several aggregate functions:

`COUNT` - counts the records that satisfy the query condition;
`SUM` - calculates the arithmetic sum of all values of a column;
`AVG` - calculates the arithmetic mean of all values;
`MAX` - determines the largest of all selected values;
`MIN` - determines the smallest of all selected values.

[Back to contents](#sql)

## What is the difference between `COUNT(*)` and `COUNT({column})`?
`COUNT(*)` counts the number of records in the table, without ignoring `NULL` values, because this function operates on records, not on columns.

`COUNT({column})` counts the number of values in `{column}`. When counting the values of a column, this form of the `COUNT` function does not take `NULL` values into account.

[Back to contents](#sql)

## What does the `EXISTS` operator do?
`EXISTS` takes a subquery as an argument and evaluates to `TRUE` if the subquery returns any records, and `FALSE` if it does not.

[Back to contents](#sql)

## What are the `IN`, `BETWEEN` and `LIKE` operators used for?
`IN` - defines a set of values.

```sql 
SELECT * FROM Persons WHERE name IN ('Ivan','Petr','Pavel');
```

`BETWEEN` defines a range of values. Unlike `IN`, `BETWEEN` is sensitive to order: the first value in the clause must be the first in alphabetical or numeric order.

```sql 
SELECT * FROM Persons WHERE age BETWEEN 20 AND 25;
```

`LIKE` is applicable only to fields of type `CHAR` or `VARCHAR`, and it is used to find substrings. The condition uses _wildcards_ - special characters that can match something:

+ `_` replaces any single character. For example, `'b_t'` will match the words `'bat'` or `'bit'`, but will not match `'brat'`.

+ `%` replaces a sequence of any number of characters. For example, `'%p%t'` will match the words `'put'`, `'posit'`, or `'opt'`, but not `'spite'`.

```sql 
SELECT * FROM UNIVERSITY WHERE NAME LIKE '%o';
```

[Back to contents](#sql)

## What is the `UNION` keyword used for?
In the SQL language, the keyword `UNION` is used to combine the results of two SQL queries into a single table consisting of similar records. Both queries must return the same number of columns and compatible data types in the corresponding columns. It should be noted that `UNION` by itself does not guarantee the order of records. The records from the second query may appear at the beginning, at the end, or be mixed with the records from the first query. When a certain order is required, `ORDER BY` must be used.

[Back to contents](#sql)

## What data integrity constraints exist in SQL?
`PRIMARY KEY` - a set of fields (one or more) whose values form a unique combination and are used to identify a record in a table unambiguously. Only one such constraint can be created for a table. This constraint is used to ensure the integrity of the entity described by the table.

`CHECK` is used to restrict the set of values that can be placed in a given column. This constraint is used to ensure the integrity of the domain described by the tables in the database.

`UNIQUE` ensures the absence of duplicates in a column or a set of columns.

`FOREIGN KEY` protects against actions that could break the relationships between tables. A `FOREIGN KEY` in one table points to a `PRIMARY KEY` in another. Therefore this constraint aims to ensure that there are no `FOREIGN KEY` records that have no matching `PRIMARY KEY` records.

[Back to contents](#sql)

## What are the differences between the `PRIMARY` and `UNIQUE` constraints?
By default, the `PRIMARY` constraint creates a clustered index on the column, and `UNIQUE` creates a non-clustered index. Another difference is that `PRIMARY` does not allow `NULL` records, while `UNIQUE` allows one (and in some DBMSs several) `NULL` record.

[Back to contents](#sql)

## Can a value in a column with a `FOREIGN KEY` constraint be `NULL`?
It can, if the `NOT NULL` constraint is not applied to this column.

[Back to contents](#sql)

## How do you create an index?
An index can be created either with the `CREATE INDEX` statement:
```sql
CREATE INDEX index_name ON table_name (column_name)
```

or by specifying an integrity constraint in the form of a `UNIQUE` or `PRIMARY` key in the `CREATE TABLE` statement.

[Back to contents](#sql)

## What does the `MERGE` statement do?
`MERGE` allows merging the data of one table with the data of another table. During the merge a condition is checked, and if it is true, an `UPDATE` is performed, otherwise an `INSERT`. At the same time, it is not allowed to change, in the `UPDATE` section, the fields of the table by which the two tables are linked.

[Back to contents](#sql)

## What is the difference between `DELETE` and `TRUNCATE`?
`DELETE` is a DML statement that deletes the records of a table that satisfy the `WHERE` criterion; triggers, constraints, etc. are involved in this process.

`TRUNCATE` is a DDL statement (it drops the table and creates it again. Moreover, if there are `FOREIGN KEY` references to this table, or the table is used in replication, such a table cannot be recreated).

[Back to contents](#sql)

## What is a _"stored procedure"_?
__A stored procedure__ is a database object that is a set of SQL instructions stored on the server. Stored procedures are very similar to ordinary procedures of high-level languages: they can have input and output parameters and local variables, numerical calculations and operations on character data can be performed in them, and their results can be assigned to variables and parameters. Standard database operations (both DDL and DML) can be performed in stored procedures. In addition, loops and branches are possible in stored procedures, that is, they can use instructions that control the execution process.

Stored procedures make it possible to improve performance, extend programming capabilities, and support data security functions. In most DBMSs, the first time a stored procedure is run it is compiled (syntactic analysis is performed and a data access plan is generated), and afterwards it is processed faster.

[Back to contents](#sql)

## What is a _"trigger"_?
__A trigger__ is a special type of stored procedure that the user does not call directly, but whose execution is caused by an action that modifies data: adding, deleting or changing data in a given table of a relational database. Triggers are used to ensure data integrity and to implement complex business logic. A trigger is started by the server automatically, and all the data modifications it makes are considered to be executed within the transaction in which the action that triggered it was performed. Accordingly, if an error or a violation of data integrity is detected, this transaction may be rolled back.

The moment the trigger is started is determined with the keywords `BEFORE` (the trigger starts before the event associated with it) or `AFTER` (after the event). If a trigger is called before the event, it can change the record being modified by the event. Besides, triggers can be attached not to a table but to a view (VIEW). In this case they are used to implement the mechanism of an "updatable view". In this case the keywords `BEFORE` and `AFTER` only affect the order in which triggers are called, since the event itself (deletion, insertion or update) does not occur.

[Back to contents](#sql)

## What is a _"cursor"_?
__A cursor__ is a database object that allows applications to work with records "one at a time", rather than with a whole set at once, as is done in ordinary SQL commands.

The order of working with a cursor is as follows:

+ Declare the cursor (`DECLARE`)
+ Open the cursor (`OPEN`)
+ Fetch a record from the cursor (`FETCH`)
+ Process the record...
+ Close the cursor (`CLOSE`)
+ Deallocate the cursor reference (`DEALLOCATE`). When the last reference to the cursor is deallocated, SQL frees the data structures that make up the cursor.

[Back to contents](#sql)

## Describe the difference between the `DATETIME` and `TIMESTAMP` data types.
`DATETIME` is designed to store an integer: `YYYYMMDDHHMMSS`. This time does not depend on the time zone configured on the server.
Size: 8 bytes

`TIMESTAMP` stores a value equal to the number of seconds elapsed since midnight on January 1, 1970, in Coordinated Universal Time (UTC). When it is retrieved from the database, it is displayed taking the time zone into account. Size: 4 bytes

[Back to contents](#sql)

## For which numeric types is it not allowed to use addition/subtraction operations?
The numeric type `BIT` cannot be used as an operand of addition and subtraction operations.

[Back to contents](#sql)

## What is the purpose of the `PIVOT` and `UNPIVOT` operators in Transact-SQL?
`PIVOT` and `UNPIVOT` are non-standard relational operators supported by Transact-SQL.

The `PIVOT` operator rotates a table-valued expression, converting the unique values of one column of the expression into several output columns, and, if necessary, aggregates the remaining duplicate values of the column and displays them in the output. The `UNPIVOT` operator performs the reverse of `PIVOT`, converting the columns of a table-valued expression into the values of a column.

[Back to contents](#sql)

## Tell about the main ranking functions in Transact-SQL.
Ranking functions are functions that return a value for each record of a group in the resulting data set. In practice they can be used, for example, for simple numbering of a list, for building a rating, or for paging.

For example, suppose we have a data set of the following kind:

![ ](images/SQL/image.png)

`ROW_NUMBER` - a numbering function in Transact-SQL that simply returns the number of the record.

For example, the query 
```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       ROW_NUMBER() OVER(ORDER BY Marks) RowNumber
FROM ExamResult;
```
will return a data set of the following kind:

![ ](images/SQL/row_number-sql-rank-function.png)

And a query of the form
```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       ROW_NUMBER() OVER(ORDER BY Marks desc) RowNumber
FROM ExamResult;
```

will return the set

![ ](images/SQL/row_number-example.png)


`RANK` returns the rank of each record. In this case, unlike `ROW_NUMBER`, the values are analyzed, and if identical values are found, it returns the same rank and skips the next one.

For example:

```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       RANK() OVER(PARTITION BY Studentname ORDER BY Marks DESC) Rank
FROM ExamResult
ORDER BY Studentname, 
         Rank;
```

Result:

![ ](images/SQL/ranksql-rank-function.png)

Another example:

```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       RANK() OVER(ORDER BY Marks DESC) Rank
FROM ExamResult
ORDER BY Rank;
```

Result:

![ ](images/SQL/output-of-rank-function-for-similar-values.png)


`DENSE_RANK` also returns the rank of each record, but unlike `RANK`, when identical values are found it returns the rank without skipping the next one.

For example:

```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       DENSE_RANK() OVER(ORDER BY Marks DESC) Rank
FROM ExamResult
ORDER BY Rank;
```

Result:

![ ](images/SQL/dense_ranksql-rank-function.png)

Another example:

```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       DENSE_RANK() OVER(PARTITION BY Subject ORDER BY Marks DESC) Rank
FROM ExamResult
ORDER BY Studentname, 
         Rank;
```

Result:

![ ](images/SQL/output-of-dense_rank-function.png)

And finally, let's demonstrate the difference between `DENSE_RANK` and `RANK`:

```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       RANK() OVER(PARTITION BY StudentName ORDER BY Marks ) Rank
FROM ExamResult
ORDER BY Studentname, 
         Rank;
```


```sql
SELECT Studentname, 
       Subject, 
       Marks, 
       DENSE_RANK() OVER(PARTITION BY StudentName ORDER BY Marks ) Rank
FROM ExamResult
ORDER BY Studentname, 
         Rank;
```

![ ](images/SQL/difference-between-rank-and-dense_rank.png)

![ ](images/SQL/difference-between-rank-and-dense_rank-functio.png)


`NTILE` - a Transact-SQL function that divides the result set into groups according to a certain column.

For example:

```sql
SELECT *, 
       NTILE(2) OVER(
       ORDER BY Marks DESC) Rank
FROM ExamResult
ORDER BY rank;
```

Result:

![ ](images/SQL/ntilen-sql-rank-function.png)

Example 2:

```sql
SELECT *, 
       NTILE(3) OVER(
       ORDER BY Marks DESC) Rank
FROM ExamResult
ORDER BY rank;
```

Result:

![ ](images/SQL/ntilen-function-with-partition.png)

Example 3:

```sql
SELECT *, 
       NTILE(2) OVER(PARTITION  BY subject ORDER BY Marks DESC) Rank
FROM ExamResult
ORDER BY subject, rank;
```

Result:

![ ](images/SQL/output-of-ntilen-function-with-partition.png)

[Back to contents](#sql)

## What are the `INTERSECT` and `EXCEPT` operators used for in Transact-SQL?
The `EXCEPT` operator returns the unique records from the left input query that are not output by the right input query.

The `INTERSECT` operator returns the unique records output by both the left and the right input queries.

[Back to contents](#sql)

## Write a query...
```sql
CREATE TABLE table ( 
  id BIGINT(20) NOT NULL AUTO_INCREMENT, 
  created TIMESTAMP NOT NULL DEFAULT 0,
  PRIMARY KEY (id) 
);
```

It is required to write a query that returns the maximum value of `id` and the value of `created` for this `id`:

```sql
SELECT id, created FROM table where id = (SELECT MAX(id) FROM table);
```

---

```sql
CREATE TABLE track_downloads ( 
  download_id BIGINT(20) NOT NULL AUTO_INCREMENT, 
  track_id INT NOT NULL, 
  user_id BIGINT(20) NOT NULL, 
  download_time TIMESTAMP NOT NULL DEFAULT 0, 
  PRIMARY KEY (download_id) 
);
```

Write an SQL query that returns all pairs `(download_count, user_count)` satisfying the following condition: `user_count` is the total non-zero number of users who made exactly `download_count` downloads on `November 19, 2010`:

```sql
SELECT DISTINCT download_count, COUNT(*) AS user_count 
FROM ( 
    SELECT COUNT(*) AS download_count  
    FROM track_downloads WHERE download_time="2010-11-19" 
    GROUP BY user_id)  
AS download_count
GROUP BY download_count; 
```

[Back to contents](#sql)

# Sources
+ [Wikipedia](https://ru.wikipedia.org/wiki/SQL)
+ [Quizful](http://www.quizful.net/interview/sql)

[Interview questions](README.md)

