[Interview questions](README.md)

# Testing
+ [What is _"unit testing"_?](#what-is-unit-testing)
+ [What is _"integration testing"_?](#what-is-integration-testing)
+ [How does integration testing differ from unit testing?](#how-does-integration-testing-differ-from-unit-testing)
+ [What kinds of test objects exist?](#what-kinds-of-test-objects-exist)
+ [How does a _stub_ differ from a _mock_?](#how-does-a-stub-differ-from-a-mock)
+ [What are _"fixtures"_?](#what-are-fixtures)
+ [What fixture annotations exist in JUnit?](#what-fixture-annotations-exist-in-junit)
+ [What is the `@Ignore` annotation in JUnit used for?](#what-is-the-ignore-annotation-in-junit-used-for)

## What is _"unit testing"_?
__Unit/component testing (unit testing)__ is a programming process that checks the correctness of individual modules of the program's source code. The idea is to write tests for every non-trivial function or method. This makes it possible to check quickly whether a new code change has led to a regression, that is, to new errors in parts of the program that were already tested, and it also makes such errors easier to find and fix.

Unit tests can be roughly divided into two groups:

+ _state-based tests_, which check that the called method of an object worked correctly by checking the state of the tested object after the method call.

+ _interaction tests_, in which the tested object manipulates other objects. They are used when it is necessary to make sure that the tested object interacts with other objects correctly.

[Back to contents](#testing)

## What is _"integration testing"_?
__Integration testing__ is testing that checks the operability of two or more modules of a system together - that is, several objects as a single unit. In interaction tests, by contrast, a specific object is tested, and how exactly it interacts with external dependencies.

[Back to contents](#testing)

## How does integration testing differ from unit testing?
From a technological point of view, integration testing is a quantitative extension of unit testing, because, just like unit testing, it works with the interfaces of modules and subsystems and requires creating a test environment, including stubs in place of missing modules. The main difference between unit and integration testing lies in their goals, that is, in the types of defects they detect, which in turn determine the strategy for choosing input data and analysis methods.

> Suppose there is a class that, under certain conditions, interacts with a web service through a dependent object. We need to check that a certain method of the dependent object is really called. If we pass as the dependent class:

> + a real class that works with the web service, it will be integration testing.

> + a stub, it will be state testing.

> + a spy, and at the end of the test check that the certain method of the dependent object was really called, it will be an interaction test.

[Back to contents](#testing)

## What kinds of test objects exist?
__dummy__ - an object that is usually passed to the tested class as a parameter, but has no behavior: nothing happens to it and none of its methods are called.

> Examples of dummy objects are `new Object()`, `null`, «Ignored String», etc.

__fake object__ is used mainly to speed up the start of resource-intensive tests and replaces a heavyweight external dependency with its lightweight implementation.

> The main examples are a database emulator (fake database) or a fake web service.

__test stub__ is used to get data from an external dependency, substituting it. The stub ignores all data coming from the tested object and returns a predefined result.

> Does the tested object read from a configuration file? Then we pass it a stub `ConfigFileStub` that returns test configuration lines without accessing the file system.

__test spy__ is a kind of stub that can record the calls made to it from the tested system, in order to check them for correctness at the end of the test. The number, composition and content of the call parameters are recorded.

> If there is a need to check that a certain method of the tested class was called exactly once, a spy is exactly what we need.

__mock object__ is similar to a _spy_, but has extended functionality, with predefined behavior and reactions to calls.

[Back to contents](#testing)

## How does a _stub_ differ from a _mock_?
_stub_ is used as a stub for services, methods, classes, etc. with a pre-programmed response to calls.

_mock_ substitutes the results of a call, checks the very fact of interaction, and records and controls it.

[Back to contents](#testing)

## What are _"fixtures"_?
__Fixtures__ are the state of the testing environment that is required for the test to run successfully. The main task of fixtures is to prepare the test environment with a predefined/known state, to guarantee the repeatability of the testing process.

[Back to contents](#testing)

## What fixture annotations exist in JUnit?

+ `@BeforeClass` - defines code that must be executed once before running the set of test methods.
+ `@AfterClass` - code executed once after the set of test methods has run.
+ `@Before` - defines code that must be executed every time before any test method is run.
+ `@After` - code executed every time after any test method has run.

[Back to contents](#testing)

## What is the `@Ignore` annotation in JUnit used for?
`@Ignore` tells JUnit to skip this test method.

[Back to contents](#testing)

# Sources
+ [Wikipedia](https://ru.wikipedia.org/wiki/Тестирование_программного_обеспечения)
+ [Habrahabr](https://habrahabr.ru/post/116372/)
+ [Intuit](http://www.intuit.ru/department/se/testing/5/2.html)

[Interview questions](README.md)
