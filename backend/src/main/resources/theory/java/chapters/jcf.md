[Interview questions](README.md)

# Java Collections Framework
+ [What is a _"collection"_?](#what-is-a-collection)
+ [Name the main JCF interfaces and their implementations.](#name-the-main-jcf-interfaces-and-their-implementations)
+ [Arrange the following interfaces in a hierarchy: `List`, `Set`, `Map`, `SortedSet`, `SortedMap`, `Collection`, `Iterable`, `Iterator`, `NavigableSet`, `NavigableMap`.](#arrange-the-following-interfaces-in-a-hierarchy-list-set-map-sortedset-sortedmap-collection-iterable-iterator-navigableset-navigablemap)
+ [Why is `Map` not a `Collection`, while `List` and `Set` are `Collection`?](#why-is-map-not-a-collection-while-list-and-set-are-collection)
+ [What is the difference between the classes `java.util.Collection` and `java.util.Collections`?](#what-is-the-difference-between-the-classes-javautilcollection-and-javautilcollections)
+ [What is "fail-fast behavior"?](#what-is-fail-fast-behavior)
+ [What is the difference between fail-fast and fail-safe?](#what-is-the-difference-between-fail-fast-and-fail-safe)
+ [Give examples of iterators that implement fail-safe behavior.](#give-examples-of-iterators-that-implement-fail-safe-behavior)
+ [How do `Enumeration` and `Iterator` differ?](#how-do-enumeration-and-iterator-differ)
+ [How are `Iterable` and `Iterator` related?](#how-are-iterable-and-iterator-related)
+ [How are `Iterable`, `Iterator` and "for-each" related?](#how-are-iterable-iterator-and-for-each-related)
+ [Compare `Iterator` and `ListIterator`.](#compare-iterator-and-listiterator)
+ [What happens when `Iterator.next()` is called without a prior call to `Iterator.hasNext()`?](#what-happens-when-iteratornext-is-called-without-a-prior-call-to-iteratorhasnext)
+ [How many elements will be skipped if `Iterator.next()` is called after 10 calls to `Iterator.hasNext()`?](#how-many-elements-will-be-skipped-if-iteratornext-is-called-after-10-calls-to-iteratorhasnext)
+ [How does a collection behave when `iterator.remove()` is called?](#how-does-a-collection-behave-when-iteratorremove-is-called)
+ [How does an already created iterator for `collection` behave when `collection.remove()` is called?](#how-does-an-already-created-iterator-for-collection-behave-when-collectionremove-is-called)
+ [How do you avoid `ConcurrentModificationException` while iterating over a collection?](#how-do-you-avoid-concurrentmodificationexception-while-iterating-over-a-collection)
+ [Which collection implements the FIFO service discipline?](#which-collection-implements-the-fifo-service-discipline)
+ [Which collection implements the FILO service discipline?](#which-collection-implements-the-filo-service-discipline)
+ [How does `ArrayList` differ from `Vector`?](#how-does-arraylist-differ-from-vector)
+ [Why was `ArrayList` added if `Vector` already existed?](#why-was-arraylist-added-if-vector-already-existed)
+ [How does `ArrayList` differ from `LinkedList`? When is each one better?](#how-does-arraylist-differ-from-linkedlist-when-is-each-one-better)
+ [Which is faster, `ArrayList` or `LinkedList`?](#which-is-faster-arraylist-or-linkedlist)
+ [What is the worst-case time of `contains()` for an element that is in a `LinkedList`?](#what-is-the-worst-case-time-of-contains-for-an-element-that-is-in-a-linkedlist)
+ [What is the worst-case time of `contains()` for an element that is in an `ArrayList`?](#what-is-the-worst-case-time-of-contains-for-an-element-that-is-in-an-arraylist)
+ [What is the worst-case time of `add()` for `LinkedList`?](#what-is-the-worst-case-time-of-add-for-linkedlist)
+ [What is the worst-case time of `add()` for `ArrayList`?](#what-is-the-worst-case-time-of-add-for-arraylist)
+ [You need to add 1 million elements. Which structure do you use?](#you-need-to-add-1-million-elements-which-structure-do-you-use)
+ [How are elements removed from an `ArrayList`? How does the size of the `ArrayList` change in this case?](#how-are-elements-removed-from-an-arraylist-how-does-the-size-of-the-arraylist-change-in-this-case)
+ [Propose an efficient algorithm for removing several adjacent elements from the middle of a list implemented by `ArrayList`.](#propose-an-efficient-algorithm-for-removing-several-adjacent-elements-from-the-middle-of-a-list-implemented-by-arraylist)
+ [How much additional memory is needed when calling `ArrayList.add()`?](#how-much-additional-memory-is-needed-when-calling-arraylistadd)
+ [How much additional memory is allocated when calling `LinkedList.add()`?](#how-much-additional-memory-is-allocated-when-calling-linkedlistadd)
+ [Estimate the memory needed to store one primitive `byte` in a `LinkedList`.](#estimate-the-memory-needed-to-store-one-primitive-byte-in-a-linkedlist)
+ [Estimate the memory needed to store one primitive `byte` in an `ArrayList`.](#estimate-the-memory-needed-to-store-one-primitive-byte-in-an-arraylist)
+ [For `ArrayList` or `LinkedList`, is inserting an element in the middle (`list.add(list.size()/2, newElement)`) slower?](#for-arraylist-or-linkedlist-is-inserting-an-element-in-the-middle-listaddlistsize2-newelement-slower)
+ [The `ArrayList` class has the fields `Object[] elementData` and `int size`. Why store `size` separately if `elementData.length` is always available?](#the-arraylist-class-has-the-fields-object-elementdata-and-int-size-why-store-size-separately-if-elementdatalength-is-always-available)
+ [Compare the `Queue` and `Deque` interfaces.](#compare-the-queue-and-deque-interfaces)
+ [Which extends which: does `Queue` extend `Deque`, or `Deque` extend `Queue`?](#which-extends-which-does-queue-extend-deque-or-deque-extend-queue)
+ [Why does `LinkedList` implement both `List` and `Deque`?](#why-does-linkedlist-implement-both-list-and-deque)
+ [Is `LinkedList` a singly, doubly or quadruply linked list?](#is-linkedlist-a-singly-doubly-or-quadruply-linked-list)
+ [How do you iterate over the elements of a `LinkedList` in reverse order without using the slow `get(index)`?](#how-do-you-iterate-over-the-elements-of-a-linkedlist-in-reverse-order-without-using-the-slow-getindex)
+ [What does `PriorityQueue` allow you to do?](#what-does-priorityqueue-allow-you-to-do)
+ [`Stack` is considered "obsolete". What is it recommended to be replaced with? Why?](#stack-is-considered-obsolete-what-is-it-recommended-to-be-replaced-with-why)
+ [Why do we need `HashMap` if there is `Hashtable`?](#why-do-we-need-hashmap-if-there-is-hashtable)
+ [What is the difference between `HashMap` and `IdentityHashMap`? What is `IdentityHashMap` for?](#what-is-the-difference-between-hashmap-and-identityhashmap-what-is-identityhashmap-for)
+ [What is the difference between `HashMap` and `WeakHashMap`? What is `WeakHashMap` used for?](#what-is-the-difference-between-hashmap-and-weakhashmap-what-is-weakhashmap-used-for)
+ [`WeakHashMap` uses WeakReferences. Why not create a `SoftHashMap` on SoftReferences?](#weakhashmap-uses-weakreferences-why-not-create-a-softhashmap-on-softreferences)
+ [`WeakHashMap` uses WeakReferences. Why not create a `PhantomHashMap` on PhantomReferences?](#weakhashmap-uses-weakreferences-why-not-create-a-phantomhashmap-on-phantomreferences)
+ [What does `LinkedHashMap` inherit from `LinkedList`, and what from `HashMap`?](#what-does-linkedhashmap-inherit-from-linkedlist-and-what-from-hashmap)
+ [In what way does the "sortedness" of `SortedMap` show itself, besides `toString()` printing all elements in order?](#in-what-way-does-the-sortedness-of-sortedmap-show-itself-besides-tostring-printing-all-elements-in-order)
+ [How is `HashMap` organized?](#how-is-hashmap-organized)
+ [According to Knuth and Cormen, there are two main implementations of a hash table: open addressing and chaining. How is `HashMap` implemented? Why, in your opinion, was this implementation chosen? What are the pros and cons of each approach?](#according-to-knuth-and-cormen-there-are-two-main-implementations-of-a-hash-table-open-addressing-and-chaining-how-is-hashmap-implemented-why-in-your-opinion-was-this-implementation-chosen-what-are-the-pros-and-cons-of-each-approach)
+ [How does `HashMap` behave when two elements are put into it with keys that have the same `hashCode()` but for which `equals()` returns false?](#how-does-hashmap-behave-when-two-elements-are-put-into-it-with-keys-that-have-the-same-hashcode-but-for-which-equals-returns-false)
+ [What is the initial number of buckets in `HashMap`?](#what-is-the-initial-number-of-buckets-in-hashmap)
+ [What is the time complexity of operations on elements of `HashMap`? Does `HashMap` guarantee the stated complexity of element lookup?](#what-is-the-time-complexity-of-operations-on-elements-of-hashmap-does-hashmap-guarantee-the-stated-complexity-of-element-lookup)
+ [Is it possible for `HashMap` to degenerate into a list even with keys that have different `hashCode()` values?](#is-it-possible-for-hashmap-to-degenerate-into-a-list-even-with-keys-that-have-different-hashcode-values)
+ [In what case can an element be lost in `HashMap`?](#in-what-case-can-an-element-be-lost-in-hashmap)
+ [Why can't `byte[]` be used as a key in `HashMap`?](#why-cant-byte-be-used-as-a-key-in-hashmap)
+ [What is the role of `equals()` and `hashCode()` in `HashMap`?](#what-is-the-role-of-equals-and-hashcode-in-hashmap)
+ [What is the maximum number of `hashCode()` values?](#what-is-the-maximum-number-of-hashcode-values)
+ [What is the worst-case time of `get(key)` for a key that is NOT in `HashMap`?](#what-is-the-worst-case-time-of-getkey-for-a-key-that-is-not-in-hashmap)
+ [What is the worst-case time of `get(key)` for a key that IS in `HashMap`?](#what-is-the-worst-case-time-of-getkey-for-a-key-that-is-in-hashmap)
+ [Although a key in `HashMap` is not required to implement `Comparable`, why can a bucket chain always be converted into a red-black tree?](#although-a-key-in-hashmap-is-not-required-to-implement-comparable-why-can-a-bucket-chain-always-be-converted-into-a-red-black-tree)
+ [How many transitions occur when calling `HashMap.get(key)` for a key that is in the table?](#how-many-transitions-occur-when-calling-hashmapgetkey-for-a-key-that-is-in-the-table)
+ [How many new objects are created when you add a new element to `HashMap`?](#how-many-new-objects-are-created-when-you-add-a-new-element-to-hashmap)
+ [How and when does the number of buckets in `HashMap` increase?](#how-and-when-does-the-number-of-buckets-in-hashmap-increase)
+ [Explain the meaning of the parameters of the constructor `HashMap(int initialCapacity, float loadFactor)`.](#explain-the-meaning-of-the-parameters-of-the-constructor-hashmapint-initialcapacity-float-loadfactor)
+ [Will `HashMap` work if all added keys have the same `hashCode()`?](#will-hashmap-work-if-all-added-keys-have-the-same-hashcode)
+ [How do you iterate over all keys of a `Map`?](#how-do-you-iterate-over-all-keys-of-a-map)
+ [How do you iterate over all values of a `Map`?](#how-do-you-iterate-over-all-values-of-a-map)
+ [How do you iterate over all key-value pairs in a `Map`?](#how-do-you-iterate-over-all-key-value-pairs-in-a-map)
+ [What are the differences between `TreeSet` and `HashSet`?](#what-are-the-differences-between-treeset-and-hashset)
+ [What happens if elements are added to `TreeSet` in ascending order?](#what-happens-if-elements-are-added-to-treeset-in-ascending-order)
+ [How does `LinkedHashSet` differ from `HashSet`?](#how-does-linkedhashset-differ-from-hashset)
+ [There is a special class `java.util.EnumSet` for `Enum`. Why? What did the authors dislike about `HashSet` or `TreeSet`?](#there-is-a-special-class-javautilenumset-for-enum-why-what-did-the-authors-dislike-about-hashset-or-treeset)
+ [What are the ways to iterate over the elements of a list?](#what-are-the-ways-to-iterate-over-the-elements-of-a-list)
+ [How can you get synchronized objects of the standard collections?](#how-can-you-get-synchronized-objects-of-the-standard-collections)
+ [How do you get a read-only collection?](#how-do-you-get-a-read-only-collection)
+ [Write a single-threaded program that makes a collection throw `ConcurrentModificationException`.](#write-a-single-threaded-program-that-makes-a-collection-throw-concurrentmodificationexception)
+ [Give an example of a collection that throws `UnsupportedOperationException`.](#give-an-example-of-a-collection-that-throws-unsupportedoperationexception)
+ [Implement the symmetric difference of two collections using `Collection` methods (`addAll(...)`, `removeAll(...)`, `retainAll(...)`).](#implement-the-symmetric-difference-of-two-collections-using-collection-methods-addall-removeall-retainall)
+ [How, using `LinkedHashMap`, can you make a cache with an "invalidation policy"?](#how-using-linkedhashmap-can-you-make-a-cache-with-an-invalidation-policy)
+ [How do you copy the elements of any `collection` into an array in one line?](#how-do-you-copy-the-elements-of-any-collection-into-an-array-in-one-line)
+ [How do you get, from a `List` in one call, a `List` with all elements except the first 3 and the last 3?](#how-do-you-get-from-a-list-in-one-call-a-list-with-all-elements-except-the-first-3-and-the-last-3)
+ [How do you convert a `HashSet` to an `ArrayList` in one line?](#how-do-you-convert-a-hashset-to-an-arraylist-in-one-line)
+ [How do you convert an `ArrayList` to a `HashSet` in one line?](#how-do-you-convert-an-arraylist-to-a-hashset-in-one-line)
+ [Make a `HashSet` from the keys of a `HashMap`.](#make-a-hashset-from-the-keys-of-a-hashmap)
+ [Make a `HashMap` from a `HashSet<Map.Entry<K, V>>`.](#make-a-hashmap-from-a-hashsetmapentryk-v)

## What is a _"collection"_?
A _"collection"_ is a data structure, a set of some objects. The data (the objects in the set) can be numbers, strings, objects of user-defined classes, and so on.

[Back to contents](#java-collections-framework)

## Name the main JCF interfaces and their implementations.
At the top of the hierarchy of the Java Collections Framework there are 2 interfaces: `Collection` and `Map`. These interfaces split all collections of the framework into two groups by the way they store data: simple sequential sets of elements and sets of "key-value" pairs, respectively.

The `Collection` interface is extended by the following interfaces:

+ `List` is a collection that allows duplicate values. Implementations:
    + `ArrayList` encapsulates a regular array whose length grows automatically when new elements are added. The elements of such a collection are numbered starting from zero and can be accessed by index.
    + `LinkedList` (a doubly linked list) consists of nodes, each of which holds the data itself and two references: to the next and to the previous node.
    + `Vector` is a dynamic array of objects whose methods are synchronized.
    + `Stack` is an implementation of a LIFO (last-in-first-out) stack.
+ `Set` describes an unordered collection that contains no duplicate elements. Implementations:
    + `HashSet` uses a `HashMap` to store the data. The added element is used as the key, and a dummy `Object` is used as the value. Because of the implementation details, the order of elements is not guaranteed when adding.
    + `LinkedHashSet` guarantees that the iteration order of the collection is the same as the order in which the elements were added.
    + `TreeSet` lets you control the order of elements with a `Comparator` object, or stores elements using "natural ordering".
+ `Queue` is intended for storing elements with a predefined insertion and removal order, FIFO (first-in-first-out):
    + `PriorityQueue` lets you control the order of elements with a `Comparator` object, or stores elements using "natural ordering".
    + `ArrayDeque` is an implementation of the `Deque` interface, which extends the `Queue` interface with methods that allow building a LIFO (last-in-first-out) structure.

The `Map` interface is implemented by the following classes:

+ `Hashtable` is a hash table whose methods are synchronized. It does not allow `null` as a value or a key and is not ordered.
+ `HashMap` is a hash table. It allows `null` as a value or a key and is not ordered.
+ `LinkedHashMap` is an ordered implementation of a hash table.
+ `TreeMap` is an implementation based on red-black trees. It is ordered and lets you control the order of elements with a `Comparator` object, or stores elements using "natural ordering".
+ `WeakHashMap` is a hash table implementation organized with _weak references_ for keys (the garbage collector will automatically remove an element from the collection at the next garbage collection if there are no strong references to its key).

[Back to contents](#java-collections-framework)

## Arrange the following interfaces in a hierarchy: `List`, `Set`, `Map`, `SortedSet`, `SortedMap`, `Collection`, `Iterable`, `Iterator`, `NavigableSet`, `NavigableMap`.
+ `Iterable`
    + `Collection`
        + `List`
        + `Set`
            + `SortedSet`
                + `NavigableSet`
+ `Map`
    + `SortedMap`
        + `NavigableMap`
+ `Iterator`

[Back to contents](#java-collections-framework)

## Why is `Map` not a `Collection`, while `List` and `Set` are `Collection`?
`Collection` is a group of individual elements. `Map` is a group of "key-value" pairs.

[Back to contents](#java-collections-framework)

## What is the difference between the classes `java.util.Collection` and `java.util.Collections`?
`java.util.Collections` is a set of static methods for working with collections.

`java.util.Collection` is one of the main interfaces of the Java Collections Framework.

[Back to contents](#java-collections-framework)

## What is "fail-fast behavior"?
__Fail-fast behavior__ means that when an error or a state that may lead to an error occurs, the system immediately stops further work and reports it. Using a fail-fast approach helps to avoid non-deterministic behavior of the program over time.

In the Java Collections API some iterators behave as fail-fast and throw `ConcurrentModificationException` if the collection was modified after the iterator was created, i.e. an element was added or removed directly from the collection rather than using the methods of the iterator.

This behavior is implemented by counting the modifications of the collection (modification count):

+ when the collection is changed, the modification counter changes as well;
+ when an iterator is created, it receives the current value of the counter;
+ on every access to the iterator, the saved counter value is compared with the current one, and if they differ, an exception is thrown.

[Back to contents](#java-collections-framework)

## What is the difference between fail-fast and fail-safe?
In contrast to fail-fast, fail-safe iterators do not throw any exceptions when the structure is changed, because they work with a clone of the collection instead of the original.

[Back to contents](#java-collections-framework)

## Give examples of iterators that implement fail-safe behavior.
The iterator of the `CopyOnWriteArrayList` collection and the iterator of the `keySet` view of the `ConcurrentHashMap` collection are examples of fail-safe iterators.

[Back to contents](#java-collections-framework)

## How do `Enumeration` and `Iterator` differ?
Although both interfaces are intended for traversing collections, there are significant differences between them:

+ with `Enumeration` you cannot add or remove elements;
+ `Iterator` has method names fixed for better code readability (`Enumeration.hasMoreElements()` corresponds to `Iterator.hasNext()`, `Enumeration.nextElement()` corresponds to `Iterator.next()`, and so on);
+ `Enumeration` is present in legacy classes such as `Vector`/`Stack`, whereas `Iterator` is present in all modern collection classes.

[Back to contents](#java-collections-framework)

## How are `Iterable` and `Iterator` related?
The `Iterable` interface has only one method, `iterator()`, which returns an `Iterator`.

[Back to contents](#java-collections-framework)

## How are `Iterable`, `Iterator` and "for-each" related?
Classes that implement the `Iterable` interface can be used in the `for-each` construct, which uses an `Iterator`.

[Back to contents](#java-collections-framework)

## Compare `Iterator` and `ListIterator`.
+ `ListIterator` extends the `Iterator` interface;
+ `ListIterator` can only be used to traverse `List` collections;
+ `Iterator` allows traversing elements in only one direction, using the `next()` method. `ListIterator` allows traversing a list in both directions, using the `next()` and `previous()` methods;
+ `ListIterator` does not point to a specific element: its current position is located between the elements that the `previous()` and `next()` methods return.
+ Using `ListIterator` you can modify the list by adding/removing elements with the `add()` and `remove()` methods. `Iterator` does not support this functionality.

[Back to contents](#java-collections-framework)

## What happens when `Iterator.next()` is called without a prior call to `Iterator.hasNext()`?
If the iterator points to the last element of the collection, a `NoSuchElementException` is thrown; otherwise the next element is returned.

[Back to contents](#java-collections-framework)

## How many elements will be skipped if `Iterator.next()` is called after 10 calls to `Iterator.hasNext()`?
None - `hasNext()` only checks whether a next element exists.

[Back to contents](#java-collections-framework)

## How does a collection behave when `iterator.remove()` is called?
If the call to `iterator.remove()` was preceded by a call to `iterator.next()`, then `iterator.remove()` removes the element the iterator points to; otherwise an `IllegalStateException` is thrown.

[Back to contents](#java-collections-framework)

## How does an already created iterator for `collection` behave when `collection.remove()` is called?
On the next call of the iterator's methods a `ConcurrentModificationException` will be thrown.

[Back to contents](#java-collections-framework)

## How do you avoid `ConcurrentModificationException` while iterating over a collection?
+ Try to find or implement yourself an iterator that works on the fail-safe principle.
+ Use `ConcurrentHashMap` and `CopyOnWriteArrayList`.
+ Convert the list to an array and iterate over the array.
+ Block changes to the list during iteration using a `synchronized` block.

The downside of the last two options is worse performance.

[Back to contents](#java-collections-framework)

## Which collection implements the FIFO service discipline?
FIFO, First-In-First-Out ("first in, first out") - the `Queue` collection is built on this principle.

[Back to contents](#java-collections-framework)

## Which collection implements the FILO service discipline?
FILO, First-In-Last-Out ("first in, last out") - the `Stack` collection is built on this principle.

[Back to contents](#java-collections-framework)

## How does `ArrayList` differ from `Vector`?
## Why was `ArrayList` added if `Vector` already existed?
+ The methods of `Vector` are synchronized, while those of `ArrayList` are not;
+ By default, `Vector` doubles its size when the allocated memory for the elements runs out. `ArrayList` increases its size only by half.

`Vector` is an obsolete class and its use is not recommended.

[Back to contents](#java-collections-framework)

## How does `ArrayList` differ from `LinkedList`? When is each one better?
`ArrayList` is a list based on an array, while `LinkedList` is a classic doubly linked list based on objects with references between them.

`ArrayList`:

+ access to an arbitrary element by index takes _constant_ time _O(1)_;
+ access to elements by value takes _linear_ time _O(N)_;
+ insertion at the end takes on average _constant_ time _O(1)_;
+ removing an arbitrary element from the list takes considerable time, because all elements located to the "right" are shifted one cell to the left (the real size of the array (capacity) does not change);
+ inserting an element at an arbitrary position in the list takes considerable time, because all elements located to the "right" are shifted one cell to the right;
+ minimal overhead for storage.

`LinkedList`:

+ getting an element by index or by value requires _linear_ time _O(N)_;
+ but access to the first and last element of the list always takes _constant_ time _O(1)_ - references to the first and last elements are always stored;
+ adding and removing at the beginning or the end of the list requires _constant_ _O(1)_;
+ inserting into or removing from an arbitrary position takes _constant_ _O(1)_;
+ but finding the insertion or removal position takes _linear_ time _O(N)_;
+ requires more memory to store the same number of elements, because besides the element itself, references to the next and previous elements of the list are stored.

In general, in absolute terms, `LinkedList` loses to `ArrayList` both in memory consumption and in the speed of operations. `LinkedList` is preferable when frequent insertion/removal operations are needed, or when a guaranteed time for adding an element to the list is required.

[Back to contents](#java-collections-framework)

## Which is faster, `ArrayList` or `LinkedList`?
It depends on which operations are performed on the structure.

see [How does `ArrayList` differ from `LinkedList`](#how-does-arraylist-differ-from-linkedlist-when-is-each-one-better)

[Back to contents](#java-collections-framework)

## What is the worst-case time of `contains()` for an element that is in a `LinkedList`?
_O(N)_. The search time for an element is linearly proportional to the number of elements in the list.

[Back to contents](#java-collections-framework)

## What is the worst-case time of `contains()` for an element that is in an `ArrayList`?
_O(N)_. The search time for an element is linearly proportional to the number of elements in the list.

[Back to contents](#java-collections-framework)

## What is the worst-case time of `add()` for `LinkedList`?
_O(N)_. Adding to the beginning/end of the list is done in _O(1)_ time.

[Back to contents](#java-collections-framework)

## What is the worst-case time of `add()` for `ArrayList`?
_O(N)_. Inserting an element at the end of the list is done in _O(1)_ time, but if the capacity of the array is insufficient, a new array with a larger size is created and all elements are copied from the old array into the new one.

[Back to contents](#java-collections-framework)

## You need to add 1 million elements. Which structure do you use?
A definitive answer can be given only based on information about where in the list the elements are added, what will happen to the elements of the list afterwards, and whether there are any memory or speed limitations.

see [How does `ArrayList` differ from `LinkedList`](#how-does-arraylist-differ-from-linkedlist-when-is-each-one-better)

[Back to contents](#java-collections-framework)

## How are elements removed from an `ArrayList`? How does the size of the `ArrayList` change in this case?

When an arbitrary element is removed from the list, all elements located to the "right" are shifted one cell to the left, and the real size of the array (its capacity) does not change at all. An automatic "growing" mechanism of the array exists, but there is no automatic "shrinking"; you can only shrink it explicitly with the `trimToSize()` command.

[Back to contents](#java-collections-framework)

## Propose an efficient algorithm for removing several adjacent elements from the middle of a list implemented by `ArrayList`.
Suppose you need to remove `n` elements starting from position `m` in the list. Instead of removing one element `n` times (each time shifting by 1 position the elements located to the "right" in the list), you need to shift all elements located to the right of position `n + m` by `n` positions to the left, towards the beginning of the list. Thus, instead of performing `n` iterations of moving the list elements, everything is done in a single pass. But in terms of overall efficiency, the fastest way is to use `System.arraycopy()`, which can be accessed through the method `subList(int fromIndex, int toIndex)`.

Example:

```java
import java.io.*;
import java.util.ArrayList;

public class Main {
    //position from which we remove
    private static int m = 0;
    //number of elements to remove
    private static int n = 0;
    //number of elements in the list
    private static final int size = 1000000;
    //main list (for removal via remove() calls) and its copy (for removal by overwriting)
    private static ArrayList<Integer> initList, copyList;
    
    public static void main(String[] args){
        
        initList = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            initList.add(i);
        }
        System.out.println("List of 1,000,000 elements is filled");
        
        copyList = new ArrayList<>(initList);
        System.out.println("A copy of the list is created\n");
        
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        try{
            System.out.print("From which position do we remove? > ");
            m = Integer.parseInt(br.readLine());
            System.out.print("How many do we remove? > ");
            n = Integer.parseInt(br.readLine());
        } catch(IOException e){
            System.err.println(e.toString());
        }
        System.out.println("\nRemoving via remove() calls...");
        long start = System.currentTimeMillis();
        
        for (int i = m - 1; i < m + n - 1; i++) {
            initList.remove(i);
        }
        
        long finish = System.currentTimeMillis() - start;
        System.out.println("Removal time with remove() calls: " + finish);
        System.out.println("Size of the original list after removal: " + initList.size());
        
        System.out.println("\nRemoving by overwriting...\n");
        start = System.currentTimeMillis();
        
        removeEfficiently();
        
        finish = System.currentTimeMillis() - start;
        System.out.println("Removal time by shifting: " + finish);
        System.out.println("Size of the list copy:" + copyList.size());

        System.out.println("\nRemoving via SubList...\n");
        start = System.currentTimeMillis();

        initList.subList(m - 1, m + n).clear();

        finish = System.currentTimeMillis() - start;
        System.out.println("Removal time via sublist: " + finish);
        System.out.println("Size of the list copy:" + copyList.size());
    }
    
    private static void removeEfficiently(){
        /* if all elements starting from the given position must be removed,
         * then we remove elements from the end down to m
         */
        if (m + n >= size){
            int i = size - 1;
            while (i != m - 1){
                copyList.remove(i);
                i--;
            }
        } else{
            //variable k is needed to count the shift starting from the insertion point m
            for (int i  = m + n, k = 0; i < size; i++, k++) {
               copyList.set(m + k, copyList.get(i));
            }
            
            /* remove the unneeded elements at the end of the list
             * the last element is always removed, since the time of this action
             * is fixed and does not depend on the size of the list
             */
            int i = size - 1;
            while (i != size - n - 1){
                copyList.remove(i);
                i--;
            }
            //shorten the list length by removing the empty cells
            copyList.trimToSize();
        }
    }
}
```

Output:
```
run:
List of 1,000,000 elements is filled
A copy of the list is created

From which position do we remove? > 600000
How many do we remove? > 20000

Removing via remove() calls...
Removal time with remove() calls: 928
Size of the original list after removal: 980000

Removing by overwriting...

Removal time by shifting: 17
Size of the list copy:980000

Removing via SubList...

Removal time via sublist: 1
Size of the list copy:980000
BUILD SUCCESSFUL (total time: 33 seconds)
```

[Back to contents](#java-collections-framework)

## How much additional memory is needed when calling `ArrayList.add()`?
If the array has enough space for the new element, no additional memory is needed. Otherwise a new array is created whose size is 1.5 times the existing one (this is true for JDK above 1.7; in earlier versions the growth size is different).

[Back to contents](#java-collections-framework)

## How much additional memory is allocated when calling `LinkedList.add()`?
One new instance of the nested class `Node` is created.

[Back to contents](#java-collections-framework)

## Estimate the memory needed to store one primitive `byte` in a `LinkedList`.
Each element of a `LinkedList` stores a reference to the previous element, a reference to the next element, and a reference to the data.

```java
private static class Node<E> {
        E item;
        Node<E> next;
        Node<E> prev;
//...
}
```

For 32-bit systems each reference takes 32 bits (4 bytes). The object header of the nested class `Node` takes 8 bytes. 4 + 4 + 4 + 8 = 20 bytes, and since the size of every object in Java is a multiple of 8, we get 24 bytes. A primitive `byte` takes 1 byte of memory, but in the JCF primitives are boxed: a `Byte` object takes 16 bytes in memory (8 bytes for the object header, 1 byte for the `byte` field and 7 bytes for padding to a multiple of 8). Also recall that values from -128 to 127 are cached, so new objects are not created for them every time. Thus, in a x32 JVM 24 bytes are spent on storing one element in the list and 16 bytes on storing the boxed `Byte` object. Total: 40 bytes.

For a 64-bit JVM each reference takes 64 bits (8 bytes), and the object header size is 16 bytes (two machine words). The calculation is similar: 8 + 8 + 8 + 16 = 40 bytes and 24 bytes. Total: 64 bytes.

[Back to contents](#java-collections-framework)

## Estimate the memory needed to store one primitive `byte` in an `ArrayList`.
`ArrayList` is based on an array; for primitive types the value is boxed automatically, so 16 bytes are spent on storing the boxed object and 4 bytes (8 for x64) on storing the reference to this object in the data structure itself. Thus, in a x32 JVM 4 bytes are used to store one element and 16 bytes to store the boxed `Byte` object. For x64 it is 8 bytes and 24 bytes respectively.

[Back to contents](#java-collections-framework)

## For `ArrayList` or `LinkedList`, is inserting an element in the middle (`list.add(list.size()/2, newElement)`) slower?
For `ArrayList`:

+ checking the array's capacity. If the capacity is insufficient, the array is enlarged and all elements are copied into the new array (_O(N)_);
+ copying all elements located to the right of the insertion position one position to the right (_O(N)_);
+ inserting the element (_O(1)_).

For `LinkedList`:

+ finding the insertion position (_O(N)_);
+ inserting the element (_O(1)_).

In the worst case, inserting into the middle of the list is more efficient for `LinkedList`. In other cases - most likely for `ArrayList`, because copying elements is done by calling the fast system method `System.arraycopy()`.

[Back to contents](#java-collections-framework)

## The `ArrayList` class has the fields `Object[] elementData` and `int size`. Why store `size` separately if `elementData.length` is always available?
The size of the `elementData` array represents the capacity of the `ArrayList`, which is always greater than the `size` variable - the real number of stored elements. When needed, the capacity grows automatically.

[Back to contents](#java-collections-framework)

## Compare the `Queue` and `Deque` interfaces.
## Which extends which: does `Queue` extend `Deque`, or `Deque` extend `Queue`?
`Queue` is a queue which is usually (but not necessarily) built on the FIFO (First-In-First-Out) principle - accordingly, an element is removed from the head of the queue and inserted at the tail. However, this principle is broken, for example, by `PriorityQueue`, which uses "natural ordering" or a passed `Comparator` when inserting a new element.

`Deque` (Double Ended Queue) extends `Queue` and, according to the documentation, is a linear collection that supports insertion and removal of elements at both ends. Besides this, implementations of the `Deque` interface can be built on the FIFO principle or on the LIFO principle.

Implementations of both `Deque` and `Queue` usually do not override the `equals()` and `hashCode()` methods; instead, the inherited methods of the `Object` class are used, which are based on reference comparison.

[Back to contents](#java-collections-framework)

## Why does `LinkedList` implement both `List` and `Deque`?
`LinkedList` allows adding elements to the beginning and the end of the list in constant time, which fits well with the behavior of the `Deque` interface.

[Back to contents](#java-collections-framework)

## Is `LinkedList` a singly, doubly or quadruply linked list?
`Doubly`: each element of a `LinkedList` stores a reference to the previous and the next elements.

[Back to contents](#java-collections-framework)

## How do you iterate over the elements of a `LinkedList` in reverse order without using the slow `get(index)`?
For this, `LinkedList` has a reverse iterator, which can be obtained by calling the `descendingIterator()` method.

[Back to contents](#java-collections-framework)

## What does `PriorityQueue` allow you to do?
A feature of `PriorityQueue` is the ability to control the order of elements. By default, elements are sorted using "natural ordering", but this behavior can be overridden with a `Comparator` object that is specified when the queue is created. This collection does not support `null` as an element.

Using `PriorityQueue`, you can, for example, implement Dijkstra's algorithm for finding the shortest path from one vertex of a graph to another. Or store objects ordered by some property.

[Back to contents](#java-collections-framework)

## `Stack` is considered "obsolete". What is it recommended to be replaced with? Why?
`Stack` was added in Java 1.0 as an implementation of a LIFO (last-in-first-out) stack and is an extension of the `Vector` collection, although this somewhat breaks the concept of a stack (for example, the `Vector` class allows accessing any element by index). It is a partially synchronized collection (except for the `push()` method for adding), with the resulting negative impact on performance. After the `Deque` interface was added in Java 1.6, it is recommended to use implementations of this interface, for example `ArrayDeque`.

[Back to contents](#java-collections-framework)

## Why do we need `HashMap` if there is `Hashtable`?
+ The methods of `Hashtable` are synchronized, which reduces performance, while `HashMap`'s are not;
+ `Hashtable` cannot contain `null` elements, whereas `HashMap` can contain one `null` key and any number of `null` values;
+ The `Iterator` of `HashMap`, unlike the `Enumeration` of `Hashtable`, works on the "fail-fast" principle (it throws an exception on any inconsistency of data).

`Hashtable` is an obsolete class and its use is not recommended.

[Back to contents](#java-collections-framework)

## What is the difference between `HashMap` and `IdentityHashMap`? What is `IdentityHashMap` for?
`IdentityHashMap` is a data structure that also implements the `Map` interface and, when comparing keys (values), uses reference comparison instead of calling the `equals()` method. In other words, in an `IdentityHashMap` two keys `k1` and `k2` are considered equal if they point to the same object, i.e. the condition `k1 == k2` holds.

`IdentityHashMap` does not use the `hashCode()` method; instead it uses the method `System.identityHashCode()`. For this reason `IdentityHashMap` has higher performance than `HashMap`, especially if the latter stores objects with expensive `equals()` and `hashCode()` methods.

One of the main requirements for using a `HashMap` is that the key is immutable, and since `IdentityHashMap` does not use the `equals()` and `hashCode()` methods, this rule does not apply to it.

`IdentityHashMap` can be used to implement serialization/cloning. When such algorithms run, the program needs to maintain a hash table with references to all objects that have already been processed. Such a structure must not treat distinct objects as equal, even if the `equals()` method returns `true`.

Code example:
```java
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

public class Q2 {

    public static void main(String[] args) {
        Q2 q = new Q2();
        q.testHashMapAndIdentityHashMap();
    }

    private void testHashMapAndIdentityHashMap() {
        CreditCard visa = new CreditCard("VISA", "04/12/2019");

        Map<CreditCard, String> cardToExpiry = new HashMap<>();
        Map<CreditCard, String> cardToExpiryIdenity = new IdentityHashMap<>();

        System.out.println("adding to HM");
        // inserting objects to HashMap
        cardToExpiry.put(visa, visa.getExpiryDate());

        // inserting objects to IdentityHashMap
        cardToExpiryIdenity.put(visa, visa.getExpiryDate());
        System.out.println("adding to IHM");

        System.out.println("before modifying keys");
        String result = cardToExpiry.get(visa) != null ? "Yes" : "No";
        System.out.println("Does VISA card exists in HashMap? " + result);

        result = cardToExpiryIdenity.get(visa) != null ? "Yes" : "No";
        System.out.println("Does VISA card exists in IdenityHashMap? " + result);

        // modifying value object
        visa.setExpiryDate("02/11/2030");

        System.out.println("after modifying keys");
        result = cardToExpiry.get(visa) != null ? "Yes" : "No";
        System.out.println("Does VISA card exists in HashMap? " + result);

        result = cardToExpiryIdenity.get(visa) != null ? "Yes" : "No";
        System.out.println("Does VISA card exists in IdenityHashMap? " + result);

        System.out.println("cardToExpiry.containsKey");
        System.out.println(cardToExpiry.containsKey(visa));
        System.out.println("cardToExpiryIdenity.containsKey");
        System.out.println(cardToExpiryIdenity.containsKey(visa));
    }

}

class CreditCard {
    private String issuer;
    private String expiryDate;

    public CreditCard(String issuer, String expiryDate) {
        this.issuer = issuer;
        this.expiryDate = expiryDate;
    }

    public String getIssuer() {
        return issuer;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiry) {
        this.expiryDate = expiry;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((expiryDate == null) ? 0 : expiryDate.hashCode());
        result = prime * result + ((issuer == null) ? 0 : issuer.hashCode());
        System.out.println("hashCode = " + result);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        System.out.println("equals !!! ");
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        CreditCard other = (CreditCard) obj;
        if (expiryDate == null) {
            if (other.expiryDate != null)
                return false;
        } else if (!expiryDate.equals(other.expiryDate))
            return false;
        if (issuer == null) {
            if (other.issuer != null)
                return false;
        } else if (!issuer.equals(other.issuer))
            return false;
        return true;
    }

}
```

Output of the code:
```
adding to HM
hashCode = 1285631513
adding to IHM
before modifying keys
hashCode = 1285631513
Does VISA card exists in HashMap? Yes
Does VISA card exists in IdenityHashMap? Yes
after modifying keys
hashCode = 791156485
Does VISA card exists in HashMap? No
Does VISA card exists in IdenityHashMap? Yes
cardToExpiry.containsKey
hashCode = 791156485
false
cardToExpiryIdenity.containsKey
true
```

[Back to contents](#java-collections-framework)

## What is the difference between `HashMap` and `WeakHashMap`? What is `WeakHashMap` used for?
Java has 4 types of references: _strong reference_, _soft reference (SoftReference)_, _weak reference (WeakReference)_ and _phantom reference (PhantomReference)_. The features of each type of reference are related to the work of the Garbage Collector. If an object can be reached only through a chain of `WeakReference` (that is, there are no strong or soft references to it), then this object is marked for deletion.

`WeakHashMap` is a data structure that implements the `Map` interface and is based on using `WeakReference` to store keys. Thus, a "key-value" pair is removed from the `WeakHashMap` when there are no more strong references to the key object.

As an example of using such a data structure, consider the following situation: suppose there are objects that need to be extended with additional information, but changing the class of these objects is undesirable or impossible. In this case we add each object to a `WeakHashMap` as a key, and the needed information as a value. Thus, while the object has a strong (or soft) reference, you can check the hash table and retrieve the information. As soon as the object is deleted, the WeakReference for this key will be placed into the ReferenceQueue, and the corresponding entry for this weak reference will then be removed from the `WeakHashMap`.

[Back to contents](#java-collections-framework)

## `WeakHashMap` uses WeakReferences. Why not create a `SoftHashMap` on SoftReferences?
`SoftHashMap` is provided in third-party libraries, for example in `Apache Commons`.

[Back to contents](#java-collections-framework)

## `WeakHashMap` uses WeakReferences. Why not create a `PhantomHashMap` on PhantomReferences?
A `PhantomReference` always returns `null` from the `get()` method, so it is hard to imagine the purpose of such a data structure.

[Back to contents](#java-collections-framework)

## What does `LinkedHashMap` inherit from `LinkedList`, and what from `HashMap`?
The `LinkedHashMap` implementation differs from `HashMap` by supporting a doubly linked list that defines the iteration order of the elements of the data structure. By default, the elements of the list are ordered according to the order in which they were added to the `LinkedHashMap` (insertion-order). However, the iteration order can be changed by setting the constructor parameter `accessOrder` to `true`. In this case, access is ordered by the time of the last access to an element (access-order). This means that when the `get()` or `put()` methods are called, the element being accessed is moved to the end of the list.

When an element that is already present in the `LinkedHashMap` is added (i.e. with the same key), the iteration order of the elements does not change.

[Back to contents](#java-collections-framework)

## In what way does the "sortedness" of `SortedMap` show itself, besides `toString()` printing all elements in order?
It also shows itself when iterating over the collection.

[Back to contents](#java-collections-framework)

## How is `HashMap` organized?
`HashMap` consists of "buckets". From a technical point of view, the "buckets" are elements of an array that hold references to lists of elements. When a new "key-value" pair is added, the hash code of the key is computed, and based on it the bucket number (the index of the array cell) into which the new element will go is calculated. If the bucket is empty, a reference to the newly added element is stored in it. If there is already an element there, then the references between the elements of the chain are followed sequentially, looking for the last element, and a reference to the newly added element is set from it. If an element with the same key is found in the list, it is replaced.

[Back to contents](#java-collections-framework)

## According to Knuth and Cormen, there are two main implementations of a hash table: open addressing and chaining. How is `HashMap` implemented? Why, in your opinion, was this implementation chosen? What are the pros and cons of each approach?
`HashMap` is implemented using the chaining method, i.e. each cell of the array (bucket) corresponds to its own linked list, and when a collision occurs a new element is added to this list.

For the chaining method the load factor can be greater than 1, and as the number of elements grows the performance decreases linearly. Such tables are convenient to use when the number of stored elements is not known in advance, or when there may be a lot of them, which leads to large values of the load factor.

Among the open addressing methods the following are distinguished:

+ linear probing;
+ quadratic probing;
+ double hashing.

Disadvantages of structures with open addressing:

+ The number of elements in the hash table cannot exceed the size of the array. As the number of elements grows and the load factor increases, the performance of the structure drops sharply, so rehashing is required.
+ It is difficult to organize the removal of an element.
+ The first two methods of open addressing lead to the problem of primary and secondary clustering.

Advantages of a hash table with open addressing:

+ no cost of creating and storing list objects;
+ simplicity of organizing serialization/deserialization of the object.

[Back to contents](#java-collections-framework)

## How does `HashMap` behave when two elements are put into it with keys that have the same `hashCode()` but for which `equals()` returns false?
The index of the array cell whose list the element will be added to is computed from the value of `hashCode()`. Before adding, the cell is checked for existing elements. If elements with such a `hashCode()` are already present, but their `equals()` methods return false, the element is added to the end of the list.

[Back to contents](#java-collections-framework)

## What is the initial number of buckets in `HashMap`?
With the default constructor it is 16; using constructors with parameters you can set an arbitrary initial number of buckets.

[Back to contents](#java-collections-framework)

## What is the time complexity of operations on elements of `HashMap`? Does `HashMap` guarantee the stated complexity of element lookup?
In general, the operations of adding, searching and removing elements take constant time.

This complexity is not guaranteed, because if the hash function distributes elements evenly across buckets, the time complexity becomes no worse than [_logarithmic time_](https://ru.wikipedia.org/wiki/%D0%92%D1%80%D0%B5%D0%BC%D0%B5%D0%BD%D0%BD%D0%B0%D1%8F_%D1%81%D0%BB%D0%BE%D0%B6%D0%BD%D0%BE%D1%81%D1%82%D1%8C_%D0%B0%D0%BB%D0%B3%D0%BE%D1%80%D0%B8%D1%82%D0%BC%D0%B0#%D0%9B%D0%BE%D0%B3%D0%B0%D1%80%D0%B8%D1%84%D0%BC%D0%B8%D1%87%D0%B5%D1%81%D0%BA%D0%BE%D0%B5_%D0%B2%D1%80%D0%B5%D0%BC%D1%8F) O(log(N)), and in the case when the hash function always returns the same value, `HashMap` turns into a linked list with complexity O(n).

Example of binary search code:
```java
public class Q {
    public static void main(String[] args) {
        Q q = new Q();
        q.binSearch();
    }

    private void binSearch() {
        int[] inpArr = {1, 2, 3, 4, 5, 6, 7, 8, 9};
        Integer result = binSearchF(inpArr, 1, 0, inpArr.length - 1);
        System.out.println("-----------------------");
        result = binSearchF(inpArr, 2, 0, inpArr.length - 1);
        System.out.println("Found at position " + result);
    }

    private Integer binSearchF(int[] inpArr, int searchValue, int low, int high) {
        Integer index = null;
        while (low <= high) {
            System.out.println("New iteration, low = " + low + ", high = " + high);
            int mid = (low + high) / 2;
            System.out.println("trying mid = " + mid + " inpArr[mid] = " + inpArr[mid]);
            if (inpArr[mid] < searchValue) {
                low = mid + 1;
                System.out.println("inpArr[mid] (" + inpArr[mid] + ") < searchValue(" + searchValue + "), mid = " + mid
                        + ", setting low = " + low);
            } else if (inpArr[mid] > searchValue) {
                high = mid - 1;
                System.out.println("inpArr[mid] (" + inpArr[mid] + ") > searchValue(" + searchValue + "), mid = " + mid
                        + ", setting high = " + high);
            } else if (inpArr[mid] == searchValue) {
                index = mid;
                System.out.println("found at index " + mid);
                break;
            }
        }
        return index;
    }
}
```

[Back to contents](#java-collections-framework)

## Is it possible for `HashMap` to degenerate into a list even with keys that have different `hashCode()` values?
Yes, this is possible if the method that determines the bucket number returns the same values.

[Back to contents](#java-collections-framework)

## In what case can an element be lost in `HashMap`?
Suppose the key used is not a primitive but an object with several fields. After the element has been added to the `HashMap`, one field of the key object is changed, and this field participates in the computation of the hash code. As a result, when trying to find the element by the original key, the search goes to the correct bucket, but `equals` no longer finds the key in the list of elements. Moreover, even if `equals` is implemented so that changing this field does not affect the result, then after the bucket array is enlarged and the hash codes of the elements are recalculated, the element with the changed field value will very likely fall into a completely different bucket, and then it is lost for good.

[Back to contents](#java-collections-framework)

## Why can't `byte[]` be used as a key in `HashMap`?
The hash code of an array does not depend on the elements stored in it; it is assigned when the array is created (the method for computing the hash code of an array is not overridden and is computed by the standard `Object.hashCode()`, based on a pseudo-random number algorithm). Arrays also do not override `equals`, and comparison of arrays is done by references. This means that the element stored under an array key cannot be retrieved using another array of the same size with the same elements; access is possible in only one case - when the same reference to the array is used that was used to store the element.

[Back to contents](#java-collections-framework)

## What is the role of `equals()` and `hashCode()` in `HashMap`?
`hashCode` determines the bucket in which to search for an element, and `equals` is used to compare the keys of the elements in the bucket's list with the sought key.

[Back to contents](#java-collections-framework)

## What is the maximum number of `hashCode()` values?
The number of values follows from the signature `int hashCode()` and equals the range of the `int` type - __2<sup>32</sup>__.

[Back to contents](#java-collections-framework)

## What is the worst-case time of `get(key)` for a key that is NOT in `HashMap`?
## What is the worst-case time of `get(key)` for a key that IS in `HashMap`?
___O(N)___. The worst case is searching for a key in a `HashMap` degenerated into a list because of identical `hashCode()` values; to find out whether an element with a given key is stored, the whole list may need to be traversed.

But starting from Java 8, after a certain number of elements in the list, the linked list is converted into a red-black tree, and the lookup complexity, even with a bad hash function, is no worse than _logarithmic_ _O(log(N))_.

[Back to contents](#java-collections-framework)

## Although a key in `HashMap` is not required to implement `Comparable`, why can a bucket chain always be converted into a red-black tree?
A red-black tree is a self-balancing binary search tree. This means that to build it, the elements must be comparable with each other.

In Java, objects are usually compared with the `compareTo()` method, which is defined in the `Comparable` interface. At first glance it seems logical that after Java 8 a key of `HashMap` would have an additional requirement - to implement `Comparable`.

To avoid this, the following algorithm is used when comparing keys:
1. First an attempt is made to compare the hashes of the keys.
2. If the hashes are equal and both keys implement `Comparable`, then the `compareTo()` method is called for the comparison.
3. If the keys do not implement `Comparable`, the comparison is done using the `tieBreakOrder()` method, in which
    + first an attempt is made to compare the keys by the names of their classes (`getClass().getName()`);
    + if the keys are instances of the same class, the results of the `System.identityHashCode()` method are compared.

[Back to contents](#java-collections-framework)

## How many transitions occur when calling `HashMap.get(key)` for a key that is in the table?
+ the key is `null`: __1__ - the single method `getForNullKey()` is executed.
+ any key other than `null`: __4__ - computing the key's hash code; determining the bucket number; searching for the value; returning the value.

[Back to contents](#java-collections-framework)

## How many new objects are created when you add a new element to `HashMap`?
__One__ new object of the static nested class `Entry<K,V>`.

[Back to contents](#java-collections-framework)

## How and when does the number of buckets in `HashMap` increase?
Besides `capacity`, `HashMap` has another field, `loadFactor`, on the basis of which the maximum number of occupied buckets `capacity * loadFactor` is computed. By default `loadFactor = 0.75`. When the limit is reached, the number of buckets is doubled and a new "location" is computed for all stored elements, taking the new number of buckets into account.

[Back to contents](#java-collections-framework)

## Explain the meaning of the parameters of the constructor `HashMap(int initialCapacity, float loadFactor)`.
+ `initialCapacity` - the initial size of the `HashMap`, the number of buckets in the hash table at the moment of its creation.
+ `loadFactor` - the load factor of the `HashMap`; when it is exceeded, the number of buckets is increased and automatic rehashing takes place. It equals the ratio of the number of elements already stored in the table to its size.

[Back to contents](#java-collections-framework)

## Will `HashMap` work if all added keys have the same `hashCode()`?
Yes, it will, but in this case the `HashMap` degenerates into a linked list and loses its advantages.

## How do you iterate over all keys of a `Map`?
Use the `keySet()` method, which returns the set `Set<K>` of keys.

[Back to contents](#java-collections-framework)

## How do you iterate over all values of a `Map`?
Use the `values()` method, which returns the collection `Collection<V>` of values.

[Back to contents](#java-collections-framework)

## How do you iterate over all key-value pairs in a `Map`?
Use the `entrySet()` method, which returns the set `Set<Map.Entry<K, V>>` of "key-value" pairs.

[Back to contents](#java-collections-framework)

## What are the differences between `TreeSet` and `HashSet`?
`TreeSet` keeps elements in sorted order in the form of a red-black tree. The complexity of the basic operations is no worse than _O(log(N))_ (_logarithmic time_).

`HashSet` uses the same approach for storing elements as `HashMap`, with the difference that in `HashSet` the element itself acts as both the key and the value. Besides, `HashSet` does not support sorted storage of elements, and provides the time complexity of operations similar to `HashMap`.

[Back to contents](#java-collections-framework)

## What happens if elements are added to `TreeSet` in ascending order?
The `TreeSet` is based on a red-black tree, which is able to balance itself. As a result, no matter in which order you add elements to a `TreeSet`, the advantages of this data structure are preserved.

[Back to contents](#java-collections-framework)

## How does `LinkedHashSet` differ from `HashSet`?
`LinkedHashSet` differs from `HashSet` only in that it is based on a `LinkedHashMap` instead of a `HashMap`. Because of this, the order of elements during iteration is the same as the order in which the elements were added (insertion-order). When an element that is already present in the `LinkedHashSet` (i.e. with the same key) is added, the iteration order of the elements does not change.

[Back to contents](#java-collections-framework)

## There is a special class `java.util.EnumSet` for `Enum`. Why? What did the authors dislike about `HashSet` or `TreeSet`?
`EnumSet` is an implementation of the `Set` interface for use with enumerations (`Enum`). The data structure stores only objects of one `Enum` type, specified at creation. To store the values, `EnumSet` uses a bit vector (_bit vector_), which provides high compactness and efficiency. Iteration over an `EnumSet` follows the declaration order of the enumeration elements.

All basic operations are performed in _O(1)_ and are usually (but not guaranteed) faster than the analogues in `HashSet`, and bulk operations (_bulk operations_), such as `containsAll()` and `retainAll()`, are performed even much faster.

In addition, `EnumSet` provides many static initialization methods for simple and convenient creation of instances.

[Back to contents](#java-collections-framework)

## What are the ways to iterate over the elements of a list?
+ A loop with an iterator

```java
Iterator<String> iterator = list.iterator();
while (iterator.hasNext()) {
    //iterator.next();
}
```

+ A `for` loop

```java
for (int i = 0; i < list.size(); i++) {
    //list.get(i);
}
```

+ A `while` loop

```java
int i = 0;
while (i < list.size()) {
    //list.get(i);
    i++;
}
```

+ "for-each"

```java
for (String element : list) {
    //element;
}
```

[Back to contents](#java-collections-framework)

## How can you get synchronized objects of the standard collections?
With the static methods `synchronizedMap()` and `synchronizedList()` of the `Collections` class. These methods return a synchronized wrapper (decorator) of the passed collection. However, even in this case, manual synchronization is required when iterating over the collection.

```java
  Map m = Collections.synchronizedMap(new HashMap());
  List l = Collections.synchronizedList(new ArrayList());
```

Starting from Java 6, the JCF was extended with special collections that support multi-threaded access, such as `CopyOnWriteArrayList` and `ConcurrentHashMap`.

[Back to contents](#java-collections-framework)

## How do you get a read-only collection?
Using:

+ `Collections.unmodifiableList(list)`;
+ `Collections.unmodifiableSet(set)`;
+ `Collections.unmodifiableMap(map)`.

These methods take a collection as a parameter and return a read-only collection with the same elements inside.

[Back to contents](#java-collections-framework)

## Write a single-threaded program that makes a collection throw `ConcurrentModificationException`.
```java
public static void main(String[] args) {
    List<Integer> list = new ArrayList<>();
    list.add(1);
    list.add(2);
    list.add(3);

    for (Integer integer : list) {
        list.remove(1);
    }
}
```

[Back to contents](#java-collections-framework)

## Give an example of a collection that throws `UnsupportedOperationException`.
```java
public static void main(String[] args) {
    List<Integer> list = Collections.emptyList();
    list.add(0);
}
```

[Back to contents](#java-collections-framework)

## Implement the symmetric difference of two collections using `Collection` methods (`addAll(...)`, `removeAll(...)`, `retainAll(...)`).
The symmetric difference of two collections is the set of elements that belong to exactly one of the original collections.

```java
<T> Collection<T> symmetricDifference(Collection<T> a, Collection<T> b) {    
    // Merge the collections.
    Collection<T> result = new ArrayList<>(a);
    result.addAll(b);
    
    // Get the intersection of the collections.
    Collection<T> intersection = new ArrayList<>(a);
    intersection.retainAll(b);
    
    // Remove the elements that are present in both collections.
    result.removeAll(intersection);

    return result;
}
```
[Back to contents](#java-collections-framework)

## How, using `LinkedHashMap`, can you make a cache with an "invalidation policy"?
You need to use the _LRU algorithm (Least Recently Used algorithm)_ and a `LinkedHashMap` with access-order. In this case, when an element is accessed it is moved to the end of the list, and the least used elements gradually group at the beginning of the list. Also, the standard implementation of `LinkedHashMap` has the method `removeEldestEntry()`, which returns `true` if the current `LinkedHashMap` object should remove the least recently used element from the collection when the `put()` and `putAll()` methods are used.

```java
public class LRUCache<K, V> extends LinkedHashMap<K, V> {
    private static final int MAX_ENTRIES = 10;

    public LRUCache(int initialCapacity) {
        super(initialCapacity, 0.85f, true);
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > MAX_ENTRIES;
    }
}
```

Note that `LinkedHashMap` does not allow the LRU algorithm to be implemented completely, because when an element that already exists in the collection is inserted, the iteration order of the elements does not change.

[Back to contents](#java-collections-framework)

## How do you copy the elements of any `collection` into an array in one line?
```java
Object[] array = collection.toArray();
```

[Back to contents](#java-collections-framework)

## How do you get, from a `List` in one call, a `List` with all elements except the first 3 and the last 3?
```java
List<Integer> subList = list.subList(3, list.size() - 3);
```

[Back to contents](#java-collections-framework)

## How do you convert a `HashSet` to an `ArrayList` in one line?
```java
ArrayList<Integer> list = new ArrayList<>(new HashSet<>());
```

[Back to contents](#java-collections-framework)

## How do you convert an `ArrayList` to a `HashSet` in one line?
```java
HashSet<Integer> set = new HashSet<>(new ArrayList<>());
```

[Back to contents](#java-collections-framework)

## Make a `HashSet` from the keys of a `HashMap`.
```java
HashSet<Object> set = new HashSet<>(map.keySet());
```

[Back to contents](#java-collections-framework)

## Make a `HashMap` from a `HashSet<Map.Entry<K, V>>`.
```java
HashMap<K, V> map = new HashMap<>(set.size());
for (Map.Entry<K, V> entry : set) {
    map.put(entry.getKey(), entry.getValue());
}
```

[Back to contents](#java-collections-framework)

# Sources
+ [parshinpn.pro](http://www.parshinpn.pro/content/voprosy-i-otvety-na-sobesedovanii-po-teme-java-collection-framework-chast-1)
+ [Habr](https://habrahabr.ru/post/162017/)
+ [Quizful](http://www.quizful.net/interview/java)
+ [JavaRush](http://info.javarush.ru/)
+ [Habr: Java Collections Framework reference](https://habrahabr.ru/post/237043/)

[Interview questions](README.md)
