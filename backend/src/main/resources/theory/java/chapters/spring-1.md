[Interview questions](README.md)

# Spring Framework (part 1)

+ [Explain the essence of the DI or IoC pattern.](#explain-the-essence-of-the-di-or-ioc-pattern)
+ [What are the advantages of applying Dependency Injection (DI)?](#what-are-the-advantages-of-applying-dependency-injection-di)
+ [What IoC containers do you know?](#what-ioc-containers-do-you-know)
+ [How is DI implemented in the Spring Framework?](#how-is-di-implemented-in-the-spring-framework)
+ [What kinds of DI exist? Give examples.](#what-kinds-of-di-exist-give-examples)
+ [What is Spring? What parts does the Spring Framework consist of?](#what-is-spring-what-parts-does-the-spring-framework-consist-of)
+ [Name some of the design patterns used in the Spring Framework.](#name-some-of-the-design-patterns-used-in-the-spring-framework)
+ [What are some of the important features and advantages of the Spring Framework?](#what-are-some-of-the-important-features-and-advantages-of-the-spring-framework)
+ [What are the advantages of using Spring Tool Suite?](#what-are-the-advantages-of-using-spring-tool-suite)
+ [What is AOP? How does it relate to IoC?](#what-is-aop-how-does-it-relate-to-ioc)
+ [What are Aspect, Advice, Pointcut, JoinPoint and Advice Arguments in AOP?](#what-are-aspect-advice-pointcut-joinpoint-and-advice-arguments-in-aop)
+ [What is the difference between Spring AOP and AspectJ AOP?](#what-is-the-difference-between-spring-aop-and-aspectj-aop)
+ [What is the Spring IoC container?](#what-is-the-spring-ioc-container)
+ [What is a Spring bean?](#what-is-a-spring-bean)
+ [What is the purpose of the Spring Bean configuration file?](#what-is-the-purpose-of-the-spring-bean-configuration-file)
+ [What are the different ways to configure a class as a Spring Bean?](#what-are-the-different-ways-to-configure-a-class-as-a-spring-bean)
+ [What different scopes of a Spring Bean do you know?](#what-different-scopes-of-a-spring-bean-do-you-know)

## Explain the essence of the DI or IoC pattern.

Dependency injection (DI) is a design pattern and architectural model, also known as Inversion of Control (IoC). DI describes a situation in which one object implements its functionality through another object. For example, a database connection is passed to the object's constructor as an argument, instead of the constructor establishing the connection itself. There are three forms of injecting (but not types of) dependencies: setter, constructor and interface injection.

DI is a way of achieving loose coupling. IoC gives an object the ability to obtain references to its dependencies. Usually this is implemented through a lookup method. The advantage of IoC is that this model makes it possible to separate objects from the implementation of the mechanisms they use. As a result we get greater flexibility both when developing applications and when testing them.

[Back to contents](#spring-framework-part-1)

## What are the advantages of applying Dependency Injection (DI)?

The advantages of DI include:

Reduced amount of glue code. One of the biggest advantages of DI is the ability to significantly reduce the amount of code that must be written to tie the various components of an application together. Often this code is very simple - when a dependency is created, a new instance of the corresponding object must be created.

Simplified application configuration. Thanks to DI, the process of configuring the application is greatly simplified. Annotations or XML files can be used to configure classes that can be injected into other classes.

The ability to manage common dependencies in a single repository. With the traditional approach to managing dependencies in common services, such as a connection to a data source, a transaction, remote services, etc., you create instances of the dependencies (or obtain them from specific factory classes) where they are needed - inside the dependent class. This leads to the spread of dependencies across many classes in the application, which can make them difficult to change. When DI is used, all information about common dependencies is contained in a single repository (in Spring there is the option to store this information in XML files or Java classes).

Improved testability. When classes are designed for DI, it becomes possible to easily replace dependencies. This is especially useful when testing the application.

Encouraging good design decisions for applications. Generally speaking, designing for DI means designing with interfaces. Using Spring, you get a whole range of DI facilities at your disposal and can focus on building the application logic rather than on the DI supporting platform.

[Back to contents](#spring-framework-part-1)

## What IoC containers do you know?

Spring is an IoC container. Besides it there are HiveMind, Avalon, PicoContainer, etc.

[Back to contents](#spring-framework-part-1)

## How is DI implemented in the Spring Framework?

The implementation of DI in Spring is based on two key Java concepts - JavaBean components and interfaces. When using Spring as the DI provider, you get the flexibility to define the configuration of dependencies inside your applications in various ways (that is, externally in XML files, with Spring's configuration Java classes, or through Java annotations in the code). JavaBean components (also called POJO (Plain Old Java Object)) provide a standard mechanism for creating Java resources that can be configured in many ways. Thanks to DI, the amount of code needed when designing an application based on interfaces is reduced almost to zero. In addition, with interfaces you can get the maximum benefit from DI, because beans can use any implementation of an interface to satisfy their dependency.

[Back to contents](#spring-framework-part-1)

## What kinds of DI exist? Give examples.

There are two types of DI: through a setter and through a constructor.

Through a setter: usually all java beans use getters and setters for their properties:

We create an instance of the NameBean bean (for example, bean1) and set the required property, for example:

Using Spring, the implementation would look like this:

This is called DI through a setter. An example of injecting a dependency between objects:

Through a constructor: a constructor with parameters is used. For example:

Now we inject the object at the time of creating the class instance, that is:

Using Spring, this would look like this:

[Back to contents](#spring-framework-part-1)

## What is Spring? What parts does the Spring Framework consist of?

Spring is an open-source framework designed to simplify the development of enterprise applications. One of the main advantages of Spring is its layered architecture, which allows you to decide for yourself which components will be used in your application. Spring modules are built on the basis of the core container, which defines the creation, configuration and management of beans.

Main modules:

Core container - provides the core functionality of Spring. The main component of the container is BeanFactory - an implementation of the Factory pattern. BeanFactory makes it possible to separate the application configuration and the dependency information from the code.

Spring context - a configuration file that provides information about the environment for Spring. This includes enterprise services such as JNDI, EJB, internationalization, validation, etc.

Spring AOP - responsible for integrating aspect-oriented programming into the framework. Spring AOP provides the transaction management service for a Spring application.

Spring DAO - the abstraction layer of Spring JDBC DAO provides a hierarchy of exceptions and many error messages for different databases. This hierarchy simplifies exception handling and significantly reduces the amount of code you would otherwise have to write for operations such as opening and closing a connection.

Spring ORM - responsible for integrating Spring with such popular ORM frameworks as Hibernate, iBatis and JDO.

Spring Web module - classes that help simplify the development of the Web (authorization, access to Spring beans from the web).

Spring MVC framework - an implementation of the MVC pattern for building Web applications.

[Back to contents](#spring-framework-part-1)

## Name some of the design patterns used in the Spring Framework.

The Spring Framework uses many design patterns, for example:

Singleton Pattern: Creating beans with default scope.

Factory Pattern: Bean Factory classes

Prototype Pattern: Bean scopes

Adapter Pattern: Spring Web and Spring MVC

Proxy Pattern: Spring Aspect Oriented Programming support

Template Method Pattern: JdbcTemplate, HibernateTemplate etc

Front Controller: Spring MVC DispatcherServlet

Data Access Object: Spring DAO support

Dependency Injection and Aspect Oriented Programming

[Back to contents](#spring-framework-part-1)

## What are some of the important features and advantages of the Spring Framework?

The Spring Framework provides solutions to many tasks faced by Java developers and organizations that want to create an information system based on the Java platform. Because of its wide functionality, it is hard to identify the most significant structural elements it consists of. The Spring Framework is not entirely tied to the Java Enterprise platform, despite its extensive integration with it, which is an important reason for its popularity.

Relative ease of learning and using the framework in the development and support of an application.

Dependency injection (DI) and inversion of control (IoC) make it possible to write components that are independent of each other, which gives advantages in team development, portability of modules, etc.

The Spring IoC container manages the lifecycle of Spring Beans and is configured similarly to a JNDI lookup.

The Spring project contains many subprojects that cover important parts of software creation, such as web services, web programming, working with databases, file uploading, error handling and much more. All of this is configured in a uniform format and simplifies the support of the application.

[Back to contents](#spring-framework-part-1)

## What are the advantages of using Spring Tool Suite?

To simplify the process of developing Spring-based applications in Eclipse (the most commonly used IDE for developing Java applications), the Spring IDE project was created within Spring. The project is free. It is integrated with the Eclipse IDE, Spring IDE, Mylyn (a task-based development environment in Eclipse), Maven for Eclipse, and the AspectJ Development Tools.

[Back to contents](#spring-framework-part-1)

## What is AOP? How does it relate to IoC?

Aspect-oriented programming (AOP) is a programming paradigm based on the idea of separating functionality in order to better decompose a program into modules. AOP and Spring are complementary technologies that make it possible to solve complex problems by separating functionality into individual modules. AOP makes it possible to implement cross-cutting logic - that is, logic that applies to many parts of the application - in one place and to ensure that this logic is applied automatically throughout the application. Spring's approach to AOP consists of creating "dynamic proxies" for target objects and "binding" objects to a configured advice in order to execute the cross-cutting logic.

[Back to contents](#spring-framework-part-1)

## What are Aspect, Advice, Pointcut, JoinPoint and Advice Arguments in AOP?

The main concepts of AOP:

Aspect - a module or class that implements cross-cutting functionality. An aspect changes the behavior of the rest of the code by applying advice at the join points defined by some pointcut.

Advice - a fragment of code that must be executed at a particular join point. There are several types of advice; advice can be executed before, after, or instead of a join point.

Join point - a well-defined point in the running program where advice should be applied. Typical examples of join points include a method invocation, class initialization and the creation of an object instance. Many AOP implementations allow using method calls and access to object fields as join points.

Pointcut - a set of join points. A pointcut determines whether a given join point matches a given advice. The most convenient AOP implementations use the syntax of the main language to define pointcuts (for example, AspectJ uses Java signatures) and allow their reuse through renaming and combining.

Weaving is the process of actually inserting aspects at a certain point of the application code. For compile-time AOP solutions this is done at the compilation stage, usually as an additional step of the build process. Similarly, for run-time AOP solutions weaving happens dynamically at run time. AspectJ supports another weaving mechanism called load-time weaving (LTW), which intercepts the underlying JVM class loader and provides weaving into the bytecode when it is loaded by the class loader.

Target - an object whose execution flow is modified by some AOP process. The target object is often referred to as the advised object.

Introduction - the process by which the structure of an object can be changed by introducing additional methods or fields into it, or by changing the inheritance hierarchy, in order to add aspect functionality to foreign code. It is usually implemented with the help of some metaobject protocol (MOP).

[Back to contents](#spring-framework-part-1)

## What is the difference between Spring AOP and AspectJ AOP?

AspectJ is de facto the standard implementation of AOP. Spring's AOP implementation has some differences:

+ Spring AOP is somewhat simpler, because there is no need to follow the weaving process.
+ Spring AOP supports AspectJ annotations, so we can work in a Spring project in a way similar to an AspectJ project.
+ Spring AOP supports only proxy-based AOP and can use only one type of join point - Method Invocation. AspectJ supports all kinds of join points.
+ A disadvantage of Spring AOP is that it works only with its own beans that exist in the Spring Context.

[Back to contents](#spring-framework-part-1)

## What is the Spring IoC container?

At its core, IoC, and therefore DI, is aimed at offering a simple mechanism for providing the dependencies of a component (often called the collaborators of an object) and managing these dependencies throughout their lifecycle. A component that requires certain dependencies is often called a dependent object or, in the case of IoC, a target object. IoC provides services through which components can access their dependencies, and services for interacting with the dependencies during their lifetime. In general, IoC can be split into two subtypes: Dependency Injection and Dependency Lookup. Inversion of control is a large part of what Spring does, and the core of the Spring implementation is based on inversion of control, although Dependency Lookup facilities are also provided. When the Spring platform provides collaborators to a dependent object automatically, it does so using Dependency Injection. In a Spring-based application, it is always preferable to use Dependency Injection to pass collaborators to dependent objects, rather than forcing the dependent objects to obtain collaborators through lookup.

[Back to contents](#spring-framework-part-1)

## What is a Spring bean?

The term bean in Spring is used to refer to any component managed by the container. Usually beans follow the JavaBean specification at a certain level, but this is not required, especially if Constructor Injection is planned for wiring beans together. To obtain a bean instance, ApplicationContext is used. The IoC container manages the lifecycle of a Spring bean, its scope and injection.

[Back to contents](#spring-framework-part-1)

## What is the purpose of the Spring Bean configuration file?

The Spring configuration file defines all the beans that will be initialized in the Spring Context. When a Spring ApplicationContext instance is created, the configuration XML file is read and the necessary initializations specified in it are performed. Apart from the basic configuration, the file can contain descriptions of interceptors, view resolvers, localization settings, etc.

[Back to contents](#spring-framework-part-1)

## What are the different ways to configure a class as a Spring Bean?

There are several ways to work with classes in Spring: XML configuration:

Java based configuration. All settings and bean declarations are written in Java code:

To retrieve a bean from the context, the following approach is used:

Annotation based configuration. Annotations @Component, @Service, @Repository, @Controller can be used inside the code to mark classes as Spring beans. To find them and manage them with the container, a setting is written in an xml file:

[Back to contents](#spring-framework-part-1)

## What different scopes of a Spring Bean do you know?

Spring provides different bean scopes:

+ singleton - only one instance of the bean can be created. This type is used by Spring by default if nothing else is specified. Public properties of the class should be used with caution, because they will not be thread-safe.
+ prototype - a new instance is created on each request.
+ request - similar to prototype, but the name explains the use of the bean in a web application. A new instance is created for each HTTP request.
+ session - a new bean is created in the container for each new HTTP session.
+ global-session - used to create global beans at the session level for Portlet applications.

[Back to contents](#spring-framework-part-1)

[Interview questions](README.md)
