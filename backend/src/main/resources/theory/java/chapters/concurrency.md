[Interview questions](README.md)

# Multithreading
+ [Describe the Java Memory Model.](#describe-the-java-memory-model)
+ [What is "thread safety"?](#what-is-thread-safety)
+ [What is the difference between _"concurrency"_ and _"parallelism"_?](#what-is-the-difference-between-concurrency-and-parallelism)
+ [What is _"cooperative multitasking"_? Which type of multitasking does Java use? Why was this choice made?](#what-is-cooperative-multitasking-which-type-of-multitasking-does-java-use-why-was-this-choice-made)
+ [What are _ordering_, _as-if-serial semantics_, _sequential consistency_, _visibility_, _atomicity_, _happens-before_, _mutual exclusion_, _safe publication_?](#what-are-ordering-as-if-serial-semantics-sequential-consistency-visibility-atomicity-happens-before-mutual-exclusion-safe-publication)
+ [What is the difference between a process and a thread?](#what-is-the-difference-between-a-process-and-a-thread)
+ [What are _"green threads"_ and do they exist in Java?](#what-are-green-threads-and-do-they-exist-in-java)
+ [How can a thread be created?](#how-can-a-thread-be-created)
+ [How do `Thread` and `Runnable` differ?](#how-do-thread-and-runnable-differ)
+ [What is the difference between the `start()` and `run()` methods?](#what-is-the-difference-between-the-start-and-run-methods)
+ [How do you forcibly start a thread?](#how-do-you-forcibly-start-a-thread)
+ [What is a _"monitor"_ in Java?](#what-is-a-monitor-in-java)
+ [Define the concept of "synchronization".](#define-the-concept-of-synchronization)
+ [What synchronization methods exist in Java?](#what-synchronization-methods-exist-in-java)
+ [In what states can a thread be?](#in-what-states-can-a-thread-be)
+ [Can new instances of a class be created while a `static synchronized` method is running?](#can-new-instances-of-a-class-be-created-while-a-static-synchronized-method-is-running)
+ [Why might a `private` mutex be needed?](#why-might-a-private-mutex-be-needed)
+ [How do the `wait()` and `notify()`/`notifyAll()` methods work?](#how-do-the-wait-and-notifynotifyall-methods-work)
+ [What is the difference between `notify()` and `notifyAll()`?](#what-is-the-difference-between-notify-and-notifyall)
+ [Why are the `wait()` and `notify()` methods called only in a synchronized block?](#why-are-the-wait-and-notify-methods-called-only-in-a-synchronized-block)
+ [How does the `wait()` method with a parameter differ from the one without?](#how-does-the-wait-method-with-a-parameter-differ-from-the-one-without)
+ [How do the `Thread.sleep()` and `Thread.yield()` methods differ?](#how-do-the-threadsleep-and-threadyield-methods-differ)
+ [How does the `Thread.join()` method work?](#how-does-the-threadjoin-method-work)
+ [What is a _deadlock_?](#what-is-a-deadlock)
+ [What is a _livelock_?](#what-is-a-livelock)
+ [How do you check whether a thread holds the monitor of a certain resource?](#how-do-you-check-whether-a-thread-holds-the-monitor-of-a-certain-resource)
+ [Which object is used for synchronization when a `static synchronized` method is called?](#which-object-is-used-for-synchronization-when-a-static-synchronized-method-is-called)
+ [What are the keywords `volatile`, `synchronized`, `transient` and `native` used for?](#what-are-the-keywords-volatile-synchronized-transient-and-native-used-for)
+ [What are the differences between `volatile` and _Atomic_ variables?](#what-are-the-differences-between-volatile-and-atomic-variables)
+ [What are the differences between `java.util.concurrent.Atomic*.compareAndSwap()` and `java.util.concurrent.Atomic*.weakCompareAndSwap()`?](#what-are-the-differences-between-javautilconcurrentatomiccompareandswap-and-javautilconcurrentatomicweakcompareandswap)
+ [What does _"thread priority"_ mean?](#what-does-thread-priority-mean)
+ [What are _"daemon threads"_?](#what-are-daemon-threads)
+ [Can the main thread of a program be made a daemon?](#can-the-main-thread-of-a-program-be-made-a-daemon)
+ [What does it mean to _"put a thread to sleep"_?](#what-does-it-mean-to-put-a-thread-to-sleep)
+ [How do the two interfaces `Runnable` and `Callable` differ?](#how-do-the-two-interfaces-runnable-and-callable-differ)
+ [What is `FutureTask`?](#what-is-futuretask)
+ [What are the differences between `CyclicBarrier` and `CountDownLatch`?](#what-are-the-differences-between-cyclicbarrier-and-countdownlatch)
+ [What is a _race condition_?](#what-is-a-race-condition)
+ [Is there a way to solve the _race condition_ problem?](#is-there-a-way-to-solve-the-race-condition-problem)
+ [How do you stop a thread?](#how-do-you-stop-a-thread)
+ [Why is the `Thread.stop()` method not recommended?](#why-is-the-threadstop-method-not-recommended)
+ [What happens when an exception is thrown in a thread?](#what-happens-when-an-exception-is-thrown-in-a-thread)
+ [What is the difference between `interrupted()` and `isInterrupted()`?](#what-is-the-difference-between-interrupted-and-isinterrupted)
+ [What is a _"thread pool"_?](#what-is-a-thread-pool)
+ [What size should a thread pool be?](#what-size-should-a-thread-pool-be)
+ [What will happen if the thread pool queue is already full but a new task is submitted?](#what-will-happen-if-the-thread-pool-queue-is-already-full-but-a-new-task-is-submitted)
+ [What is the difference between the `submit()` and `execute()` methods of a thread pool?](#what-is-the-difference-between-the-submit-and-execute-methods-of-a-thread-pool)
+ [What are the differences between the stack and the heap from the multithreading point of view?](#what-are-the-differences-between-the-stack-and-the-heap-from-the-multithreading-point-of-view)
+ [How can data be shared between two threads?](#how-can-data-be-shared-between-two-threads)
+ [Which JVM launch parameter is used to control the thread stack size?](#which-jvm-launch-parameter-is-used-to-control-the-thread-stack-size)
+ [How do you get a thread dump?](#how-do-you-get-a-thread-dump)
+ [What is a _ThreadLocal variable_?](#what-is-a-threadlocal-variable)
+ [What are the differences between `synchronized` and `ReentrantLock`?](#what-are-the-differences-between-synchronized-and-reentrantlock)
+ [What is `ReadWriteLock`?](#what-is-readwritelock)
+ [What is a _"blocking method"_?](#what-is-a-blocking-method)
+ [What is the _"Fork/Join framework"_?](#what-is-the-forkjoin-framework)
+ [What is `Semaphore`?](#what-is-semaphore)
+ [What is the _double checked locking Singleton_?](#what-is-the-double-checked-locking-singleton)
+ [How do you create a thread-safe Singleton?](#how-do-you-create-a-thread-safe-singleton)
+ [What are immutable objects useful for?](#what-are-immutable-objects-useful-for)
+ [What is _busy spin_?](#what-is-busy-spin)
+ [List the principles you follow in multithreaded programming.](#list-the-principles-you-follow-in-multithreaded-programming)
+ [Which of the following statements about threads is incorrect?](#which-of-the-following-statements-about-threads-is-incorrect)
+ [Given 3 threads T1, T2 and T3. How do you make them execute in the sequence T1, T2, T3?](#given-3-threads-t1-t2-and-t3-how-do-you-make-them-execute-in-the-sequence-t1-t2-t3)
+ [Write a minimal non-blocking stack (only two methods - `push()` and `pop()`).](#write-a-minimal-non-blocking-stack-only-two-methods---push-and-pop)
+ [Write a minimal non-blocking stack (only two methods - `push()` and `pop()`) using `Semaphore`.](#write-a-minimal-non-blocking-stack-only-two-methods---push-and-pop-using-semaphore)
+ [Write a minimal non-blocking ArrayList (only four methods - `add()`, `get()`, `remove()`, `size()`).](#write-a-minimal-non-blocking-arraylist-only-four-methods---add-get-remove-size)
+ [Write a thread-safe implementation of a class with a non-blocking method `BigInteger next()` that returns the elements of the sequence `[1, 2, 4, 8, 16, ...]`.](#write-a-thread-safe-implementation-of-a-class-with-a-non-blocking-method-biginteger-next-that-returns-the-elements-of-the-sequence-1-2-4-8-16-)
+ [Write the simplest multithreaded bounded buffer using `synchronized`.](#write-the-simplest-multithreaded-bounded-buffer-using-synchronized)
+ [Write the simplest multithreaded bounded buffer using `ReentrantLock`.](#write-the-simplest-multithreaded-bounded-buffer-using-reentrantlock)

## Describe the Java Memory Model.
__The Java Memory Model (JMM)__ describes the behavior of threads in the Java runtime environment. It is part of the semantics of the Java language, a set of rules describing the execution of multithreaded programs and the rules by which threads can interact with each other through main memory.

Formally, the memory model defines a set of inter-thread actions (these include, in particular, reading and writing a variable, acquiring and releasing a monitor, reading and writing a volatile variable, starting a new thread), and it also defines the relation between these actions - _happens-before_. This is an abstraction meaning that if operation _X_ has a happens-before relation to operation _Y_, then all the code that follows operation _Y_ in one thread sees all the changes made by another thread before operation _X_.

There are several basic rules for the happens-before relation:

+ Within a single thread, every operation happens-before every operation that follows it in the source code;
+ Releasing a monitor (unlock) happens-before acquiring the same monitor (lock);
+ Exiting a `synchronized` block/method happens-before entering a `synchronized` block/method on the same monitor;
+ Writing a `volatile` field happens-before reading the same `volatile` field;
+ Completion of the `run()` method of a `Thread` instance happens-before returning from the `join()` method or returning `false` from the `isAlive()` method of the same thread instance;
+ Calling the `start()` method of a `Thread` instance happens-before the start of the `run()` method of the same thread instance;
+ Completion of a constructor happens-before the start of the `finalize()` method of this class;
+ A call to the `interrupt()` method on a thread happens-before the thread detects that this method was called, either by throwing an `InterruptedException` or through the `isInterrupted()` or `interrupted()` methods.
+ The happens-before relation is transitive, i.e. if _X_ happens-before _Y_, and _Y_ happens-before _Z_, then _X_ happens-before _Z_.
+ Releasing/acquiring a monitor and writing/reading a `volatile` variable are related by the happens-before relation only if the operations are performed on the same object instance.
+ The happens-before relation involves only two threads; nothing can be said about the behavior of the other threads until each of them has a happens-before relation with another thread.

Several main areas related to the memory model can be distinguished:

_Visibility_. At some point one thread may temporarily store the values of some fields not in main memory, but in registers or in the processor's local cache, so a second thread running on another processor, reading from main memory, may not see the latest changes to the field. Conversely, if a thread works with registers and local caches for some time, reading data from there, it may not immediately see changes made to main memory by another thread.

The following Java keywords are related to visibility: `synchronized`, `volatile`, `final`.

From the point of view of Java, all variables (except local variables declared inside a method) are stored in main memory, which is accessible to all threads. In addition, each thread has its own local - working - memory, where it stores copies of the variables it works with, and during program execution the thread works only with these copies. Note that this description is not a requirement for the implementation, but merely a model that explains the behavior of the program: the local memory is not necessarily a cache memory, it may be processor registers, or threads may have no local memory at all.

When entering a `synchronized` method or block, the thread updates the contents of its local memory, and when exiting a `synchronized` method or block, the thread writes the changes made in its local memory to main memory. This behavior of `synchronized` methods and blocks follows from the rules for the happens-before relation: since all memory operations happen before the release of the monitor, and the release of the monitor happens before the acquisition of the monitor, all memory operations performed by a thread before exiting a `synchronized` block must be visible to any thread that enters a `synchronized` block for the same monitor. It is very important that this rule works only if the threads synchronize using the same monitor!

As for `volatile` variables, writes to such variables go directly to main memory, bypassing the local memory, and reads of a `volatile` variable also come from main memory, that is, the value of the variable cannot be kept in registers or in the thread's local memory, and a read of this variable is guaranteed to return the last value written to it.

The memory model also defines additional semantics of the `final` keyword related to visibility: after an object has been correctly constructed, any thread can see the values of its `final` fields without additional synchronization. "Correctly constructed" means that a reference to the object being created must not be used until the object's constructor has finished. Having this semantics for the `final` keyword allows the creation of immutable objects containing only `final` fields; such objects can be passed freely between threads without synchronization during the transfer.

There is one problem related to `final` fields: the implementation allows changing the values of such fields after the object has been created (this can be done, for example, using the reflection mechanism). If the value of a `final` field is a constant whose value is known at compile time, changes to such a field may have no effect, since accesses to this variable could have been replaced by the compiler with the constant. The specification also allows other optimizations related to `final` fields; for example, reads of a `final` variable may be reordered with operations that could potentially modify such a variable. So it is recommended to change `final` fields of an object only inside the constructor; otherwise the behavior is not specified.

_Reordering_. To increase performance, the processor/compiler may rearrange some instructions/operations. More precisely, from the point of view of a thread observing the execution of operations in another thread, the operations may be executed in an order different from the one in the source code. The same effect may be observed when one thread puts the results of the first operation into a register or local cache, while the result of the second operation goes directly to main memory. Then the second thread, accessing main memory, may first see the result of the second operation, and only afterwards the result of the first, when all registers or caches are synchronized with main memory. Another reason for reordering may be that the processor decides to change the order of execution of operations if, for example, it considers that such a sequence will execute faster.

The question of reordering is also governed by a set of rules for the happens-before relation, and these rules have a consequence regarding the order of operations used in practice: read and write operations on `volatile` variables cannot be reordered with read and write operations on other `volatile` and non-`volatile` variables. This consequence makes it possible to use a `volatile` variable as a flag signaling the end of some action. Otherwise, the rules concerning the order of execution guarantee the ordering of operations for a specific set of cases (such as acquiring and releasing a monitor), leaving the compiler and processor full freedom for optimizations in all other cases.

[Back to contents](#multithreading)

## What is "thread safety"?
Thread safety is a property of an object or code that guarantees that when it is executed or used by several threads, the code will behave as expected. For example, a thread-safe counter will not miss a single count, even if the same instance of this counter is used by several threads.

[Back to contents](#multithreading)

## What is the difference between _"concurrency"_ and _"parallelism"_?
Concurrency is a way of solving many tasks at the same time.

Signs:

+ The presence of several threads of control (for example, _Thread_ in Java, a _coroutine_ in Kotlin); if there is only one thread of control, concurrent execution is impossible
+ A non-deterministic result of execution. The result depends on random events, the implementation, and how the synchronization was done. Even if each thread is fully deterministic, the final result will be non-deterministic

Parallelism is a way of executing different parts of one task.

Signs:

+ It does not necessarily have several threads of control
+ It can lead to a deterministic result: for example, the result of multiplying each element of an array by a number does not change if the multiplication is done in parallel in parts.

[Back to contents](#multithreading)

## What is _"cooperative multitasking"_? Which type of multitasking does Java use? Why was this choice made?

__Cooperative multitasking__ is a way of dividing processor time between threads in which each thread is obliged to voluntarily yield control to the next one.

The advantages of this approach are simplicity of implementation and lower overhead for context switching.

The disadvantage is that if one thread hangs or behaves incorrectly, the whole system freezes and other threads never get control.

Java uses __preemptive multitasking__, in which the decision to switch between the threads of a process is made by the operating system.

Unlike cooperative multitasking, control is passed to the operating system regardless of the state of the running applications, so that individual hung threads of a process usually do not "hang" the whole system. Regular switching between tasks also improves the responsiveness of the application and speeds up the release of resources that are no longer used.

In implementation, preemptive multitasking differs from cooperative multitasking, in particular, in that it requires handling a system interrupt from a hardware timer.

[Back to contents](#multithreading)

## What are _ordering_, _as-if-serial semantics_, _sequential consistency_, _visibility_, _atomicity_, _happens-before_, _mutual exclusion_, _safe publication_?
__ordering__ is a mechanism that determines when one thread can see an _out-of-order_ (incorrect) execution order of instructions of another thread. To improve performance, the CPU may reorder processor instructions and execute them in an arbitrary order, as long as no difference is visible to the thread itself. The guarantee provided by this mechanism is called __as-if-serial semantics__.

__sequential consistency__ is the same as _as-if-serial semantics_: the guarantee that, within one thread, the side effects of all operations look as if all operations were executed sequentially.

__visibility__ determines when actions in one thread become visible from another thread.

__happens-before__ is a logical constraint on the order of execution of program instructions. If it is specified that a write to a variable and its subsequent read are related through this dependency, then, no matter how the instructions are reordered during execution, by the moment of reading all the related write results are already committed and visible.

__atomicity__ is the atomicity of operations. An atomic operation looks like a single, indivisible processor command, which is either already executed or not yet executed.

__mutual exclusion__ (a mutually exclusive lock, a semaphore with one state) is a mechanism that guarantees a thread exclusive access to a resource. It is used to prevent simultaneous access to a shared resource. At any moment, only one thread can own such a resource. The simplest example: `synchronized(obj) { … }`.

__safe publication__ is making objects visible to other threads from the current one without violating the _visibility_ constraints. The ways of such publication in Java are:

+ a `static{}` initializer;
+ `volatile` variables;
+ `atomic` variables;
+ storing in a shared variable that is correctly protected using `synchronized()`, synchronizers, or other constructs that create a _read/write memory barrier_;
+ `final` variables in a shared object that was correctly initialized.

[Back to contents](#multithreading)

## What is the difference between a process and a thread?
A __process__ is an instance of a program during execution, an independent object to which system resources (for example, processor time and memory) are allocated. Each process runs in a separate address space: one process cannot access the variables and data structures of another. If a process wants to access foreign resources, inter-process communication must be used. These can be pipes, files, communication channels between computers, and much more.

For each process the OS creates a so-called "virtual address space", to which the process has direct access. This space belongs to the process, contains only its data, and is entirely at its disposal. The operating system is responsible for how the virtual space of the process is mapped onto physical memory.

A __thread__ is a specific way of executing a process, defining the sequence of execution of the code within the process. Threads are always created in the context of some process, and their whole life takes place within its boundaries.
Threads can execute the same code and manipulate the same data, and also share kernel object handles, since the handle table is created not in individual threads but in processes.
Since threads consume significantly fewer resources than processes, it is more advantageous to create additional threads during work and avoid creating new processes.

[Back to contents](#multithreading)

## What are _"green threads"_ and do they exist in Java?
__Green (lightweight) threads__ are threads emulated by the virtual machine or runtime environment. Creating a green thread does not mean creating a real OS thread.

The Java virtual machine takes care of switching between different green threads, while the machine itself works as one OS thread. This gives several advantages. OS threads are relatively expensive on most POSIX systems. In addition, switching between native threads is much slower than switching between green threads.

All this means that in some situations green threads are much more advantageous than native threads. The system can support far more green threads than OS threads. For example, it is much more practical to start a new green thread for each new HTTP connection to a web server, instead of creating a new native thread.

However, there are disadvantages too. The biggest one is that you cannot execute two threads simultaneously. Since there is only one native thread, only it is called by the OS scheduler. Even if you have several processors and several green threads, only one processor can run the green threads. This is because from the point of view of the OS task scheduler, all of this looks like one thread.

Starting with version 1.2, Java supports native threads, and since then they have been used by default.

[Back to contents](#multithreading)

## How can a thread be created?
+ Create a subclass of the `Thread` class and override its `run()` method;
+ Create an object of the `Thread` class, passing to its constructor an instance of a class that implements the `Runnable` interface. This interface contains the `run()` method, which will be executed in the new thread. The thread finishes when its `run()` method completes;
+ Call the `submit()` method of an instance of a class that implements the `ExecutorService` interface, passing as a parameter an instance of a class that implements the `Runnable` or `Callable` interface (`Callable` contains the `call()` method, in which the execution logic is described).

[Back to contents](#multithreading)

## How do `Thread` and `Runnable` differ?
`Thread` is a class, a kind of wrapper over a physical thread.

`Runnable` is an interface representing an abstraction over a task to be executed.

Besides the fact that `Runnable` helps to solve the problem of multiple inheritance, its undoubted advantage is that it allows separating the logic of the task's execution from direct control of the thread.

[Back to contents](#multithreading)

## What is the difference between the `start()` and `run()` methods?
Although `start()` calls the `run()` method inside itself, this is not the same as simply calling `run()`. If `run()` is called as an ordinary method, it is executed in the same thread and no new thread is started, as happens when you call the `start()` method.

[Back to contents](#multithreading)

## How do you forcibly start a thread?
There is no way. Java has absolutely no way of forcibly starting a thread. This is controlled by the JVM, and Java does not provide any API for managing this process.

[Back to contents](#multithreading)

## What is a _"monitor"_ in Java?
A __monitor__, or mutex, is a means of controlling access to a resource. A monitor can have at most one owner at any given moment. Therefore, if someone is using a resource and has acquired the monitor to ensure exclusive access, then another thread that wants to use the same resource must wait until the monitor is released, acquire it, and only then begin using the resource.

It is convenient to think of a monitor as the id of the object that has acquired it. If this id is 0, the resource is free. If it is not 0, the resource is busy. You can get in the queue and wait for it to be released.

In Java, every object instance has a monitor, which is controlled directly by the virtual machine. It is used as follows: any non-static `synchronized` method, when called, first tries to acquire the monitor of the object on which it is invoked (the one it can refer to as `this`). If it succeeds, the method is executed. If not, the thread stops and waits until the monitor is released.

[Back to contents](#multithreading)

## Define the concept of "synchronization".
Synchronization is a process that controls how threads access shared resources, so that they do not interfere with each other.

In Java, all objects have a single lock, thanks to which only one thread at a time can get access to the critical code in an object. Such synchronization helps prevent corruption of the object's state. If a thread has acquired the lock, no other thread can enter the synchronized code until the lock is released. When the thread owning the lock leaves the synchronized code, the lock is released. Now another thread can acquire the object's lock and execute the synchronized code. If a thread tries to acquire the lock of an object while another thread owns it, the thread goes into the Blocked state until the lock is released.

[Back to contents](#multithreading)

## What synchronization methods exist in Java?
+ __System synchronization using `wait()`/`notify()`__. A thread that waits for some conditions to be met calls the `wait()` method on this object, having previously acquired its monitor. At this point its work is suspended. Another thread can call the `notify()` method on the same object (again, having previously acquired the object's monitor), as a result of which the thread waiting on the object "wakes up" and continues its execution. In both cases the monitor must be acquired explicitly, through a `synchronized` block, because the `wait()`/`notify()` methods are not synchronized!

+ __System synchronization using `join()`__. The `join()` method, called on an instance of the `Thread` class, allows the current thread to stop until the thread associated with this instance finishes its work.

+ __Using classes from the `java.util.concurrent` package__, which provides a set of classes for organizing inter-thread communication. Examples of such classes are `Lock`, `Semaphore`, and others. The concept of this approach is to use atomic operations and variables.

[Back to contents](#multithreading)

## In what states can a thread be?
A thread can be in one of the following states:

+ __New__. After a thread instance is created, it is in the New state until the `start()` method is called. In this state the thread is not considered alive.
+ __Runnable__. A thread enters the Runnable state when the `start()` method is called. A thread can also enter this state from the Running state or from the Blocked state. While the thread is in this state, it is considered alive.
+ __Running__. A thread moves from the Runnable state to the Running state when the thread scheduler selects it as currently running.
+ __Alive, but not runnable__. A thread can be alive but not runnable for several reasons:
    + __Waiting__. A thread enters the Waiting state by calling the `wait()` method. A call to `notify()` or `notifyAll()` can move the thread from the Waiting state to the Runnable state.
    + __Sleeping__. The `sleep()` method puts the thread into the Sleeping state for the specified period of time in milliseconds.
    + __Blocked__. A thread may enter this state while waiting for a resource, such as I/O, or because of a lock on another object. In this case the thread moves to the Runnable state when the resource becomes available.
    + __Dead__. A thread is considered dead when its `run()` method has fully completed. A dead thread cannot move to any other state, even if the `start()` method is called on it.

[Back to contents](#multithreading)

## Can new instances of a class be created while a `static synchronized` method is running?
Yes, new instances of the class can be created, because static fields do not belong to the class instances.

[Back to contents](#multithreading)

## Why might a `private` mutex be needed?
The object used for synchronization is made `private` so that third-party code cannot synchronize on it and accidentally cause a deadlock.

[Back to contents](#multithreading)

## How do the `wait()` and `notify()`/`notifyAll()` methods work?
These methods are defined in the `Object` class and are intended for interaction between threads during inter-thread synchronization.

+ `wait()`: releases the monitor and puts the calling thread into the waiting state until another thread calls `notify()`/`notifyAll()`;
+ `notify()`: resumes the thread that previously called `wait()`;
+ `notifyAll()`: resumes all threads that previously called `wait()`.

When `wait()` is called, the thread releases the lock on the object and goes from the Running state to the Waiting state. The `notify()` method sends a signal to one of the threads waiting on the object, so that it moves to the Runnable state. It is impossible to determine which of the waiting threads will become runnable. The `notifyAll()` method makes all threads waiting on the object return to the Runnable state. If no thread is waiting in `wait()`, then calling `notify()` or `notifyAll()` does nothing.

A thread can call the `wait()` or `notify()` methods on a particular object only if it currently holds the lock on that object. `wait()`, `notify()` and `notifyAll()` must be called only from synchronized code.

[Back to contents](#multithreading)

## What is the difference between `notify()` and `notifyAll()`?
The point is that several threads can be "hanging" on the `wait()` method of one monitor at the same time. When `notify()` is called, only one of them leaves `wait()` and tries to acquire the monitor, and then continues working from the statement after `wait()`. Which one will leave is not known in advance. When `notifyAll()` is called, all threads hanging on `wait()` leave `wait()`, and all of them try to acquire the monitor. Obviously, at any moment only one thread can hold the monitor, and the others wait their turn. The order of the queue is determined by the Java thread scheduler.

[Back to contents](#multithreading)

## Why are the `wait()` and `notify()` methods called only in a synchronized block?
The monitor must be acquired explicitly (through a `synchronized` block), because the `wait()` and `notify()` methods are not synchronized.

[Back to contents](#multithreading)

## How does the `wait()` method with a parameter differ from the one without?
`wait()`

+ __without parameters__ releases the monitor and puts the calling thread into the waiting state until another thread calls `notify()`/`notifyAll()`;
+ __with parameters__ makes the thread wait for the specified amount of time or until `notify()`/`notifyAll()` is called.

[Back to contents](#multithreading)

## How do the `Thread.sleep()` and `Thread.yield()` methods differ?
The `yield()` method causes the thread to move from the running state to the runnable state, giving other threads a chance to run. However, the thread selected to run next may be the same one.

The `sleep()` method puts the current thread to sleep for the specified time; the state changes from running to waiting.

[Back to contents](#multithreading)

## How does the `Thread.join()` method work?
When a thread calls `join()` on another thread, the current running thread will wait until the other thread, which it is joining, finishes:

```java
void join()        
void join(long millis) 
void join(long millis, int nanos) 
```

[Back to contents](#multithreading)

## What is a _deadlock_?
A __deadlock__ is a phenomenon in which all threads are in a waiting state. It occurs when the following conditions are met:

1. Mutual exclusion: at least one resource is held in a non-shareable mode, and therefore only one thread can use the resource at any given moment.
2. Hold and wait: a thread holds at least one resource and requests additional resources that are held by other threads.
3. No preemption: the operating system does not reassign resources: if they are already occupied, they must be released by the holding threads voluntarily.
4. Circular wait: a thread waits for a resource to be released by another thread, which in turn waits for a resource locked by the first thread.

The simplest way to avoid a deadlock is to prevent circular waiting. This can be achieved by acquiring the monitors of shared resources in a fixed order and releasing them in the reverse order.

[Back to contents](#multithreading)

## What is a _livelock_?
A _livelock_ is a type of deadlock in which several threads perform useless work, getting stuck in a loop while trying to acquire some resources. Their states constantly change depending on each other. No actual error occurs, but the efficiency of the system drops to 0. It often arises as a result of attempts to prevent a deadlock.

> A real-life example of a livelock: two people meet in a narrow corridor, and each, trying to be polite, steps aside, and so they move back and forth indefinitely, making no progress in the direction they need.

[Back to contents](#multithreading)

## How do you check whether a thread holds the monitor of a certain resource?
The `Thread.holdsLock(lock)` method returns `true` when the current thread holds the monitor of a certain object.

[Back to contents](#multithreading)

## Which object is used for synchronization when a `static synchronized` method is called?
A static synchronized method has no access to `this`, but it has access to the `Class` object, which exists as a single instance and serves as the monitor for the synchronization of static methods. Thus, the following construction:

```java
public class SomeClass {

    public static synchronized void someMethod() {
        //code
    }
}
```

is equivalent to this one:

```java
public class SomeClass {

    public static void someMethod(){
        synchronized(SomeClass.class){
            //code
        }
    }
}
```

[Back to contents](#multithreading)

## What are the keywords `volatile`, `synchronized`, `transient` and `native` used for?
__`volatile`__ - this modifier forces threads to disable access optimization and use a single instance of the variable. If the variable is of a primitive type, this is enough to ensure thread safety. If the variable is a reference to an object, then only the value of the reference is synchronized. The data contained in the object is NOT synchronized!

__`synchronized`__ - this is a reserved word that allows achieving synchronization in the methods or code blocks it marks.

The keywords `transient` and `native` have nothing to do with multithreading: the first is used to mark class fields that must not be serialized, and the second signals that the method is implemented in platform-dependent code.

[Back to contents](#multithreading)

## What are the differences between `volatile` and _Atomic_ variables?
`volatile` forces the use of a single instance of the variable, but does not guarantee atomicity. For example, the operation `count++` does not become atomic simply because `count` is declared `volatile`. On the other hand, the `AtomicInteger` class provides atomic methods for performing such compound operations atomically, for example `getAndIncrement()` - an atomic replacement of the increment operator, which can be used to atomically increase the current value by one. Atomic versions for other data types are constructed in a similar way.

[Back to contents](#multithreading)

## What are the differences between `java.util.concurrent.Atomic*.compareAndSwap()` and `java.util.concurrent.Atomic*.weakCompareAndSwap()`?
+ `weakCompareAndSwap()` does not create a _memory barrier_ and does not guarantee _happens-before_;
+ `weakCompareAndSwap()` strongly depends on the cache/CPU and may return `false` for no apparent reason;
+ `weakCompareAndSwap()` is a lighter operation, but it is supported by far from all architectures and is not always efficient.

[Back to contents](#multithreading)

## What does _"thread priority"_ mean?
Thread priorities are used by the thread scheduler to decide when each thread will be allowed to run. In theory, high-priority threads get more processor time than low-priority ones. In practice, the amount of processor time a thread gets often depends on several factors besides its priority.

To set the priority of a thread, the `Thread` class method is used: `final void setPriority(int level)`. The value of `level` ranges from `Thread.MIN_PRIORITY = 1` to `Thread.MAX_PRIORITY = 10`. The default priority is `Thread.NORM_PRIORITY = 5`.

To get the current priority of a thread, call the method `final int getPriority()` on the `Thread` instance.

[Back to contents](#multithreading)

## What are _"daemon threads"_?
Daemon threads run in the background along with the program, but are not an integral part of the program. If some process can run in the background of the main threads of execution and its activity consists of serving the main threads of the application, then such a process can be started as a daemon thread using the `setDaemon(boolean value)` method, called on the thread before it is started. The `boolean isDaemon()` method allows you to determine whether the specified thread is a daemon or not. The basic property of daemon threads is that the main thread of the application can terminate a daemon thread (unlike ordinary threads) when the `main()` method's code finishes, without paying attention to the fact that the daemon thread is still running.

[Back to contents](#multithreading)

## Can the main thread of a program be made a daemon?
No. Daemon threads allow describing background processes that are needed only to serve the main threads of execution and cannot exist without them.

[Back to contents](#multithreading)

## What does it mean to _"put a thread to sleep"_?
It means suspending it for a certain period of time by calling the static method `Thread.sleep()` during its execution, passing the required amount of time in milliseconds as a parameter. Until this time expires, the thread can be taken out of the waiting state by calling `interrupt()`, which throws an `InterruptedException`.

[Back to contents](#multithreading)

## How do the two interfaces `Runnable` and `Callable` differ?
+ The `Runnable` interface appeared in Java 1.0, and the `Callable` interface was introduced in Java 5.0 as part of the `java.util.concurrent` library;
+ Classes implementing the `Runnable` interface for executing a task must implement the `run()` method. Classes implementing `Callable` implement the `call()` method;
+ The `Runnable.run()` method does not return any value, while `Callable.call()` returns a `Future` object, which can contain the result of the computation;
+ The `run()` method cannot throw checked exceptions, while the `call()` method can.

[Back to contents](#multithreading)

## What is `FutureTask`?
`FutureTask` is a cancellable asynchronous computation in a parallel Java application. This class provides a basic implementation of `Future`, with methods for starting and stopping the computation, methods for querying the state of the computation, and retrieving the results. The result can be obtained only when the computation has completed; the get method will block if the computation has not finished yet. `FutureTask` objects can be used to wrap `Callable` and `Runnable` objects. Since `FutureTask` implements `Runnable`, it can be passed to an `Executor` for execution.

[Back to contents](#multithreading)

## What are the differences between `CyclicBarrier` and `CountDownLatch`?
`CountDownLatch` (a countdown latch) allows any number of threads in a block of code to wait until a certain number of operations executing in other threads have completed, before they are "released" to continue their activity. The `CountDownLatch(int count)` constructor must be passed the number of operations that must be completed for the latch to "release" the blocked threads.

> An example of a `CountDownLatch` from real life is gathering an excursion group: the excursion does not start until a certain number of people have gathered.

`CyclicBarrier` implements the "Barrier" synchronization pattern. A cyclic barrier is a synchronization point at which a specified number of parallel threads meet and are blocked. As soon as all the threads have arrived, an optional action is executed (or not, if the barrier was initialized without one), and after it has been executed, the barrier is broken and the waiting threads are "released". The `CyclicBarrier(int parties)` and `CyclicBarrier(int parties, Runnable barrierAction)` constructors must be passed the number of parties that must "meet", and optionally, an action that should happen when the parties have met, but before they are "released".

> `CyclicBarrier` is an alternative to the `join()` method, which "gathers" threads only after they have finished executing.

`CyclicBarrier` is similar to `CountDownLatch`, but the main difference between them is that a "latch" can be used only once - after its counter reaches zero - while a "barrier" can be used repeatedly, even after it has been "broken".

[Back to contents](#multithreading)

## What is a _race condition_?
A __race condition__ is a design error in a multithreaded system or application in which the outcome of the work directly depends on the order in which the threads are executed. A race condition occurs when a thread that should run first loses the race and another thread runs first: the behavior of the code changes, which leads to non-deterministic errors.

[Back to contents](#multithreading)

## Is there a way to solve the _race condition_ problem?
Common ways of solving it:

+ __Using a local copy__ - copying the shared variable into a local variable of the thread. This approach works only when there is a single variable and the copying is performed atomically (in one machine instruction), using `volatile`.
+ __Synchronization__ - operations on the shared resource are performed in a synchronized block (using the `synchronized` keyword).
+ __Combining methods__ - the approaches above can be combined, copying the "dangerous" variables inside a synchronized block. On the one hand, this removes the atomicity restriction; on the other, it allows avoiding synchronized blocks that are too large.

There are no obvious ways to detect and fix race conditions. The best way to get rid of races is the correct design of a multitasking system.

[Back to contents](#multithreading)

## How do you stop a thread?
At present, Java uses a notification-based way of stopping a thread (although JDK 1.0 had several methods controlling the execution of a thread, such as `stop()`, `suspend()` and `resume()` - in later JDK versions all of them were marked as `deprecated` because of the potential threat of deadlocks).

To stop a thread correctly, you can use the `Thread` class method `interrupt()`. This method sets an internal interrupt status flag. Later, the state of this flag can be checked with the `isInterrupted()` method or `Thread.interrupted()` (for the current thread). The `interrupt()` method can also take a thread out of the waiting or sleeping state. That is, if the `sleep()` or `wait()` methods were called on the thread, its current state is interrupted and an `InterruptedException` is thrown. In this case the flag is not set.

The scheme of action in this case is as follows:

+ Implement the thread.
+ Periodically check the interrupt status in the thread by calling `isInterrupted()`.
+ If the state of the flag has changed or an exception was thrown during waiting/sleeping, then the thread is being stopped from outside.
+ Decide whether to continue working (if for some reason it is impossible to stop) or to release the resources held by the thread and finish execution.

A possible problem with this approach is blocking on thread I/O. If the thread is blocked on reading data, calling `interrupt()` will not get it out of that state. Solutions differ depending on the type of data source. If reading is done from a file, a long-term block is extremely unlikely, and then you can simply wait for the `read()` method to return. If the reading is somehow related to the network, it is worth using non-blocking I/O from Java NIO.

The second way of implementing a stop (and also a suspend) method is to create your own analog of `interrupt()`. That is, declare flags in the thread class for stopping and/or suspending, and set them by calling predefined methods from outside. The approach of action remains the same: check the flags and make decisions when they change. The disadvantages of this approach are as follows. First, threads in the waiting state cannot be "revived" this way. Second, setting the flag by one thread does not at all mean that the second thread will see it immediately. To improve performance, the virtual machine uses the thread's data cache, as a result of which the update of the variable for the second thread may happen after an indefinite period of time (although declaring the flag variable as `volatile` is an acceptable solution).

[Back to contents](#multithreading)

## Why is the `Thread.stop()` method not recommended?
When a thread is forcibly stopped (or suspended), `stop()` interrupts the thread at a non-deterministic point of execution, and as a result it becomes completely unclear what to do with the resources belonging to it. The thread may have opened a network connection - what should be done with the data that has not yet been read? Where is the guarantee that after the thread is started again (in case of suspension) it will be able to finish reading them? If the thread was holding a shared resource lock, how do you release this lock, and won't forcibly releasing it lead to a violation of the system's consistency? The same can be extended to the case of a database connection: if the thread is stopped in the middle of a transaction, who will close it? Who and how will release the resources?

[Back to contents](#multithreading)

## What happens when an exception is thrown in a thread?
+ If the exception is not caught, the thread "dies" (goes into the dead state).
+ If an uncaught exception handler is set, it takes control. `Thread.UncaughtExceptionHandler` is an interface, defined as a nested interface for handlers that are invoked when a thread abruptly stops due to an uncaught exception. If a thread is about to stop because of an uncaught exception, the JVM checks it for an `UncaughtExceptionHandler`, using `Thread.getUncaughtExceptionHandler()`, and if one is found, calls its `uncaughtException()` method, passing the thread and the exception as arguments.

[Back to contents](#multithreading)

## What is the difference between `interrupted()` and `isInterrupted()`?
The mechanism of interrupting a thread in Java is implemented using an internal flag known as the interrupt status. Interrupting a thread by calling `Thread.interrupt()` sets this flag. The `Thread.interrupted()` and `isInterrupted()` methods allow you to check whether a thread has been interrupted.

When an interrupted thread checks the interrupt status by calling the static method `Thread.interrupted()`, the interrupt status is reset.

The non-static `isInterrupted()` method is used by one thread to check the interrupt status of another thread without changing the interrupt flag.

[Back to contents](#multithreading)

## What is a _"thread pool"_?
Creating a thread is an expensive operation in terms of time and resources. The number of threads that can be started within one process is also limited. To avoid these problems and to manage a large number of threads more efficiently in general, Java implemented the thread pool mechanism. A pool is created at application startup, and afterwards threads for handling requests are taken from it and reused. Thus, threads are not lost, and the application can be balanced by the number of threads and the frequency of their creation.

Starting with Java 1.5, the Java API provides the `Executor` framework, which allows creating various types of thread pools:

+ `Executor` - a simplified pool interface, containing one method for submitting a task for execution;
+ `ExecutorService` - an extended pool interface, with the ability to shut down all threads;
+ `AbstractExecutorService` - a base class of the pool, implementing the `ExecutorService` interface;
+ `Executors` - a factory of objects related to thread pools, including the ability to create the main types of pools;
+ `ThreadPoolExecutor` - a thread pool with flexible configuration, can serve as a base class for non-standard pools;
+ `ForkJoinPool` - a pool for executing tasks of type `ForkJoinTask`;
+ ... and others.

The `Executors` methods for creating pools:

+ `newCachedThreadPool()` - if there is a free thread, the task is executed in it; otherwise a new thread is added to the pool. Threads that have not been used for more than a minute are terminated and removed from the cache. The pool size is unlimited. Intended for executing many small asynchronous tasks;
+ `newCachedThreadPool(ThreadFactory threadFactory)` - the same as the previous one, but with a custom thread factory;
+ `newFixedThreadPool(int nThreads)` - creates a pool with the specified number of threads. If new tasks are added when all threads are busy, they are stored in a queue to be executed later. If one of the threads terminates due to an error, another thread is started in its place. Threads live until the pool is explicitly closed by the `shutdown()` method;
+ `newFixedThreadPool(int nThreads, ThreadFactory threadFactory)` - the same as the previous one, but with a custom thread factory;
+ `newSingleThreadScheduledExecutor()` - a single-threaded pool with the ability to execute a task after a specified time or to execute periodically. If the thread was terminated because of any errors, a new thread will be created to execute the next task;
+ `newSingleThreadScheduledExecutor(ThreadFactory threadFactory)` - the same as the previous one, but with a custom thread factory;
+ `newScheduledThreadPool(int corePoolSize)` - a pool for executing tasks after a specified time or periodically;
+ `newScheduledThreadPool(int corePoolSize, ThreadFactory threadFactory)` - the same as the previous one, but with a custom thread factory;
+ `unconfigurableExecutorService(ExecutorService executor)` - a wrapper around a pool that forbids changing its configuration;

[Back to contents](#multithreading)

## What size should a thread pool be?
When configuring the size of a thread pool, it is important to avoid two mistakes: too few threads (the queue of tasks to execute will grow, consuming a lot of memory) or too many threads (slowing down the whole system because of frequent context switches).

The optimal size of a thread pool depends on the number of available processors and the nature of the tasks in the work queue. On an N-processor system, for a work queue that executes exclusively CPU-bound tasks, maximum CPU utilization can be achieved with a pool of N or N+1 threads.
For tasks that may wait for I/O (input/output), for example a task that reads an HTTP request from a socket, the pool may need to be larger than the number of available processors, because not all threads will be working all the time. Using profiling, you can estimate the ratio of waiting time (`WT`) to processing time (`ST`) for a typical request. If this ratio is called `WT/ST`, then for an N-processor system about `N*(1 + WT/ST)` threads are needed for full CPU utilization.

CPU usage is not the only factor important when tuning the thread pool size. As the pool grows, you may run into limits of the scheduler, available memory, or other system resources, such as the number of sockets, open file descriptors, or database connections.

[Back to contents](#multithreading)

## What will happen if the thread pool queue is already full but a new task is submitted?
If the thread pool queue is full, the submitted task is "rejected". For example, the `submit()` method of `ThreadPoolExecutor` throws a `RejectedExecutionException`, after which the `RejectedExecutionHandler` is invoked.

[Back to contents](#multithreading)

## What is the difference between the `submit()` and `execute()` methods of a thread pool?
Both methods are ways of submitting a task to a thread pool, but there is a small difference between them.

`execute(Runnable command)` is defined in the `Executor` interface; it executes the submitted task and returns nothing.

`submit()` is an overloaded method defined in the `ExecutorService` interface. It can accept tasks of types `Runnable` and `Callable` and returns a `Future` object, which can be used to control and manage the execution process and to get its result.

[Back to contents](#multithreading)

## What are the differences between the stack and the heap from the multithreading point of view?
__The stack__ is a memory area closely associated with threads. Each thread has its own stack, which stores local variables, method parameters and the call stack. A variable stored in the stack of one thread is not visible to another.

__The heap__ is a shared memory area that is divided among all threads. Objects, whether local or of any other level, are created in the heap. To improve performance, a thread usually caches values from the heap in its stack; in this case the `volatile` keyword is used to tell the thread that the variable should be read from the heap.

[Back to contents](#multithreading)

## How can data be shared between two threads?
Data can be shared between threads using a common object or concurrent data structures, for example a `BlockingQueue`.
The `Exchanger` synchronizer class is designed to exchange data between threads. It is parameterized by the data type that the threads must exchange.
Data exchange is performed using the single method of this class, `exchange()`. To work with it, you need to pass an instance of the Exchanger class to the constructors of the threads and access it in the `run()` method. This method blocks the thread until the other thread passes its data to the Exchanger.

[Back to contents](#multithreading)

## Which JVM launch parameter is used to control the thread stack size?
`-Xss`

[Back to contents](#multithreading)

## How do you get a thread dump?
HotSpot-based Java runtimes generate dumps only in the HPROF format. The developer has several interactive methods of generating dumps and one event-based method.

Interactive methods:

+ Using <kbd>Ctrl+Break</kbd>: if the command-line option `-XX:+HeapDumpOnCtrlBreak` is set for the running application, an HPROF dump is generated along with the thread dump when the `Ctrl+Break` or `SIGQUIT` event occurs (usually generated with _kill -3_), which is initiated from the console. This option may not be available in some versions. In this case you can try the following option:
`-Xrunhprof:format=b,file=heapdump.hprof`
+ Using the _jmap_ tool: the _jmap_ utility, shipped in the `/bin/` directory of the JDK, allows requesting an HPROF dump from a running process.
+ Using the operating system: to create a core file you can use the non-destructive _gcore_ command or the destructive _kill -6_ or _kill -11_ commands. Then extract the heap dump from the core file using the _jmap_ utility.
+ Using the _JConsole_ tool: the `dumpHeap` operation is provided in _JConsole_ as the `HotSpotDiagnostic` MBean component. This operation requests generation of an HPROF dump.

Event-based method:

+ The `OutOfMemoryError` event: if the command-line option `-XX:+HeapDumpOnOutOfMemoryError` is set for the running application, an HPROF dump is generated when an `OutOfMemoryError` occurs. This is the ideal method for "production" systems, since it is practically mandatory for diagnosing memory problems and causes no constant performance overhead. In older releases of HotSpot-based Java runtimes there is no limit on the number of heap dumps per JVM for this event; in newer releases no more than one heap dump is allowed for this event per JVM launch.

[Back to contents](#multithreading)

## What is a _ThreadLocal variable_?
`ThreadLocal` is a class that allows having one variable with a different value for each of the threads.

Each thread - that is, each instance of the `Thread` class - has an associated table of _ThreadLocal variables_. The keys of the table are references to `ThreadLocal` objects, and the values are references to the objects "captured" by the ThreadLocal variables. That is, ThreadLocal variables differ from ordinary variables in that each thread has its own, individually initialized instance of the variable. The value can be accessed through the `get()` or `set()` methods.

For example, if we declare a ThreadLocal variable: `ThreadLocal<Object> locals = new ThreadLocal<Object>();`, and then, in a thread, call `locals.set(myObject)`, then the key of the table will be the reference to the `locals` object, and the value will be the reference to the `myObject` object. Meanwhile, another thread can "put" a different value inside `locals`.

Note that `ThreadLocal` isolates references to objects, not the objects themselves. If the references isolated inside the threads point to the same object, collisions are possible.

It is also important to note that, since ThreadLocal variables are isolated in threads, the initialization of such a variable must take place in the same thread in which it will be used. It is a mistake to initialize such a variable (calling the `set()` method) in the main thread of the application, because in this case the value passed to the `set()` method will be "captured" for the main thread, and calling the `get()` method in the target thread will return `null`.

[Back to contents](#multithreading)

## What are the differences between `synchronized` and `ReentrantLock`?
Java 5 introduced the `Lock` interface, which provides more efficient and fine-grained control over resource locking. `ReentrantLock` is a common implementation of `Lock`, which provides a `Lock` with the same basic behavior and semantics as `synchronized`, but with extended capabilities, such as lock polling, waiting to acquire a lock for a given duration, and interruptible lock waiting. In addition, it offers much higher performance under high _contention_.

What is meant by a reentrant lock? Simply that there is a counter associated with the lock, and if the thread that holds the lock acquires it again, the counter is incremented, and then, for a real unlock, the lock must be released twice. This is similar to the semantics of `synchronized`: if a thread enters a synchronized block protected by a monitor that is already owned by the thread, the thread is allowed to continue working, and the lock is not released when it leaves the second (or subsequent) synchronized block; it is released only when it leaves the first synchronized block it entered under the protection of the monitor.

```java
Lock lock = new ReentrantLock();

lock.lock();
try { 
  // update object state
}
finally {
  lock.unlock(); 
}
```

+ The implementation of `ReentrantLock` is much more scalable under contention than the implementation of `synchronized`. This means that when many threads compete for the lock, the overall throughput is usually better with `ReentrantLock` than with `synchronized`. The JVM needs less time to establish the order of threads and more time for actual execution.
+ With `ReentrantLock` (as with other `Lock` implementations) the lock must be released in a `finally` block (otherwise, if the protected code threw an exception, the lock would not be released). When using synchronization, the JVM guarantees that the locks are released automatically.

To sum up, when there is no contention for the lock, or it is very low, `synchronized` may be faster. If there is noticeable contention for access to the resource, `ReentrantLock` will most likely give some advantage.

[Back to contents](#multithreading)

## What is `ReadWriteLock`?
`ReadWriteLock` is an interface extending the base `Lock` interface. It is used to improve performance in a multithreaded process and operates with a pair of related locks (one for read operations, the other for write operations). The read lock can be held simultaneously by several reading threads, until a writing thread appears. The write lock is exclusive.

There is a class `ReentrantReadWriteLock` that implements the `ReadWriteLock` interface, which supports up to 65535 write locks and up to the same number of read locks.

```java
ReadWriteLock rwLock = new ReentrantReadWriteLock();
Lock rLock = rwLock.readLock();
Lock wLock = rwLock.writeLock();

wLock.lock();
try {
    // exclusive write
} finally {
    wLock.unlock();
}
        
rLock.lock();
try {
    // shared reading
} finally {
    rLock.unlock();
}        
```

[Back to contents](#multithreading)

## What is a _"blocking method"_?
A __blocking method__ is a method that blocks until the task is completed. For example, the `accept()` method of `ServerSocket` blocks while waiting for a client to connect. Here blocking means that control does not return to the calling method until the task is completed. There are also asynchronous or non-blocking methods, which may complete before the task is finished.

[Back to contents](#multithreading)

## What is the _"Fork/Join framework"_?
The Fork/Join framework, introduced in JDK 7, is a set of classes and interfaces that allow taking advantage of the multiprocessor architecture of modern computers. It is designed for tasks that can be recursively split into small subtasks, which can be solved in parallel.

+ Fork stage: a large task is divided into several smaller subtasks, which in turn are divided into even smaller ones. This continues until the task becomes trivial and can be solved sequentially.
+ Join stage: then (optionally) comes the "folding" process - the solutions of the subtasks are combined in some way until the solution of the whole task is obtained.

The solution of all subtasks (including the splitting into subtasks itself) happens in parallel.

> For some tasks the Join stage is not required. For example, for a parallel QuickSort, the array is recursively divided into smaller and smaller ranges until it degenerates into the trivial case of 1 element. Although in a sense Join is needed here too, because it is still necessary to wait until all subtasks have finished executing.

Another remarkable advantage of this framework is that it uses the work-stealing algorithm: threads that have finished their own subtasks can "steal" subtasks from other threads that are still busy.

[Back to contents](#multithreading)

## What is `Semaphore`?
Semaphore is a new type of synchronizer: a counting semaphore that implements the Semaphore synchronization pattern. Access is controlled using a counter: the initial value of the counter is set in the constructor when the synchronizer is created. When a thread enters the given block of code, the counter value is decreased by one; when the thread leaves it, the counter is increased. If the counter value is zero, the current thread is blocked until someone leaves the protected block. A Semaphore is used to protect expensive resources that are available in limited quantity, for example database connections in a pool.

[Back to contents](#multithreading)

## What is the _double checked locking Singleton_?
__Double checked locking Singleton__ is one of the ways of creating a thread-safe class implementing the Singleton pattern. This method tries to optimize performance by locking only when the singleton instance is created for the first time.

```java
class DoubleCheckedLockingSingleton {
    private static volatile DoubleCheckedLockingSingleton instance;

    static DoubleCheckedLockingSingleton getInstance() {
        DoubleCheckedLockingSingleton current = instance;
        if (current == null) {
            synchronized (DoubleCheckedLockingSingleton.class) {
                current = instance;

                if (current == null) {
                    instance = current = new DoubleCheckedLockingSingleton();
                }
            }
        }
        return current;
    }
}
```

It should be noted that the `volatile` modifier is mandatory. The problem with Double Checked Locking lies in the Java memory model, more precisely in the order of object creation: it is possible that another thread gets and starts using a not fully constructed object (based on the condition that the reference is not null). Although this problem was partially solved in JDK 1.5, the recommendation to use `volatile` for Double Checked Locking still stands.

[Back to contents](#multithreading)

## How do you create a thread-safe Singleton?
+ __Static field__

```java
public class Singleton {
	public static final Singleton INSTANCE = new Singleton();
}
```

+ __Enum__

```java
public enum Singleton {
	INSTANCE;
}
```

+ __Synchronized Accessor__

```java
public class Singleton {
	private static Singleton instance;
	
	public static synchronized Singleton getInstance() {
		if (instance == null) {
			instance = new Singleton();
		}
		return instance;
	}
}
```

+ __Double Checked Locking & `volatile`__

```java
public class Singleton {
        private static volatile Singleton instance;
	
        public static Singleton getInstance() {
		Singleton localInstance = instance;
		if (localInstance == null) {
			synchronized (Singleton.class) {
				localInstance = instance;
				if (localInstance == null) {
					instance = localInstance = new Singleton();
				}
			}
		}
		return localInstance;
	}
}
```

+ __On Demand Holder Idiom__

```java
public class Singleton {
		
	public static class SingletonHolder {
		public static final Singleton HOLDER_INSTANCE = new Singleton();
	}
		
	public static Singleton getInstance() {
		return SingletonHolder.HOLDER_INSTANCE;
	}
}
```

[Back to contents](#multithreading)

## What are immutable objects useful for?
Immutability helps to simplify writing multithreaded code. An immutable object can be used without any synchronization. Unfortunately, Java has no `@Immutable` annotation that makes an object immutable; developers have to create the class with the necessary characteristics themselves. To do this, some general principles must be followed: initialization of all fields only in the constructor, no `setX()` methods that change the fields of the class, no leaking of references, organization of a separate storage for copies of mutable objects, and so on.

[Back to contents](#multithreading)

## What is _busy spin_?
__Busy spin__ is a technique programmers use to make a thread wait for a certain condition. Unlike the traditional `wait()`, `sleep()` or `yield()` methods, which imply giving up processor time, this method instead executes an empty loop. This is necessary to preserve the processor cache, because on multicore systems there is a chance that a suspended thread will continue its execution on another core, and this entails rebuilding the state of the processor cache, which is a rather expensive procedure.

[Back to contents](#multithreading)

## List the principles you follow in multithreaded programming.
When writing multithreaded programs, certain rules should be followed, which help ensure good application performance combined with convenient debugging and ease of further maintenance of the code.

+ Always give meaningful names to your threads. The process of debugging, finding errors or tracing an exception in multithreaded code is quite a complex task. `OrderProcessor`, `QuoteProcessor` or `TradeProcessor` are much more informative than `Thread1`, `Thread2` and `Thread3`. The name should reflect the task performed by the thread.
+ Avoid locks or try to reduce the scope of synchronization. Locking is expensive, and context switching is even more resource-intensive. Try to avoid synchronization and locking as much as possible, and organize the critical section in the minimum necessary volume. Therefore a synchronized block is always preferable to a synchronized method, additionally giving the ability of absolute control over the scope of the lock.
+ Handle thread interruption with special care. Nothing is worse than a resource left locked, or a system left in an inconsistent state because of an unconfirmed transaction.
+ Remember exception handling. Thrown `InterruptedException`s must be handled adequately, not simply suppressed. Also do not neglect `Thread.UncaughtExceptionHandler`. When using a thread pool, remember that it often simply "swallows" exceptions. So, if you submitted a `Runnable` for execution, you must be sure to put the task's code inside a `try-catch` block. If a `Callable` is placed in the pool's queue, make sure the result is always retrieved using the blocking `get()`, so that in case of an exception there is an opportunity to rethrow what happened.
+ Choose synchronizers over `wait()` and `notify()`. First, synchronizers such as `CountDownLatch`, `Semaphore`, `CyclicBarrier` or `Exchanger` simplify writing code. It is very difficult to implement a complex control flow using `wait()` and `notify()`. Second, these classes are written and maintained by real experts, and there is a chance that in later JDK versions they will be optimized internally or replaced with a more efficient external implementation.
+ Almost always, using concurrent collections is more advantageous than using synchronized collections, because the former are more modern (they use all the language innovations available at the time they were written) and more scalable than their synchronized counterparts.

[Back to contents](#multithreading)

## Which of the following statements about threads is incorrect?
1. If the `start()` method is called twice on the same `Thread` object, an exception is thrown at runtime.
2. The order in which threads were started may not coincide with the order in which they actually execute.
3. If the `run()` method is called directly on a `Thread` object, an exception is thrown at runtime.
4. If the `sleep()` method is called for a thread during the execution of synchronized code, the lock is not released.

Correct answer: 3. If the `run()` method is called directly on a `Thread` object, no exception is thrown at runtime. However, the code written in the `run()` method will be executed by the current thread, not by a new one. Thus, the correct way to start a thread is to call the `start()` method, which causes the `run()` method to be executed by a new thread.

Calling the `start()` method twice on the same `Thread` object will throw an `IllegalThreadStateException` at runtime, therefore statement 1 is true. Statement 2 is true, since the order in which threads are executed is determined by the Thread Scheduler, regardless of which thread was started first. Statement 4 is true, since a thread does not release the locks it holds when it goes into the Waiting state.

[Back to contents](#multithreading)

## Given 3 threads T1, T2 and T3. How do you make them execute in the sequence T1, T2, T3?
This sequence of execution can be achieved in many ways, for example simply by using the `join()` method to start a thread at the moment when another has already finished its execution. To implement the given sequence, you need to start the last thread first, and then call the `join()` method in reverse order: T3 calls `T2.join`, and T2 calls `T1.join`, so T1 finishes first and T3 last.

[Back to contents](#multithreading)

## Write a minimal non-blocking stack (only two methods - `push()` and `pop()`).
```java
class NonBlockingStack<T> {
    private final AtomicReference<Element> head = new AtomicReference<>(null);

    NonBlockingStack<T> push(final T value) {
        final Element current = new Element();
        current.value = value;
        Element recent;
        do {
            recent = head.get();
            current.previous = recent;
        } while (!head.compareAndSet(recent, current));
        return this;
    }

    T pop() {
        Element result;
        Element previous;
        do {
            result = head.get();
            if (result == null) {
                return null;
            }
            previous = result.previous;
        } while (!head.compareAndSet(result, previous));
        return result.value;
    }

    private class Element {
        private T value;
        private Element previous;
    }
}
```

[Back to contents](#multithreading)

## Write a minimal non-blocking stack (only two methods - `push()` and `pop()`) using `Semaphore`.
```java
class SemaphoreStack<T> {
    private final Semaphore semaphore = new Semaphore(1);
    private Node<T> head = null;

    SemaphoreStack<T> push(T value) {
        semaphore.acquireUninterruptibly();
        try {
            head = new Node<>(value, head);
        } finally {
            semaphore.release();
        }

        return this;
    }

    T pop() {
        semaphore.acquireUninterruptibly();
        try {
            Node<T> current = head;
            if (current != null) {
                head = head.next;
                return current.value;
            }
            return null;
        } finally {
            semaphore.release();
        }
    }

    private static class Node<E> {
        private final E value;
        private final Node<E> next;

        private Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }
}
```

[Back to contents](#multithreading)

## Write a minimal non-blocking ArrayList (only four methods - `add()`, `get()`, `remove()`, `size()`).
```java
class NonBlockingArrayList<T> {
    private volatile Object[] content = new Object[0];

    NonBlockingArrayList<T> add(T item) {
        return add(content.length, item);
    }

    NonBlockingArrayList<T> add(int index, T item) {
        if (index < 0) {
            throw new IllegalArgumentException();
        }
        boolean needsModification = index > content.length - 1;
        if (!needsModification) {
            if (item == null) {
                needsModification = content[index] != null;
            } else {
                needsModification = !item.equals(content[index]);
            }
        }
        if (needsModification) {
            final Object[] renewed = Arrays.copyOf(content, Math.max(content.length, index + 1));
            renewed[index] = item;
            content = renewed;
        }
        return this;
    }

    NonBlockingArrayList<T> remove(int index) {
        if (index < 0 || index >= content.length) {
            throw new IllegalArgumentException();
        }
        int size = content.length - 1;
        final Object[] renewed = new Object[size];
        System.arraycopy(content, 0, renewed, 0, index);
        if (index + 1 < size) {
            System.arraycopy(content, index + 1, renewed, index, size - index);
        }
        content = renewed;
        return this;
    }

    T get(int index) {
        return (T) content[index];
    }

    int size() {
        return content.length;
    }
}
```

[Back to contents](#multithreading)

## Write a thread-safe implementation of a class with a non-blocking method `BigInteger next()` that returns the elements of the sequence `[1, 2, 4, 8, 16, ...]`.
```java
class PowerOfTwo {
    private AtomicReference<BigInteger> current = new AtomicReference<>(null);
    
    BigInteger next() {
        BigInteger recent, next;
        do {
            recent = current.get();
            next = (recent == null) ? BigInteger.valueOf(1) : recent.shiftLeft(1);
        } while (!current.compareAndSet(recent, next));
        return next;
    }
}
```
[Back to contents](#multithreading)

## Write the simplest multithreaded bounded buffer using `synchronized`.
```java
class QueueSynchronized<T> {
    private volatile int size = 0;
    private final Object[] content;
    private final int capacity;

    private int out;
    private int in;

    private final Object isEmpty = new Object();
    private final Object isFull = new Object();

    QueueSynchronized(final int capacity) {
        this.capacity = capacity;
        content = new Object[this.capacity];
        out = 0;
        in = 0;
        size = 0;
    }

    private int cycleInc(int index) {
        return (++index == capacity)
                ? 0
                : index;
    }

    @SuppressWarnings("unchecked")
    T get() throws InterruptedException {
        if (size == 0) {
            synchronized (isEmpty) {
                while (size < 1) {
                    isEmpty.wait();
                }
            }
        }
        try {
            synchronized (this) {
                final Object value = content[out];
                content[out] = null;
                if (size > 1) {
                    out = cycleInc(out);
                } 
                size--;
                return (T) value;
            }
        } finally {
            synchronized (isFull) {
                isFull.notify();
            }
        }
    }

    QueueSynchronized<T> put(T value) throws InterruptedException {
        if (size == capacity) {
            synchronized (isFull) {
                while (size == capacity) {
                    isFull.wait();
                }
            }
        }
        synchronized (this) {
            if (size == 0) {
                content[in] = value;
            } else {
                in = cycleInc(in);
                content[in] = value;
            }
            size++;
        }
        synchronized (isEmpty) {
            isEmpty.notify();
        }
        return this;
    }
}
```
[Back to contents](#multithreading)

## Write the simplest multithreaded bounded buffer using `ReentrantLock`.
```java
class QueueReentrantLock<T> {

    private volatile int size = 0;
    private final Object[] content;
    private final int capacity;

    private int out;
    private int in;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition isEmpty = lock.newCondition();
    private final Condition isFull = lock.newCondition();

    QueueReentrantLock(int capacity) {
        try {
            lock.lock();
            this.capacity = capacity;
            content = new Object[capacity];
            out = 0;
            in = 0;
        } finally {
            lock.unlock();
        }
    }

    private int cycleInc(int index) {
        return (++index == capacity)
                ? 0
                : index;
    }

    @SuppressWarnings("unchecked")
    T get() throws InterruptedException {
        try {
            lock.lockInterruptibly();
            if (size == 0) {
                while (size < 1) {
                    isEmpty.await();
                }
            }
            final Object value = content[out];
            content[out] = null;
            if (size > 1) {
                out = cycleInc(out);
            }
            size--;
            isFull.signal();
            return (T) value;
        } finally {
            lock.unlock();
        }
    }

    QueueReentrantLock<T> put(T value) throws InterruptedException {
        try {
            lock.lockInterruptibly();
            if (size == capacity) {
                while (size == capacity) {
                    isFull.await();
                }
            }
            if (size == 0) {
                content[in] = value;
            } else {
                in = cycleInc(in);
                content[in] = value;
            }
            size++;
            isEmpty.signal();
        } finally {
            lock.unlock();
        }
        return this;
    }
}
```

[Back to contents](#multithreading)

# Sources
+ [Habr - Multithreading in Java](https://habrahabr.ru/post/164487/)
+ [IBM DeveloperWorks - Task execution in multithreaded mode](https://www.ibm.com/developerworks/ru/library/l-java_universe_multithreading_tasks/)
+ [Notes of a sober practitioner](http://www.skipy.ru/technics/synchronization.html)
+ [IBM DeveloperWorks - SCJP](https://www.ibm.com/developerworks/ru/edu/j-scjp/section8.html)
+ [JavaRush](http://info.javarush.ru/KapChook/2015/02/15/Перевод-Топ-50-интервью-вопросов-по-нитям-Часть-1-.html)
+ [Habr - Reference on the `java.util.concurrent.*` synchronizers](https://habrahabr.ru/post/277669/)
+ [Blog of a harsh Chelyabinsk programmer](http://samolisov.blogspot.ru/2011/04/threadlocal.html)
+ [IBM DeveloperWorks - More flexible, scalable locking in JDK 5.0](http://www.ibm.com/developerworks/ru/library/j-jtp10264/)
+ [Habr - Correct Singleton in Java](https://habrahabr.ru/post/129494/)
+ [duct-tape-architect.ru](http://www.duct-tape-architect.ru/?p=294#3__171_187___Java_HotSpot_JVM6)

[Interview questions](README.md)
