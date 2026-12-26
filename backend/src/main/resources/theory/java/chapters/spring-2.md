[Interview questions](README.md)

# Spring Framework (part 2)

+ [What is the lifecycle of a Spring Bean?](#what-is-the-lifecycle-of-a-spring-bean)
+ [Explain how BeanFactory works in Spring.](#explain-how-beanfactory-works-in-spring)
+ [How can you get the ServletContext and ServletConfig objects inside a Spring Bean?](#how-can-you-get-the-servletcontext-and-servletconfig-objects-inside-a-spring-bean)
+ [What is the role of ApplicationContext in Spring?](#what-is-the-role-of-applicationcontext-in-spring)
+ [What does a typical method implementation using Spring look like?](#what-does-a-typical-method-implementation-using-spring-look-like)
+ [What is wiring in Spring and tell me about the @Autowired annotation?](#what-is-wiring-in-spring-and-tell-me-about-the-autowired-annotation)
+ [What are the different types of autowiring in Spring?](#what-are-the-different-types-of-autowiring-in-spring)
+ [Give examples of frequently used Spring annotations.](#give-examples-of-frequently-used-spring-annotations)
+ [Can we send an object as the response of a controller handler method?](#can-we-send-an-object-as-the-response-of-a-controller-handler-method)
+ [Is a Spring bean thread-safe?](#is-a-spring-bean-thread-safe)
+ [How do you create an ApplicationContext in a Java program?](#how-do-you-create-an-applicationcontext-in-a-java-program)
+ [Can we have several Spring configuration files?](#can-we-have-several-spring-configuration-files)
+ [How do you inject a java.util.Properties into a Spring Bean?](#how-do-you-inject-a-javautilproperties-into-a-spring-bean)
+ [How is the database connection configured in Spring?](#how-is-the-database-connection-configured-in-spring)
+ [How do you configure JNDI without a datasource in applicationContext.xml?](#how-do-you-configure-jndi-without-a-datasource-in-applicationcontextxml)
+ [How can transactions be managed in Spring?](#how-can-transactions-be-managed-in-spring)
+ [How does Spring support DAO?](#how-does-spring-support-dao)
+ [How do you integrate Spring and Hibernate?](#how-do-you-integrate-spring-and-hibernate)
+ [How are Hibernate mapping files specified in Spring?](#how-are-hibernate-mapping-files-specified-in-spring)
+ [How do you add Spring support to a web application](#how-do-you-add-spring-support-to-a-web-application)
+ [Can xyz.xml be used instead of applicationContext.xml?](#can-xyzxml-be-used-instead-of-applicationcontextxml)

## What is the lifecycle of a Spring Bean?

The lifecycle of a Spring bean is the lifetime of the class. Spring beans are initialized when the Spring container is initialized, and all dependencies are injected. When the container is destroyed, all its contents are destroyed as well. If we need to define some action during the initialization and destruction of a bean, we should use the init() and destroy() methods. For this, the @PostConstruct and @PreDestroy annotations can be used.

Or through the XML configuration:

[Back to contents](#spring-framework-part-2)

## Explain how BeanFactory works in Spring.

BeanFactory is an implementation of the Factory pattern; its functionality covers the creation of beans. Since this factory knows a lot about the objects of the application, it can create relationships between objects at the time of instance creation. There are several implementations of BeanFactory; the most used one is "org.springframework.beans.factory.xml.XmlBeanFactory". It loads beans based on an XML configuration file. To create an XmlBeanFactory, pass an InputStream to its constructor, for example:

After this line the factory knows about the beans, but their instances have not been created yet. To instantiate a bean, the getBean() method must be called. For example:

[Back to contents](#spring-framework-part-2)

## How can you get the ServletContext and ServletConfig objects inside a Spring Bean?

There are two ways to get the main container objects inside a bean:

+ Implement one of the Spring*Aware interfaces (ApplicationContextAware, ServletContextAware, ServletConfigAware, etc.).
+ Use automatic wiring with @Autowired in Spring. This method works inside the Spring container.

[Back to contents](#spring-framework-part-2)

## What is the role of ApplicationContext in Spring?

While BeanFactory is used in simple applications, Application Context is a more sophisticated container. Like BeanFactory, it can be used to load and wire beans, but it also provides:

+ the ability to get text messages, including support for internationalization;
+ a general mechanism for working with resources;
+ events for beans that are registered as listeners.

Because of its greater functionality, using Application Context instead of BeanFactory is recommended. The latter is used only when resources are scarce, for example when developing for mobile devices.

[Back to contents](#spring-framework-part-2)

## What does a typical method implementation using Spring look like?

For a typical Spring application we need the following files:

+ An interface describing the functionality of the application
+ An implementation of the interface, containing properties, setters-getters, functions, etc.
+ The Spring configuration XML file.
+ A client application that uses the function.

[Back to contents](#spring-framework-part-2)

## What is wiring in Spring and tell me about the @Autowired annotation?

The process of injecting dependencies into beans at initialization is called Spring Bean Wiring. It is considered good practice to define explicit links between dependencies, but Spring provides an additional wiring mechanism, @Autowired. The annotation can be used over a field or a method for wiring by type. For the annotation to work, small settings must be specified in the Spring configuration file with the context:annotation-config element.

[Back to contents](#spring-framework-part-2)

## What are the different types of autowiring in Spring?

There are four kinds of wiring in Spring:

autowire byName,

autowire byType,

autowire by constructor,

autowiring by @Autowired and @Qualifier annotations

[Back to contents](#spring-framework-part-2)

## Give examples of frequently used Spring annotations.

@Controller - the front controller class in a Spring MVC project.

@RequestMapping - allows setting the URI mapping pattern in a controller handler method.

@ResponseBody - allows sending an Object in the response. Usually used for sending data in XML or JSON format.

@PathVariable - sets dynamic mapping of values from the URI inside the arguments of a handler method.

@Autowired - used for automatic wiring of dependencies in Spring beans.

@Qualifier - used together with @Autowired to specify the wiring data when collisions are possible (for example, of the same names/types).

@Service - indicates that the class performs service functions.

@Scope - specifies the scope of a Spring bean.

@Configuration, @ComponentScan and @Bean - for Java based configurations.

AspectJ annotations for configuring aspects and advices: @Aspect, @Before, @After, @Around, @Pointcut, etc.

[Back to contents](#spring-framework-part-2)

## Can we send an object as the response of a controller handler method?

Yes, it is possible. For this the @ResponseBody annotation is used. This is how responses in the form of JSON or XML can be sent in RESTful web services.

[Back to contents](#spring-framework-part-2)

## Is a Spring bean thread-safe?

By default a bean is defined as a singleton in Spring. Thus all public variables of the class can be changed simultaneously from different places. So - no, it is not. However, by changing the scope of the bean to request, prototype or session it becomes thread-safe, but this affects performance.

[Back to contents](#spring-framework-part-2)

## How do you create an ApplicationContext in a Java program?

In an independent Java program the ApplicationContext can be created as follows:

AnnotationConfigApplicationContext - when Spring is used as a standalone application, the container can be initialized using annotations. Example:

ClassPathXmlApplicationContext - gets information from an xml file located on the classpath. Example:

FileSystemXmlApplicationContext - gets information from an xml file, but with the possibility of loading the configuration file from any place in the file system. Example:

XmlWebApplicationContext - gets information from an xml file outside the web application.

[Back to contents](#spring-framework-part-2)

## Can we have several Spring configuration files?

Several Spring configuration files can be specified with contextConfigLocation. Parameters are separated by commas or spaces:

Specifying several root Spring configuration files is supported:

A configuration file can be imported:

[Back to contents](#spring-framework-part-2)

## How do you inject a java.util.Properties into a Spring Bean?

To be able to use Spring EL for injecting properties into various beans, a propertyConfigure bean must be defined, which will load the properties file.

Or through annotations:

[Back to contents](#spring-framework-part-2)

## How is the database connection configured in Spring?

By using the datasource "org.springframework.jdbc.datasource.DriverManagerDataSource". Example:

[Back to contents](#spring-framework-part-2)

## How do you configure JNDI without a datasource in applicationContext.xml?

By using "org.springframework.jndi.JndiObjectFactoryBean". Example:

[Back to contents](#spring-framework-part-2)

## How can transactions be managed in Spring?

Transactions in Spring are managed with Declarative Transaction Management (programmatic management is also possible). The @Transactional annotation is used to describe the need to manage a transaction. In the configuration file, a transactionManager setting for the DataSource must be added.

[Back to contents](#spring-framework-part-2)

## How does Spring support DAO?

Spring DAO provides a convenient way of working with data access using technologies such as JDBC and Hibernate. There are special classes: JdbcDaoSupport, HibernateDaoSupport, JdoDaoSupport, JpaDaoSupport.

The HibernateDaoSupport class is a suitable superclass for Hibernate DAOs. It contains methods for getting a session or a session factory. The most popular method is getHibernateTemplate(), which returns a HibernateTemplate. This template wraps Hibernate's checked exceptions into runtime exceptions, allowing your DAOs to remain independent of Hibernate exceptions.

Example:

[Back to contents](#spring-framework-part-2)

## How do you integrate Spring and Hibernate?

To integrate Hibernate into Spring, the dependencies must be connected and the Spring configuration file must be set up. Since the settings differ somewhat between projects and versions, see the official Spring and Hibernate documentation for the exact settings of the specific technologies.

[Back to contents](#spring-framework-part-2)

## How are Hibernate mapping files specified in Spring?

Through applicationContext.xml in web/WEB-INF. For example:

[Back to contents](#spring-framework-part-2)

## How do you add Spring support to a web application

It is quite simple: specify ContextLoaderListener in the web.xml file of the application:

[Back to contents](#spring-framework-part-2)

## Can xyz.xml be used instead of applicationContext.xml?

ContextLoaderListener is a ServletContextListener that is initialized when your web application starts. By default it loads the file WEB-INF/applicationContext.xml. You can change the default value by specifying the contextConfigLocation parameter. Example:

[Back to contents](#spring-framework-part-2)


[Interview questions](README.md)
