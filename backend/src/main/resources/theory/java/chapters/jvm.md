## JVM
+ [What the JVM is responsible for](jvm.md#what-the-jvm-is-responsible-for)
+ [Classloader](jvm.md#classloader)
+ [Run-time data areas](jvm.md#run-time-data-areas)
+ [Frames](jvm.md#frames)
+ [Execution Engine](jvm.md#execution-engine)
+ [Useful links](jvm.md#useful-links)

## What the _JVM_ is responsible for:

+ Loading, verifying and executing bytecode;
+ Providing the runtime environment for executing bytecode;
+ Managing memory and garbage collection (Garbage collection);

The Java Virtual Machine is a mechanism that provides a runtime environment for managing Java code or applications.
The virtual machine is an independent shell for executing code, which makes it possible to run it on any OS,
without the OS affecting the program being executed.

The JVM works with two kinds of data: primitive types (**primitive types**) and reference types (**reference types**).

**Primitives**

The JVM works with primitive values (integers and floating-point numbers). In essence, the JVM is a 32-bit machine.
The `long` and `double` types, which are 64-bit, are supported natively, but occupy two units of memory in the `frame's local`
or in the operand stack, since each unit is 32 bits.
The types `boolean`, `byte`, `short` and `char` have sign extension (except `char`, which has zero extension) and work as 32-bit integers, in the same way as the `int` type.
Smaller types have only a few type-specific instructions for loading, storing and converting types.
A `boolean` value works like an 8-bit `byte` value, where 0 represents the value **false**, and 1 the value **true**.

**Reference types and values**

There are three kinds of reference types: class types, array types and interface types.
Their values are references to dynamically created class instances, arrays, or instances of classes that implement interfaces, respectively.

[Back to contents](#jvm)

## Classloader

The class loader is a part of the JRE that dynamically loads Java classes into the JVM.
Usually classes are loaded only on demand. The Java runtime system does not need to know about files and file systems
thanks to the class loader. **Delegation is an important concept** performed by the loader. The class loader
is responsible for finding libraries, reading their contents and loading the classes contained in the libraries.
This **loading** is usually done **"on demand"**, since it does not happen until the program refers to the class.
**A class with a given name can be loaded only once by a given class loader.**

When the JVM starts, three class loaders are used:
* Bootstrap class loader
* Extensions class loader
* System class loader

**The Bootstrap class loader** loads the core Java libraries located in the `<JAVA_HOME>/jre/lib` folder.
This loader is part of the JVM kernel and is written in native code.

**The Extensions class loader** loads code from the extension directories
(`<JAVA_HOME>/jre/lib/ext`, or any other directory specified by the system property `java.ext.dirs`).

**The System loader** loads code found in `java.class.path`, which is mapped to the `CLASSPATH` environment variable.
This is implemented by the class `sun.misc.Launcher$AppClassLoader`.

The class loader performs three main actions in strict order:
* Loading: finds and imports the binary data for the type.
* Linking: performs verification, preparation and (optionally) resolution.
    - Verification: ensures the correctness of the imported type.
    - Preparation: allocates memory for the class variables and initializes the memory with default values.
    - Resolution: converts symbolic references from the type into direct references.
* Initialization: runs the Java code that initializes the class variables with their proper initial values.

**Custom class loader**

A class loader is written in Java. Therefore it is possible to create your own class loader without understanding the subtle details of the JVM.
Each Java class loader has a parent class loader, defined when the new class loader instance is created, or as the default system class loader of the virtual machine.

This makes it possible to:
* load or unload classes at runtime (for example, dynamically load libraries at runtime, even from an HTTP resource).
This is an important feature for:
    - implementing scripting languages;
    - using bean builders;
    - adding a custom extension;
    - allowing several namespaces to communicate. For example, this is one of the foundations of the CORBA / RMI protocols;
* change the way bytecode is loaded (for example, you can use encrypted Java class bytecode);
* modify the loaded bytecode (for example, to weave aspects at load time when using aspect-oriented programming);

[Back to contents](#jvm)

## Run-time data areas

Run-Time Data Areas. The JVM allocates many data areas that are used during the execution of the program. Some data areas
are created by the JVM at startup and destroyed when it shuts down. Others are created for each thread and destroyed when the thread is destroyed.

**The pc Register (PCR)**

The Java virtual machine can support many threads of execution at the same time. Each Java virtual machine thread has its own pc (program counter) register.
At any moment each Java virtual machine thread executes the code of one method, namely the current method for that thread.
If this method is not native, the pc register contains the address of the Java virtual machine instruction currently being executed.

In short: for one thread there is one PCR, which is created when the thread starts. The PCR stores the address of the JVM instruction currently being executed.

**Java Virtual Machine Stacks**

Each thread in the JVM has its own stack, created at the same time as the thread. The stack in the JVM stores frames.
JVM stacks may have a fixed size or may dynamically grow and shrink according to the requirements of the computation.

**Heap**

The JVM has a heap, which is used by all threads of the Java virtual machine.
The heap is the runtime data area from which memory for all class instances and arrays is allocated.
The heap is created when the virtual machine starts. The storage for objects is reclaimed by an automatic storage management system (known as a garbage collector); objects are never explicitly freed.
The JVM does not assume any particular type of automatic storage management system, and the management method can be chosen according to the developer's system requirements.
The heap may have a fixed size or may be expanded according to the requirements of the computation, and may be shrunk if a larger heap becomes unnecessary.
The memory for the heap does not need to be contiguous.

**Method Area**

The JVM has a method area that is shared by all threads. It stores structures for each class, such as the constant pool, field and method data,
and the code for methods and constructors, including the special methods used in class and instance initialization and interface initialization.
Although the method area is logically part of the heap, simple implementations may not handle it with the garbage collector. The method area may have a
fixed size or may be expanded according to the requirements of the computation, and may be shrunk if a larger method area becomes unnecessary.

**Run-Time Constant Pool**

A run-time constant pool exists for each class or interface at runtime and is represented by the constant_pool table in the *.class file.
It contains several kinds of constants: from numeric literals known at compile time to references to methods and fields
that must be resolved at runtime. The run-time constant pool itself performs a function
similar to the symbol table of a conventional programming language, although it contains a wider range of data than a typical symbol table.
Each run-time constant pool is separated from the JVM's method area. The JVM creates the run-time constant pool together with the creation of the class or interface.

**Native Method Stacks**

An implementation of the Java virtual machine may use conventional stacks, usually called "C stacks", to support native methods (methods written in a language other than the Java programming language).

[Back to contents](#jvm)

## Frames

A frame is used to store data and partial results, as well as to perform dynamic linking, return values for methods, and dispatch exceptions.
A new frame is created each time a method is invoked. A frame is destroyed when the method invocation completes, whether that completion is normal or abrupt (it throws an uncaught exception). Frames are allocated from the stack of the thread creating the frame.
Each frame has its own array of local variables, its own operand stack, and a reference to the run-time constant pool of the class of the current method.
The sizes of the local variable array and the operand stack are determined at compile time and are provided together with the code for the method associated with the frame.
Thus the size of the frame data structure depends only on the implementation of the Java virtual machine, and the memory for these structures can be allocated all at once when the method is invoked.

Only one frame is active at any point of a given thread of control - the executing method, and this frame is called the current frame, and its method is known as the current method.
The class in which the current method is defined is the current class. Operations on local variables and the operand stack are usually performed with reference to the current frame.

A frame stops being current if its method invokes another method or if its method completes. When a method is invoked, a new frame is created and becomes current
when control transfers to the new method. When a method returns, the current frame passes the result of the method call, if any, to the previous frame.
The current frame is then discarded, as the previous frame becomes current again. Note that a frame created by a thread is local to that thread and cannot be referenced by any other thread.

**Local variables**

Each frame contains an array of variables known as its local variables. The length of the local variable array of a frame is determined at compile time
and is provided in the binary representation of the class or interface together with the code for the method associated with the frame.
A single local variable can hold a value of type: boolean, byte, char, short, int, float, reference, or returnAddress.
A pair of local variables can hold a value of type long or double.

Local variables are addressed by indexing. The index of the first local variable is zero.

A value of type long or type double occupies two consecutive local variables.

The JVM uses local variables to pass parameters when a method is invoked. When a class method is invoked, all parameters are passed in consecutive local variables,
starting with local variable 0. When an instance method is invoked, local variable 0 is always used to pass the reference to the object
on which the instance method is invoked (this in Java). Any further parameters are then passed in consecutive local variables, starting with local variable 1.

**Operand Stacks**

Each frame contains a last-in, first-out (LIFO) stack known as its operand stack. The maximum depth of the operand stack of a frame
is determined at compile time and is provided together with the code for the method associated with the frame.

The operand stack is empty when the frame containing it is created. The JVM provides instructions to load constants
or values from local variables or fields onto the operand stack. Other JVM instructions take operands from the operand stack,
operate on them, and push the result back onto the operand stack. The operand stack is also used to prepare parameters
to be passed to methods and to receive method results.

For example, the instruction **iadd** adds two int values. It requires that two int values be on top of the operand stack.
The values are removed from the stack by the **pop** operation. They are added, and their sum is pushed onto the operand stack.

**Dynamic Linking**

Each frame contains a reference to the run-time constant pool for the type of the current method in order to support dynamic linking of the method code.
The methods and variables being invoked are accessed through symbolic references from the class file.
Dynamic linking translates these symbolic method references into concrete method references, loading classes as necessary
to resolve symbols that are still undefined, and translates accesses to variables into the appropriate offsets in the storage structures
associated with the runtime location of these variables.

Late binding of methods and variables makes changes in other classes that a method uses less likely to break this code.

**Normal Method Invocation Completion**

A method invocation completes normally if that invocation does not cause an exception, either directly from the JVM or as a result of executing an explicit throw statement.
If the current method invocation completes normally, the value may be returned to the calling method.
This happens when the invoked method executes one of the return instructions, the choice of which must match the type of the returned value (if any).

In this case the current frame is used to restore the state of the caller, including its local variables and operand stack,
with the caller's program counter appropriately incremented to skip the method invocation instruction.
Execution then normally continues in the frame of the calling method with the returned value (if any) pushed onto the operand stack of that frame.

**Abrupt Method Invocation Completion**

A method invocation completes abruptly if, during the execution of a JVM instruction in the method, an exception is thrown and this exception is not handled in the method.
Execution of the **throw** instruction also causes an explicit throwing of an exception, and, if the exception is not caught by the current method,
leads to an abrupt completion of the method invocation. A method invocation that completes abruptly never returns a value to its caller.

[Back to contents](#jvm)

## Execution Engine

The bytecode assigned to the **run-time data areas** will be executed by the **execution engine**. The execution engine reads the bytecode and executes it piece by piece.

**Interpreter**

The interpreter interprets bytecode quickly, but executes slowly. The drawback of the interpreter is that when one method is called several times, it has to be interpreted anew each time.

**JIT Compiler**

The JIT compiler eliminates the drawbacks of the interpreter. The execution engine uses the interpreter's help when converting bytecode,
but when it finds repeated code, it uses the JIT compiler, which compiles the entire bytecode and turns it into native code.
This native code is used directly for repeated method calls, which improves system performance.

+ Intermediate Code Generator. Produces intermediate code.
+ Code Optimizer. Responsible for optimizing the intermediate code generated above.
+ Target Code Generator. Responsible for generating machine code or native code.
+ Profiler. A special component responsible for finding hot spots, that is, whether a method is called several times or not.

**Garbage Collector**

[Back to contents](#jvm)

## Useful links:
- https://docs.oracle.com/javase/specs/jvms/se7/html/jvms-2.html
- https://www.developer.com/java/data/understanding-the-jvm-architecture.html
- https://dzone.com/articles/understanding-jvm-internals

[Back to contents](#jvm)
