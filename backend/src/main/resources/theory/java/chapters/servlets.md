[Interview questions](README.md)

# Servlets, JSP, JSTL
+ [What is a _"servlet"_?](#what-is-a-servlet)
+ [What are the advantages of servlet technology over CGI (Common Gateway Interface)?](#what-are-the-advantages-of-servlet-technology-over-cgi-common-gateway-interface)
+ [What is the structure of a web project?](#what-is-the-structure-of-a-web-project)
+ [What is a _"servlet container"_?](#what-is-a-servlet-container)
+ [Why are application servers needed if there are servlet containers?](#why-are-application-servers-needed-if-there-are-servlet-containers)
+ [How does a servlet container manage the servlet lifecycle, when and which methods are called?](#how-does-a-servlet-container-manage-the-servlet-lifecycle-when-and-which-methods-are-called)
+ [What is a _"deployment descriptor"_?](#what-is-a-deployment-descriptor)
+ [What steps must be taken when creating servlets?](#what-steps-must-be-taken-when-creating-servlets)
+ [In which case is it necessary to override the `service()` method?](#in-which-case-is-it-necessary-to-override-the-service-method)
+ [Does it make sense to define a constructor for a servlet? How is it better to initialize data?](#does-it-make-sense-to-define-a-constructor-for-a-servlet-how-is-it-better-to-initialize-data)
+ [Why is it necessary to override only the `init()` method without arguments?](#why-is-it-necessary-to-override-only-the-init-method-without-arguments)
+ [What are the most common tasks performed in a servlet container?](#what-are-the-most-common-tasks-performed-in-a-servlet-container)
+ [What do you know about _servlet filters_?](#what-do-you-know-about-servlet-filters)
+ [Why are various _listeners_ used in servlets?](#why-are-various-listeners-used-in-servlets)
+ [When should servlet filters be used and when listeners?](#when-should-servlet-filters-be-used-and-when-listeners)
+ [How to start a servlet at the same time as the application starts?](#how-to-start-a-servlet-at-the-same-time-as-the-application-starts)
+ [How to handle in the application exceptions thrown by another servlet?](#how-to-handle-in-the-application-exceptions-thrown-by-another-servlet)
+ [What is `ServletConfig`?](#what-is-servletconfig)
+ [What is `ServletContext`?](#what-is-servletcontext)
+ [What are the differences between `ServletContext` and `ServletConfig`?](#what-are-the-differences-between-servletcontext-and-servletconfig)
+ [What is the `ServletResponse` interface for?](#what-is-the-servletresponse-interface-for)
+ [What is the `ServletRequest` interface for?](#what-is-the-servletrequest-interface-for)
+ [What is `Request Dispatcher`?](#what-is-request-dispatcher)
+ [How to call one servlet from another servlet?](#how-to-call-one-servlet-from-another-servlet)
+ [How does `sendRedirect()` differ from `forward()`?](#how-does-sendredirect-differ-from-forward)
+ [What are servlet attributes used for and how are they handled?](#what-are-servlet-attributes-used-for-and-how-are-they-handled)
+ [How can a deadlock be created in a servlet?](#how-can-a-deadlock-be-created-in-a-servlet)
+ [How to get the real location of a servlet on the server?](#how-to-get-the-real-location-of-a-servlet-on-the-server)
+ [How to get information about the server from a servlet?](#how-to-get-information-about-the-server-from-a-servlet)
+ [How to get the client's IP address on the server?](#how-to-get-the-clients-ip-address-on-the-server)
+ [What wrapper classes for servlets do you know?](#what-wrapper-classes-for-servlets-do-you-know)
+ [What are the differences between `GenericServlet` and `HttpServlet`?](#what-are-the-differences-between-genericservlet-and-httpservlet)
+ [Why is the `HttpServlet` class declared as abstract?](#why-is-the-httpservlet-class-declared-as-abstract)
+ [What are the main methods of the `HttpServlet` class?](#what-are-the-main-methods-of-the-httpservlet-class)
+ [Should you worry about multithreading safety when working with servlets?](#should-you-worry-about-multithreading-safety-when-working-with-servlets)
+ [Which HTTP method is not idempotent?](#which-http-method-is-not-idempotent)
+ [What methods exist for sending data from the client to the server?](#what-methods-exist-for-sending-data-from-the-client-to-the-server)
+ [What is the difference between the `GET` and `POST` methods?](#what-is-the-difference-between-the-get-and-post-methods)
+ [What is the difference between `PrintWriter` and `ServletOutputStream`?](#what-is-the-difference-between-printwriter-and-servletoutputstream)
+ [Can `PrintWriter` and `ServletOutputStream` be used in a servlet at the same time?](#can-printwriter-and-servletoutputstream-be-used-in-a-servlet-at-the-same-time)
+ [Tell about the `SingleThreadModel` interface.](#tell-about-the-singlethreadmodel-interface)
+ [What does _URL encoding_ mean? How is it done in Java?](#what-does-url-encoding-mean-how-is-it-done-in-java)
+ [What session management methods in servlets do you know?](#what-session-management-methods-in-servlets-do-you-know)
+ [What are _cookies_?](#what-are-cookies)
+ [What methods for working with cookies are provided in servlets?](#what-methods-for-working-with-cookies-are-provided-in-servlets)
+ [What is _URL Rewriting_?](#what-is-url-rewriting)
+ [Why are the `encodeURL()` and `encodeRedirectURL()` methods needed and how do they differ?](#why-are-the-encodeurl-and-encoderedirecturl-methods-needed-and-how-do-they-differ)
+ [What is a _"session"_?](#what-is-a-session)
+ [How to notify an object in the session that the session has become invalid or has ended?](#how-to-notify-an-object-in-the-session-that-the-session-has-become-invalid-or-has-ended)
+ [What is an effective way to make sure that all servlets are available only to a user with a valid session?](#what-is-an-effective-way-to-make-sure-that-all-servlets-are-available-only-to-a-user-with-a-valid-session)
+ [How can we provide _transport layer security_ for our web application?](#how-can-we-provide-transport-layer-security-for-our-web-application)
+ [How to organize a database connection and logging in a servlet?](#how-to-organize-a-database-connection-and-logging-in-a-servlet)
+ [What are the main features introduced in the _Servlet 3_ specification?](#what-are-the-main-features-introduced-in-the-servlet-3-specification)
+ [What authentication methods are available to a servlet?](#what-authentication-methods-are-available-to-a-servlet)
+ [What are _Java Server Pages (JSP)_?](#what-are-java-server-pages-jsp)
+ [Why is JSP needed?](#why-is-jsp-needed)
+ [Describe how JSP pages are processed, from the request to the server to the response to the user.](#describe-how-jsp-pages-are-processed-from-the-request-to-the-server-to-the-response-to-the-user)
+ [Tell about the stages (phases) of the JSP lifecycle.](#tell-about-the-stages-phases-of-the-jsp-lifecycle)
+ [Tell about the JSP lifecycle methods.](#tell-about-the-jsp-lifecycle-methods)
+ [Which JSP lifecycle methods can be overridden?](#which-jsp-lifecycle-methods-can-be-overridden)
+ [How can direct access to a JSP page from the browser be prevented?](#how-can-direct-access-to-a-jsp-page-from-the-browser-be-prevented)
+ [What is the difference between _dynamic_ and _static_ JSP content?](#what-is-the-difference-between-dynamic-and-static-jsp-content)
+ [How to comment out code in JSP?](#how-to-comment-out-code-in-jsp)
+ [What are the main types of JSP tags?](#what-are-the-main-types-of-jsp-tags)
+ [What do you know about JSP actions (_Action tag_ and _JSP Action Elements_)?](#what-do-you-know-about-jsp-actions-action-tag-and-jsp-action-elements)
+ [_JSP - servlet - JSP_ interaction.](#jsp---servlet---jsp-interaction)
+ [What variable scopes exist in JSP?](#what-variable-scopes-exist-in-jsp)
+ [What implicit (internal) objects and methods are available on a JSP page?](#what-implicit-internal-objects-and-methods-are-available-on-a-jsp-page)
+ [Which implicit objects are not available on an ordinary JSP page?](#which-implicit-objects-are-not-available-on-an-ordinary-jsp-page)
+ [What do you know about `PageContext` and what are the advantages of using it?](#what-do-you-know-about-pagecontext-and-what-are-the-advantages-of-using-it)
+ [How to configure initialization parameters for JSP?](#how-to-configure-initialization-parameters-for-jsp)
+ [Why is it not recommended to use scriptlets (scripting elements) in JSP?](#why-is-it-not-recommended-to-use-scriptlets-scripting-elements-in-jsp)
+ [Can a class be defined inside a JSP page?](#can-a-class-be-defined-inside-a-jsp-page)
+ [What do you know about the JSP Expression Language (JSP EL)?](#what-do-you-know-about-the-jsp-expression-language-jsp-el)
+ [What types of EL operators do you know?](#what-types-of-el-operators-do-you-know)
+ [Name the implicit (internal) objects of JSP EL and their differences from JSP objects.](#name-the-implicit-internal-objects-of-jsp-el-and-their-differences-from-jsp-objects)
+ [How to disable the use of EL in JSP?](#how-to-disable-the-use-of-el-in-jsp)
+ [How to find out the type of the HTTP method using JSP EL?](#how-to-find-out-the-type-of-the-http-method-using-jsp-el)
+ [What is _JSTL (JSP Standard tag library)_?](#what-is-jstl-jsp-standard-tag-library)
+ [Which groups of tags does the _JSTL_ library consist of?](#which-groups-of-tags-does-the-jstl-library-consist-of)
+ [What is the difference between `<c:set>` and `<jsp:useBean>`?](#what-is-the-difference-between-cset-and-jspusebean)
+ [How does `<c:import>` differ from `<jsp:include>` and from the `<%@include %>` directive?](#how-does-cimport-differ-from-jspinclude-and-from-the-include--directive)
+ [How can the functionality of JSP be extended?](#how-can-the-functionality-of-jsp-be-extended)
+ [What do you know about writing custom JSP tags?](#what-do-you-know-about-writing-custom-jsp-tags)
+ [Give an example of using custom tags.](#give-an-example-of-using-custom-tags)
+ [How to make a line break in HTML using JSP?](#how-to-make-a-line-break-in-html-using-jsp)
+ [Why should standard JSP tags not be configured in `web.xml`?](#why-should-standard-jsp-tags-not-be-configured-in-webxml)
+ [How can errors of JSP pages be handled?](#how-can-errors-of-jsp-pages-be-handled)
+ [How is error handling done with JSTL?](#how-is-error-handling-done-with-jstl)
+ [How is JSP configured in the deployment descriptor?](#how-is-jsp-configured-in-the-deployment-descriptor)
+ [Can JavaScript be used on a JSP page?](#can-javascript-be-used-on-a-jsp-page)
+ [Is a session object always created on a JSP page, and can its creation be disabled?](#is-a-session-object-always-created-on-a-jsp-page-and-can-its-creation-be-disabled)
+ [What is the difference between `JSPWriter` and the servlet `PrintWriter`?](#what-is-the-difference-between-jspwriter-and-the-servlet-printwriter)
+ [Describe the general practical principles of working with JSP.](#describe-the-general-practical-principles-of-working-with-jsp)

## What is a _"servlet"_?
__Servlet__ is an interface, an implementation of which extends the functionality of a server. A servlet interacts with clients by means of the request-response principle. Although servlets can serve any requests, they are usually used to extend web servers.

Most of the classes and interfaces needed to create servlets are contained in the packages `javax.servlet` and `javax.servlet.http`.

The main methods of a servlet:

+ `public void init(ServletConfig config) throws ServletException` is called right after the servlet is loaded into memory;
+ `public ServletConfig getServletConfig()` returns a reference to an object that provides access to the configuration information of the servlet;
+ `public String getServletInfo()` returns a string containing information about the servlet, for example: its author and version;
+ `public void service(ServletRequest request, ServletResponse response) throws ServletException, java.io.IOException` is called to process each request;
+ `public void destroy()` is executed before the servlet is unloaded from memory.

The current specification - Servlet 3.1 - is described in JSR-340 and was adopted in 2013.

[Back to contents](#servlets-jsp-jstl)

## What are the advantages of servlet technology over CGI (Common Gateway Interface)?
+ Servlets provide better request processing performance and more efficient memory use thanks to multithreading (a new thread is created for each request, which is faster than allocating memory for a new object for each request, as happens in CGI).
+ Servlets, as a platform and a system, are independent. Thus a web application written with servlets can be run in any servlet container that implements this standard and in any operating system.
+ Using servlets increases the reliability of a program, because the servlet container itself takes care of the servlet lifecycle (and therefore of memory leaks), security and garbage collection.
+ Servlets are relatively easy to learn and maintain, so the developer needs to take care only of the business logic of the application, and not of the internal implementation of web technologies.

[Back to contents](#servlets-jsp-jstl)

## What is the structure of a web project?
`src/main/java` Application/library sources

`src/main/resources` Application/library resource files

`src/main/filters` Servlet filter files

`src/main/webapp` Web application sources

`src/test/java` Test sources

`src/test/resources` Test resource files

`src/test/filters` Tests of servlet filters

`src/it` Integration tests

`src/assembly` Build description

`src/site` Site

`LICENSE.txt` Project license

`NOTICE.txt` Notes and definitions of the dependency libraries.

`README.txt` Project description

[Back to contents](#servlets-jsp-jstl)

## What is a _"servlet container"_?
__Servlet container__ is a program that is a server, which performs system support of servlets and provides their lifecycle in accordance with the rules defined in the specifications. It can work as a full-fledged standalone web server, be a provider of pages for another web server, or be integrated into a Java EE application server.

The servlet container provides data exchange between a servlet and clients, and takes on such functions as creating the software environment for a running servlet, identifying and authorizing clients, and organizing a session for each of them.

The best-known implementations of servlet containers:

+ Apache Tomcat
+ Jetty
+ JBoss
+ WildFly
+ GlassFish
+ IBM WebSphere
+ Oracle WebLogic

[Back to contents](#servlets-jsp-jstl)

## Why are application servers needed if there are servlet containers?
+ __Database connection pools__
    + Ability to periodically test the availability of the DBMS and renew the connection in case of recovery after failures
    + Replacement of access rights when connecting
    + Load balancing between several DBMSs, determining the availability or unavailability of a particular node
    + Protection of the connection pool from incorrect application code which, through carelessness, does not return connections, simply taking them away after some timeout.
+ __JMS__
    + A message queue server available "out of the box".
    + Ability to cluster queues, i.e. the ability to build distributed queues located on several servers at once, which significantly increases the scalability and availability of the application
    + Ability to migrate queues - if one of the servers fails, its queues are automatically moved to another one, preserving the unprocessed messages.
    + Some application servers support _Unit-of-Order_ - a guaranteed order of processing of messages that satisfy certain criteria.
+ __JTA__ Built-in support for distributed transactions to ensure data consistency across several DBMSs or queues.
+ __Security__
    + Availability of many security and authentication providers:
        + in the built-in or external _LDAP server_
        + in a database
        + in various _Internet directories_ (specialized applications for managing access rights)
    + Availability of _Single-Sign-On_ (the ability to share a user session between applications) by means of _Security Assertion Markup Language (SAML) 1/2_ or _Simple and Protected Negotiate (SPNEGO)_ and _Kerberos_: one of the servers acts as the base for storing users, and all other servers access this base when authenticating a user.
    + Ability of authorization by means of the _eXtensible Access Control Markup Language (XACML)_ protocol, which allows describing rather complex policies (for example, the application is available to a user only during working hours).
    + Clustering of all of the above
+ __Scalability and high availability__ For a servlet container it is usually also possible to configure clustering, but it will be rather primitive, since the following limitations apply when using it:
    + Difficulty of transferring a user session from one _data processing center (DPC)_ to another over the Internet
    + Impossibility of effectively configuring session replication on a large (consisting of 40-50 server instances) cluster
    + Impossibility of migrating application instances to another server
    + Unavailability of mechanisms for automatic monitoring and reaction to errors
+ __Manageability__
    + Presence of a single control center, the so-called _AdminServer_ and an analogue of the _NodeManager_, providing
        + Ability to start several server instances at the same time
        + Viewing the state of running server instances, handlers of a particular queue, on a particular server, and the number of connections to a particular DB
+ __Administrative channel and deployment in production mode__ Some application servers allow enabling the so-called "administrative channel" - a separate port whose requests have priority.
    + Viewing the state (running transactions, threads, queues) in case the server is unavailable ("hung")
    + Updating applications "on the fly", without downtime:
        + adding a new version of the application to the server in "closed" mode, while users continue to work with the previous one
        + testing the correctness of the deployment of the new version
        + "hidden" switching of all users to the new version

[Back to contents](#servlets-jsp-jstl)

## How does a servlet container manage the servlet lifecycle, when and which methods are called?
The servlet container manages four phases of the servlet lifecycle:

+ Loading of the servlet class - when the container receives a request for a servlet, the servlet class is loaded into memory and its constructor without parameters is called.
+ Initialization of the servlet class - after the class is loaded, the container initializes the `ServletConfig` object for this servlet and passes it in through the `init()` method. This is the place where the servlet class is turned from an ordinary class into a servlet.
+ Request processing - after initialization the servlet is ready to process requests. For each client request the servlet container spawns a new thread and calls the `service()` method, passing it references to the request and response objects.
+ Destruction - when the container stops or the application is stopped, the servlet container destroys the servlet classes by calling the `destroy()` method.

Thus, a servlet is created at the first access to it and lives for the whole time the application runs (unlike objects of classes, which are destroyed by the garbage collector after they are no longer used), and the whole lifecycle of a servlet can be described as a sequence of method calls:

+ `public void init(ServletConfig config)` - used by the container to initialize the servlet. Called once during the life of the servlet.
+ `public void service(ServletRequest request, ServletResponse response)` - called for each request. The method cannot be called before the `init()` method has been executed.
+ `public void destroy()` - called to destroy the servlet (once during the life of the servlet).

[Back to contents](#servlets-jsp-jstl)

## What is a _"deployment descriptor"_?
The deployment descriptor is the configuration file of an artifact that will be deployed in a servlet container. In the Java Platform, Enterprise Edition specification, the deployment descriptor describes how a component, module or application (such as a web application or an enterprise application) must be deployed.

This configuration file specifies the deployment parameters for a module or application with certain settings, security parameters, and describes specific configuration requirements. The syntax of deployment descriptor files uses the XML language.

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<web-app xmlns="http://java.sun.com/xml/ns/j2ee"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://java.sun.com/xml/ns/j2ee http://java.sun.com/xml/ns/j2ee/web-app_2_4.xsd"
    version="2.4">

    <display-name>Display name.</display-name>
    <description>Description text.</description>

    <servlet>
        <servlet-name>ExampleServlet</servlet-name>
        <servlet-class>xyz.company.ExampleServlet</servlet-class>
        <load-on-startup>1</load-on-startup>
        <init-param>
            <param-name>configuration</param-name>
            <param-value>default</param-value>
        </init-param>       
    </servlet>

    <servlet-mapping>
        <servlet-name>ExampleServlet</servlet-name>
        <url-pattern>/example</url-pattern>
    </servlet-mapping>

    <servlet>
        <servlet-name>ExampleJSP</servlet-name>
        <jsp-file>/sample/Example.jsp</jsp-file>
    </servlet>

    <context-param>
        <param-name>myParam</param-name>
        <param-value>the value</param-value>
    </context-param>
</web-app>
```

For web applications the deployment descriptor must be called `web.xml` and be located in the `WEB-INF` directory, in the root of the web application. This file is the standard deployment descriptor defined in the specification. There are also other types of descriptors, such as the `sun-web.xml` deployment descriptor, which contains data specific to the _Sun GlassFish Enterprise Server_ for deployment on exactly that application server, or the `application.xml` file in the `META-INF` directory for _J2EE_ applications.

[Back to contents](#servlets-jsp-jstl)

## What steps must be taken when creating servlets?
To create a servlet `ExampleServlet`, it must be described in the deployment descriptor:

```xml
<servlet-mapping>
    <servlet-name>ExampleServlet</servlet-name>
    <url-pattern>/example</url-pattern>
</servlet-mapping>
<servlet>
    <servlet-name>ExampleServlet</servlet-name>
    <servlet-class>xyz.company.ExampleServlet</servlet-class>
    <init-param>
        <param-name>config</param-name>
        <param-value>default</param-value>
    </init-param>       
</servlet>
```

Then create the class `xyz.company.ExampleServlet` by inheriting from `HttpServlet` and implement its logic in the `service()` method or in the `doGet()`/`doPost()` methods.

[Back to contents](#servlets-jsp-jstl)

## In which case is it necessary to override the `service()` method?
The `service()` method is overridden when it is necessary for the servlet to process all requests (both `GET` and `POST`) in one method.

When the servlet container receives a client request, the `service()` method is called, which, depending on the incoming request, calls either the `doGet()` method or the `doPost()` method.

[Back to contents](#servlets-jsp-jstl)

## Does it make sense to define a constructor for a servlet? How is it better to initialize data?
There is no great sense in defining a constructor for a servlet, because it is better not to initialize data in the constructor, but by overriding the `init()` method, where there is an opportunity to access the initialization parameters of the servlet through the `ServletConfig` object.

[Back to contents](#servlets-jsp-jstl)

## Why is it necessary to override only the `init()` method without arguments?
The `init()` method is overridden if some data must be initialized before the servlet starts processing requests.

When overriding the `init(ServletConfig config)` method, the `super(config)` method must be called first, which ensures the call of the `init(ServletConfig config)` method of the superclass. `GenericServlet` provides another `init()` method without parameters, which is called at the end of the `init(ServletConfig config)` method.

The overridden `init()` method without parameters must be used to initialize data, in order to avoid problems, for example an error that occurs when the call of `super()` is not specified in the overridden `init(ServletConfig config)`.

[Back to contents](#servlets-jsp-jstl)

## What are the most common tasks performed in a servlet container?
+ Support of data exchange. The servlet container provides an easy way of exchanging data between a web client (browser) and a servlet. Thanks to the container there is no need to create a socket listener on the server to track client requests, nor to parse the request and generate the response. All these important and complex tasks are solved by the container, and the developer can concentrate on the business logic of the application.
+ Management of the lifecycle of servlets and resources. From loading the servlet into memory, initialization, method invocation and up to destruction of the servlet. The container also provides additional utilities, for example JNDI, for managing a pool of resources.
+ Support of multithreading. The container itself creates a new thread for each request and provides it with the request and response for processing. Thus the servlet is not initialized anew for each request, which saves memory and reduces the time before processing the request.
+ Support of JSP. JSP classes are not like standard Java classes, but the servlet container converts each JSP into a servlet and from then on manages it by the container as an ordinary servlet.
+ Miscellaneous tasks. The servlet container manages the pool of resources, the memory of the application, the garbage collector. Security configuration capabilities and much more are provided.

[Back to contents](#servlets-jsp-jstl)

## What do you know about _servlet filters_?
__Servlet filter__ is reusable Java code that allows transforming the contents of HTTP requests, HTTP responses and the information contained in HTML headers. A servlet filter performs preprocessing of the request before it reaches the servlet, and/or subsequent processing of the response coming from the servlet.

Servlet filters can:

+ intercept the invocation of a servlet before the servlet is invoked;
+ determine the content of the request before the servlet is invoked;
+ modify the headers and data of the request into which the incoming request is packed;
+ modify the headers and data of the response into which the outgoing response is packed;
+ intercept the invocation of a servlet after the servlet has been accessed.

A servlet filter can be configured to work with one servlet or with a group of servlets. The basis for building filters is the `javax.servlet.Filter` interface, which declares three methods:

+ `void init(FilterConfig config) throws ServletException`;
+ `void destroy()`;
+ `void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException`;

The `init()` method is called before the filter starts working, and configures the filter's configuration object. The `doFilter()` method performs the actual work of the filter. Thus the server calls `init()` once to start the filter working, and then calls `doFilter()` as many times as there are requests made directly to this filter. After the filter finishes its work, the `destroy()` method is called.

The `FilterConfig` interface contains methods for getting the name of the filter, its initialization parameters and the context of the currently active servlet. Using its `doFilter()` method, each filter receives the current `request` and `response`, as well as a `FilterChain` containing the list of filters intended for processing. In `doFilter()` the filter may do whatever it wants with the request and the response - collect data or wrap objects to give them new behavior. Then the filter calls `chain.doFilter()` to pass control to the next filter. After this call returns, the filter may, when its `doFilter()` method finishes, perform additional work on the received response. For example, save logging information about this response.

After the filter class is compiled, it must be installed in the container and _"mapped" (map)_ to one or several servlets. The declaration and connection of the filter is marked in the `web.xml` deployment descriptor inside the `<filter>` and `<filter-mapping>` elements. To connect the filter to a servlet, the nested elements `<filter-name>` and `<servlet-name>` must be used.

> Declaration of the filter class `FilterConnect` with the name `FilterName`:

```xml
  <filter>
        <filter-name>FilterName</filter-name>
        <filter-class>FilterConnect</filter-class>
        <init-param>
                <!--- the filter has the initialization parameter `active`, which is assigned the value `true`. -->
                <param-name>active</param-name>
                <param-value>true</param-value>
        </init-param>
  </filter>
```

> Connecting the filter `FilterName` to the servlet `ServletName`:

```xml
  <filter-mapping>
        <filter-name>FilterName</filter-name>
        <servlet-name>ServletName</servlet-name>
  </filter-mapping>
```

To link a filter with HTML pages or a group of servlets, the `<url-pattern>` tag must be used:

> Connecting the filter `FilterName` to all calls of .html pages

```xml
  <filter-mapping>
          <filter-name>FilterName</filter-name>
          <url-pattern>*.html</url-pattern>
  </filter-mapping>
```

The order in which the container builds the chain of filters for a request is determined by the following rules:

+ the chain defined by `<url-pattern>` is built in the order in which the corresponding filter descriptions appear in `web.xml`;
+ the sequence of servlets defined by `<servlet-name>` is also executed in the order in which these elements appear in the `web.xml` deployment descriptor.

[Back to contents](#servlets-jsp-jstl)

## Why are various _listeners_ used in servlets?
__Listener__ works like a trigger, performing certain actions when some event occurs in the lifecycle of a servlet.

Listeners, divided by scope:

+ _Request_:
    + `ServletRequestListener` is used to catch the moment of creation and destruction of a request;
    + `ServletRequestAttributeListener` is used to listen to events occurring with request attributes.
+ _Context_:
    + `ServletContextListener` allows catching the moment when the context is initialized or destroyed;
    + `ServletContextAttributeListener` is used to listen to events occurring with attributes in the context.
+ _Session_:
    + `HttpSessionListener` allows catching the moment of creation and destruction of a session;
    + `HttpSessionAttributeListener` is used when listening to events occurring with attributes in the session;
    + `HttpSessionActivationListener` is used when a session migrates between different JVMs in distributed applications;
    + `HttpSessionBindingListener` is also used to listen to events occurring with attributes in the session. The difference between the `HttpSessionAttributeListener` and `HttpSessionBindingListener` listeners: the first is declared in `web.xml`; a single instance of the class is created automatically by the container and applies to all sessions; the second: the instance of the class must be created and attached to a specific session "manually", and the number of instances is also regulated by the developer.

Connecting listeners:

```xml
<web-app>
    ...
    <listener>
        <listener-class>xyz.company.ExampleListener</listener-class>
    </listener>
    ...
</web-app>
```

`HttpSessionBindingListener` is connected as an attribute directly into the session, i.e. to connect it you need to:

+ create an instance of the class implementing this interface;
+ put the created instance into the session using `setAttribute(String, Object)`.

[Back to contents](#servlets-jsp-jstl)

## When should servlet filters be used and when listeners?
Filters should be used if incoming or outgoing data must be processed (for example: for authentication, format conversion, compression, encryption, etc.); when it is necessary to react to events, it is better to use listeners.

[Back to contents](#servlets-jsp-jstl)

## How to start a servlet at the same time as the application starts?
The servlet container usually loads a servlet on the first request of a client.

If it is necessary to load a servlet right at application startup (for example, if loading the servlet takes a long time), the `<load-on-startup>` element in the descriptor or the `@loadOnStartup` annotation in the servlet code should be used, which indicates that the servlet must be loaded at startup.

If the integer value of this parameter is negative, the servlet will be loaded on the client's request. Otherwise it is loaded at application startup, and the smaller the number, the earlier it will be in the loading queue.

```xml
<servlet>
    <servlet-name>ExampleServlet</servlet-name>
    <servlet-class>xyz.company.ExampleServlet</servlet-class>
    <load-on-startup>1</load-on-startup>
</servlet>
```

[Back to contents](#servlets-jsp-jstl)

## How to handle in the application exceptions thrown by another servlet?
When the application throws an exception, the servlet container handles it and creates a response in HTML format. This is similar to what happens with error codes such as 404, 403, etc.

In addition to this, it is possible to write your own servlets for handling exceptions and errors, specifying them in the deployment descriptor:

```xml
<error-page>
    <error-code>404</error-code>
    <location>/AppExceptionHandler</location>
</error-page>

<error-page>
    <exception-type>javax.servlet.ServletException</exception-type>
    <location>/AppExceptionHandler</location>
</error-page>
```

## What is `ServletConfig`?
The `javax.servlet.ServletConfig` interface is used to pass configuration information to a servlet. Each servlet has its own instance of the `ServletConfig` object, created by the servlet container.

Configuration parameters are set using the `init-param` elements in `web.xml`:

```xml
<servlet>
    <servlet-name>ExampleServlet</servlet-name>
    <servlet-class>xyz.company.ExampleServlet</servlet-class>
    <init-param>
        <param-name>exampleParameter</param-name>
        <param-value>parameterValue</param-value>
    </init-param>
</servlet>
```

or of the `@WebInitParam` annotation:

```java
@WebServlet(
    urlPatterns = "/example",
    initParams = {
        @WebInitParam(name = "exampleParameter", value = "parameterValue")
    }
)
public class ExampleServlet extends HttpServlet {
    //...
}
```

To get the `ServletConfig` of a servlet, the `getServletConfig()` method is used.

[Back to contents](#servlets-jsp-jstl)

## What is `ServletContext`?
A unique (within the web application) `ServletContext` object implements the `javax.servlet.ServletContext` interface and provides servlets with access to the parameters of this web application. Access is provided by the `<context-param>` element in `web.xml`:

```xml
<web-app>
    ...
    <context-param>
        <param-name>exampleParameter</param-name>
        <param-value>parameterValue</param-value>
    </context-param>
    ...
</web-app>
```

The `ServletContext` object can be obtained with the `getServletContext()` method of the `ServletConfig` interface. Servlet containers may also provide context objects that are unique to a group of servlets. Each of the groups will be associated with its own set of URL paths of the host. In the Servlet 3 specification `ServletContext` was extended and now provides the ability to programmatically add listeners and filters to the application. This interface also has many useful methods, such as `getServerInfo()`, `getMimeType()`, `getResourceAsStream()`, etc.

[Back to contents](#servlets-jsp-jstl)

## What are the differences between `ServletContext` and `ServletConfig`?
+ `ServletConfig` is unique to a servlet, while `ServletContext` is unique to the application;
+ `ServletConfig` is used to provide initialization parameters to a specific servlet, while `ServletContext` is used to provide initialization parameters for all servlets of the application;
+ `ServletConfig` has no capability to modify attributes, whereas attributes of the `ServletContext` object can be changed.

[Back to contents](#servlets-jsp-jstl)

## What is the `ServletResponse` interface for?
The `ServletResponse` interface is used to send data to the client. All methods of this tool serve exactly this purpose:

+ `String getCharacterEncoding()` - returns the MIME type of the encoding (for example, UTF8) in which the information will be sent;
+ `void setLocale(Locale locale)`/`Locale getLocale()` - specify the language used in the document;
+ `ServletOutputStream getOutputStream()`/`PrintWriter getWriter()` - return the output streams of the data;
+ `void setContentLength(int len)` - sets the value of the HTTP header field _Content-Length_;
+ `void setContentType(String type)` - sets the value of the HTTP header field _Content-Type_;
+ `void reset()` - allows resetting the HTTP header to default values, if it has not been sent yet;
+ and others.

[Back to contents](#servlets-jsp-jstl)

## What is the `ServletRequest` interface for?
The `ServletRequest` interface is used to obtain the parameters of the connection and of the request, as well as the headers, the incoming data stream, etc.

[Back to contents](#servlets-jsp-jstl)

## What is `Request Dispatcher`?
The `RequestDispatcher` interface is used to pass a request to another resource; it is possible to add data obtained from this resource to the servlet's own response. This interface is also used for internal communication between servlets within one context.

The interface declares two methods:

+ `void forward(ServletRequest var1, ServletResponse var2)` - passes the request from the servlet to another resource (servlet, JSP or HTML file) on the server.
+ `void include(ServletRequest var1, ServletResponse var2)` - includes the content of a resource (servlet, JSP or HTML page) into the response.

Access to the interface can be obtained with the method of the `ServletContext` interface - `RequestDispatcher getRequestDispatcher(String path)`, where a path starting with `/` is interpreted relative to the current root path of the context.

[Back to contents](#servlets-jsp-jstl)

## How to call one servlet from another servlet?
To call a servlet from the same application, the mechanism of internal communication between servlets (_inter-servlet communication mechanisms_) must be used through calls of the `RequestDispatcher` methods:

+ `forward()` - passes the execution of the request to another servlet;
+ `include()` - provides the ability to include the result of another servlet's work into the returned response.

If it is necessary to call a servlet that belongs to another application, `RequestDispatcher` cannot be used, because it is defined only for the current application. For such purposes the `sendRedirect()` method of `ServletResponse` must be used, to which the full URL of the other servlet is given. To pass data between servlets, `cookies` can be used.

[Back to contents](#servlets-jsp-jstl)

## How does `sendRedirect()` differ from `forward()`?
__`forward()`__:

+ Is performed on the server side;
+ The request is redirected to another resource within the same server;
+ Does not depend on the protocol of the client request, since it is provided by the servlet container;
+ Cannot be used to move the servlet into another context;
+ The client does not know which resource is actually processing the request, and the URL in the address bar remains the same;
+ Is executed faster than the `sendRedirect()` method;
+ Is defined in the `RequestDispatcher` interface.

__`sendRedirect()`__:

+ Is performed on the client side;
+ A `302 (redirect)` response is returned to the client and the request is redirected to another server;
+ Can be used only with HTTP clients;
+ Is allowed to be used to move the servlet into another context;
+ The URL address is changed to the address of the new resource;
+ Is slower than `forward()`, because it requires creating a new request;
+ Is defined in the `HttpServletResponse` interface.

[Back to contents](#servlets-jsp-jstl)

## What are servlet attributes used for and how are they handled?
Servlet attributes are used for internal communication between servlets.

In a web application it is possible to work with attributes using the methods `setAttribute()`, `getAttribute()`, `removeAttribute()`, `getAttributeNames()`, which are provided by the `ServletRequest`, `HttpSession` and `ServletContext` interfaces (for the scopes _request_, _session_, _context_ respectively).

[Back to contents](#servlets-jsp-jstl)

## How can a deadlock be created in a servlet?
A lock can be obtained, for example, by allowing cyclic calls of the `doPost()` method from the `doGet()` method and of the `doGet()` method from the `doPost()` method.

[Back to contents](#servlets-jsp-jstl)

## How to get the real location of a servlet on the server?
The real path to the location of a servlet on the server can be obtained from the `ServletContext` object:

`getServletContext().getRealPath(request.getServletPath())`.

[Back to contents](#servlets-jsp-jstl)

## How to get information about the server from a servlet?
Information about the server can be obtained from the `ServletContext` object:

`getServletContext().getServerInfo()`.

[Back to contents](#servlets-jsp-jstl)

## How to get the client's IP address on the server?
The client's IP address can be obtained by calling `request.getRemoteAddr()`.

[Back to contents](#servlets-jsp-jstl)

## What wrapper classes for servlets do you know?
Your own handlers of `ServletRequest` and `ServletResponse` can be implemented by adding new methods or overriding existing ones in the wrapper classes `ServletRequestWrapper` (`HttpServletRequestWrapper`) and `ServletResponseWrapper` (`HttpServletRequestWrapper`).

[Back to contents](#servlets-jsp-jstl)

## What are the differences between `GenericServlet` and `HttpServlet`?
The abstract class `GenericServlet` is an implementation of the `Servlet` interface that does not depend on the protocol in use, while the abstract class `HttpServlet`, in turn, extends `GenericServlet` for the HTTP protocol.

[Back to contents](#servlets-jsp-jstl)

## Why is the `HttpServlet` class declared as abstract?
The `HttpServlet` class provides only a general implementation of a servlet for the HTTP protocol. The implementation of the key methods `doGet()` and `doPost()`, which contain the main business logic, is left to the developer, and by default they return the `HTTP 405 Method Not Implemented` error.

[Back to contents](#servlets-jsp-jstl)

## What are the main methods of the `HttpServlet` class?
+ `doGet()` - for processing HTTP `GET` requests;
+ `doPost()` - for processing HTTP `POST` requests;
+ `doPut()` - for processing HTTP `PUT` requests;
+ `doDelete()` - for processing HTTP `DELETE` requests;
+ `doHead()` - for processing HTTP `HEAD` requests;
+ `doOptions()` - for processing HTTP `OPTIONS` requests;
+ `doTrace()` - for processing HTTP `TRACE` requests.

[Back to contents](#servlets-jsp-jstl)

## Should you worry about multithreading safety when working with servlets?
The `init()` and `destroy()` methods are called once during the lifecycle of a servlet, so there is no need to worry about them.

The `doGet()`, `doPost()` and `service()` methods are called for each client request, and since servlets use multithreading, thinking about thread-safe work here is mandatory. At the same time the rules of multithreading remain the same: the local variables of these methods will be created separately for each thread, and when using global shared resources, synchronization or other multithreaded programming techniques must be used.

[Back to contents](#servlets-jsp-jstl)

## Which HTTP method is not idempotent?
An HTTP method is called idempotent if it always returns the same result for the same request. The HTTP methods `GET`, `PUT`, `DELETE`, `HEAD` and `OPTIONS` are idempotent, therefore the application must be implemented so that these methods return the same result constantly. The method that is not idempotent is `POST`, which is used to implement something that changes with each request.

For example, the `GET` method is used to access a static HTML page, because it always returns the same result. If some information must be saved, for example in a database, the `POST` method must be used.

[Back to contents](#servlets-jsp-jstl)

## What methods exist for sending data from the client to the server?
+ `GET` - is used to request the content of the specified resource, an image or a hypertext document. Additional parameters may be passed together with the request as part of the URI; the values may be taken from form fields or passed directly through the URL. Requests are cached and have size limits. This method is the main method of interaction between the browser of the client and the web server.
+ `POST` - is used to pass user data in the body of the HTTP request to the server. The user data is packed into the body of the request according to the Content-Type header field and/or included in the URI of the request. When the POST method is used, the URI means the resource that will process the request.

[Back to contents](#servlets-jsp-jstl)

## What is the difference between the `GET` and `POST` methods?
+ `GET` passes data to the server using the URL, while `POST` passes data using the body of the HTTP request. The length of the URL is limited to 1024 characters, and this is the upper limit for the data that can be sent via `GET`. `POST` can send much larger volumes of data. The limit is set by the web server and is usually about 2 MB.
+ Sending data with `POST` is more secure than with `GET`, because secret data (for example a password) is not displayed directly in the user's web client, unlike the URL, which is almost always visible. Sometimes this advantage turns into a disadvantage - you cannot send data on behalf of someone else.
+ The `GET` method is idempotent, whereas `POST` is not.

[Back to contents](#servlets-jsp-jstl)

## What is the difference between `PrintWriter` and `ServletOutputStream`?
`PrintWriter` is a class for working with a character stream; its instance can be obtained with the `getWriter()` method of `ServletResponse`;

`ServletOutputStream` is a class for working with a byte stream. Its instance is obtained with the `getOutputStream()` method of `ServletResponse`.

[Back to contents](#servlets-jsp-jstl)

## Can `PrintWriter` and `ServletOutputStream` be used in a servlet at the same time?
This will not work, because an attempt to call `getWriter()` and `getOutputStream()` at the same time will throw the `java.lang.IllegalStateException` exception with a message that another method has already been called.

[Back to contents](#servlets-jsp-jstl)

## Tell about the `SingleThreadModel` interface.
The `SingleThreadModel` interface is a marker interface - no method is declared in it. However, if a servlet implements this interface, the `service()` method of this servlet is guaranteed not to be executed simultaneously in two threads. The servlet container either synchronizes access to a single instance, or provides support for a pool of instances and redirects the request to a free servlet.
In other words, the container guarantees the absence of conflicts when simultaneously accessing the variables or instance methods of the servlet. However, there are also other shared resources that, even when this interface is used, remain available to request handlers in other threads. Thus there is little benefit from using this interface, and in the Servlet 2.4 specification it was declared `deprecated`.

[Back to contents](#servlets-jsp-jstl)

## What does _URL encoding_ mean? How is it done in Java?
__URL Encoding__ is the process of converting data into a form of CGI (Common Gateway Interface) that contains no spaces and non-standard characters, which are replaced during encoding by special escape characters. In Java, the method `java.net.URLEncoder.encode(String str, String unicode)` is used to encode a string. The reverse operation of decoding is possible through the method `java.net.URLDecoder.decode(String str, String unicode)`.

> `Hello world!` is converted to `Hello+world%21`.

[Back to contents](#servlets-jsp-jstl)

## What session management methods in servlets do you know?
When a client visits a web resource and makes requests, contextual information about the client is not stored. The HTTP protocol has no means of saving and changing information about the client's previous visits. A session is a connection between the client and the server, established for a certain time, during which the client can send any number of requests to the server. The session is established directly between the client and the web server. Each client establishes its own session with the server. Sessions are used to ensure data storage during several requests of a web page or for processing information entered into a user form as a result of several HTTP connections (for example, a client makes several purchases in an online store; a student answers several tests in a distance learning system).

There are several ways of providing a unique session identifier:

+ __User Authentication__ - Providing credentials by the user himself at the moment of authentication. The information transmitted in this way is later used to maintain the session. This method will not work if the user has logged into the system from several places at the same time.
+ __HTML Hidden Field__ - Assigning a unique value to a hidden field of the HTML page at the moment the user starts a session. This method cannot be used with links, because it needs a form submission with the hidden field each time the request is made. Besides, it is not secure, because such an identifier can easily be substituted.
+ __URL Rewriting__ - Adding the session identifier as a URL parameter. A rather tedious operation, because it requires constantly tracking this identifier in every request or response.
+ __Cookies__ - Using small pieces of data sent by the web server and stored on the user's device. This method will not work if the client disables the use of cookies.
+ __Session Management API__ - Using a special API for session tracking, built on the basis of and on the methods described above, which solves the particular problems of the listed approaches:
    + Most often it is not enough just to track a session; it is also necessary to store some additional data about it that may be needed when processing subsequent requests. Implementing such behavior requires a lot of additional effort.
    + All of the above methods are not universal: for each of them one can find a specific scenario in which it will not work.

[Back to contents](#servlets-jsp-jstl)

## What are _cookies_?
__Cookies__ are a small piece of data sent by the web server and stored on the user's device. Every time the user tries to open a page of the site, the web client sends the cookies belonging to that site back to the web server as part of the HTTP request. They are used to store data on the user's side, and in practice are usually used for:

+ user authentication;
+ storing personal preferences and settings of the user;
+ tracking the state of the user's access session;
+ keeping various statistics.

[Back to contents](#servlets-jsp-jstl)

## What methods for working with cookies are provided in servlets?
The Servlet API provides support for cookies through the class `javax.servlet.http.Cookie`:

+ To get an array of cookies from the request, the `HttpServletRequest.getCookies()` method must be used. There are no methods for adding cookies to `HttpServletRequest`.
+ To add a cookie to the response, `HttpServletResponse.addCookie(Cookie c)` is used. There is no method for getting cookies in `HttpServletResponse`.

[Back to contents](#servlets-jsp-jstl)

## What is _URL Rewriting_?
__URL Rewriting__ is a special rewriting (re-encoding) of the original URL. This mechanism can be used to manage the session in servlets when _cookies_ are disabled.

[Back to contents](#servlets-jsp-jstl)

## Why are the `encodeURL()` and `encodeRedirectURL()` methods needed and how do they differ?
`HttpServletResponse.encodeURL()` provides a way of converting a URL into an HTML hyperlink with the conversion of special characters and spaces, as well as adding the _session id_ to the URL. This behavior is similar to `java.net.URLEncoder.encode()`, but with the addition of an extra `jsessionid` parameter at the end of the URL.

The `HttpServletResponse.encodeRedirectURL()` method converts a URL for subsequent use in the `sendRedirect()` method.

Thus, for HTML hyperlinks with _URL rewriting_ the `encodeURL()` method must be used, and for URLs in redirects - `encodeRedirectUrl()`.

[Back to contents](#servlets-jsp-jstl)

## What is a _"session"_?
__Session__ is a communication between the client and the server, established for a certain time. The session is established directly between the client and the web server at the moment the first request to the web application is received. Each client establishes its own session with the server, which is kept until the work with the application is finished.

[Back to contents](#servlets-jsp-jstl)

## How to notify an object in the session that the session has become invalid or has ended?
To be sure that the object will be notified about the end of the session, it is necessary to implement the `javax.servlet.http.HttpSessionBindingListener` interface. Two methods of this interface: `valueBound()` and `valueUnbound()` are used when the object is added as an attribute to the session and when the session is destroyed, respectively.

[Back to contents](#servlets-jsp-jstl)

## What is an effective way to make sure that all servlets are available only to a user with a valid session?
Servlet filters are used to intercept all requests between the servlet container and the servlet. Therefore it is logical to use a corresponding filter to check the necessary information (for example the validity of the session) in the request.

[Back to contents](#servlets-jsp-jstl)

## How can we provide _transport layer security_ for our web application?
To provide _transport layer security_, SSL support must be configured in the servlet container. How exactly this is done depends on the specific implementation of the servlet container.

[Back to contents](#servlets-jsp-jstl)

## How to organize a database connection and logging in a servlet?
When working with a large number of database connections, it is recommended to initialize them in a _servlet context listener_, and also to set them as an attribute of the context so that other servlets can use them.

Logging is connected to the servlet in the standard way for the logger (for example, for _log4j_ it can be a property file or an XML configuration), and then this information is used when configuring the corresponding _context listener_.

[Back to contents](#servlets-jsp-jstl)

## What are the main features introduced in the _Servlet 3_ specification?
+ __Servlet Annotations__. Before Servlet 3 all configuration was contained in `web.xml`, which led to errors and inconvenience when working with a large number of servlets. Examples of annotations: `@WebServlet`, `@WebInitParam`, `@WebFilter`, `@WebListener`.
+ __Web Fragments__. A single web application may contain many modules: all modules are declared in `fragment.xml` in the `META-INF\` folder. This makes it possible to split a web application into separate modules assembled as .jar files in a separate `lib\` directory.
+ __Dynamic addition of web components__. It became possible to add filters and listeners programmatically, using the `ServletContext` object. The methods `addServlet()`, `addFilter()`, `addListener()` are used for this. Using this innovation, it became possible to build a dynamic system in which the necessary object will be created and invoked only when needed.
+ __Asynchronous processing__. Support of asynchronous processing makes it possible to pass the execution of a request to another thread without keeping the whole server busy.

[Back to contents](#servlets-jsp-jstl)

## What authentication methods are available to a servlet?
The servlet specification defines four types of authentication:

+ __HTTP Basic Authentication__ - `BASIC`. When accessing protected resources, a window will appear asking for the authentication data.
+ __Form Based Login__ - `FORM`. A custom HTML form is used:
+ __HTTP Digest Authentication__ - `DIGEST`. Digital authentication with encryption.
+ __HTTPS Authentication__ - `CLIENT-CERT`. Authentication using a client certificate.

```xml
<login-config>
    <auth-method>FORM</auth-method>
    <form-login-config>
        <form-login-page>/login.html</form-login-page>
        <form-error-page>/error.html</form-error-page>
    </form-login-config>
</login-config>
```

[Back to contents](#servlets-jsp-jstl)

## What are _Java Server Pages (JSP)_?
__JSP (JavaServer Pages)__ is a platform-independent, portable and easily extensible technology for developing web applications, which allows web developers to create content that has both static and dynamic components. A JSP page contains text of two types: static source data, which can be formatted in one of the text formats HTML, SVG, WML or XML, and _JSP elements_, which construct dynamic content. In addition, _libraries of JSP tags_ can be used, as well as _EL (Expression Language)_, for embedding Java code into the static content of JSP pages.

The code of a JSP page is translated into Java servlet code by the _Jasper_ JSP page compiler, and then compiled into JVM bytecode.

JSP pages are loaded on the server and managed by the Java EE Web Application. Usually such pages are packed into .war and .ear archive files.

[Back to contents](#servlets-jsp-jstl)

## Why is JSP needed?
JSP extends servlet technology by providing the ability to create dynamic pages with HTML-like syntax.

Although views can be created in servlets too, most of any web page is static, so the servlet code in that case becomes too cluttered and overloaded, and it is easy to make a mistake when writing it.

Another advantage of JSP is hot deployment - the ability to replace one page with another directly in the container without the need to recompile the whole project or restart the server.

However, it is recommended to avoid writing serious business logic in JSP and to use the page only as a view.

[Back to contents](#servlets-jsp-jstl)

## Describe how JSP pages are processed, from the request to the server to the response to the user.
When the user follows a link to the page `page.jsp`, he sends an HTTP request `GET /page.jsp` to the server. Then, on the basis of this request and the text of the page itself, the server generates a Java class, compiles it and executes the resulting servlet, which forms the response to the user in the form of the view of this page, and which the server sends back to the user.

[Back to contents](#servlets-jsp-jstl)

## Tell about the stages (phases) of the JSP lifecycle.
If you look at the code inside a created JSP page, it will look like HTML and will not look like a Java class. The conversion of JSP pages into HTML code is handled by the container, which also creates a servlet for use in the web application.

The lifecycle of JSP consists of several phases, which are managed by the JSP container:

+ __Translation__ - checking and parsing the code of the JSP page to create the servlet code.
+ __Compilation__ - compilation of the servlet source code.
+ __Class Loading__ - loading of the compiled class into memory.
+ __Instantiation__ - invoking the constructor without parameters of the loaded class to initialize it in memory.
+ __Initialization__ - calling the `init()` method of the JSP class object and initializing the servlet configuration with the initial parameters specified in the deployment descriptor (`web.xml`). After this phase the JSP is able to process client requests. Usually these phases happen after the first client request (i.e. lazy loading), but loading and initialization of a JSP can be configured at application startup, similarly to servlets.
+ __Request Processing__ - the long lifecycle of processing client requests by the JSP page. The processing is multithreaded and similar to servlets - a new thread is created for each request, the `ServletRequest` and `ServletResponse` objects are created, and the service methods are executed.
+ __Destroy__ - the last phase of the JSP lifecycle, at which its class is removed from memory. Usually this happens when the server is shut down or the application is unloaded.

[Back to contents](#servlets-jsp-jstl)

## Tell about the JSP lifecycle methods.
The servlet container (for example, Tomcat, GlassFish) creates a servlet class from the JSP page, which inherits the properties of the `javax.servlet.jsp.HttpJspBase` interface and includes the following methods:

+ `jspInit()` - the method is declared in the JSP page and implemented by the container. This method is called once in the JSP lifecycle to initialize the configuration parameters specified in the deployment descriptor. This method can be overridden by defining a _JSP scripting_ element and specifying the necessary initialization parameters;
+ `_jspService()` - the method is overridden automatically by the container and corresponds directly to the JSP code described on the page. This method is defined in the `HttpJspPage` interface; its name begins with an underscore, and it differs from the other lifecycle methods in that it cannot be overridden;
+ `jspDestroy()` - the method is called by the container to remove the object from memory (in the last phase of the JSP lifecycle - Destroy). The method is called only once and can be overridden, providing the opportunity to free the resources that were created in `jspInit()`.

[Back to contents](#servlets-jsp-jstl)

## Which JSP lifecycle methods can be overridden?
Only the `jspInit()` and `jspDestroy()` methods can be overridden.

[Back to contents](#servlets-jsp-jstl)

## How can direct access to a JSP page from the browser be prevented?
There is no direct access to the `/WEB-INF/` directory from the web application. Therefore JSP pages can be placed inside this folder, and thereby access to the page from the browser is forbidden. However, by analogy with the description of servlets, the deployment descriptor will need to be configured:

```xml
<servlet>
    <servlet-name>Example</servlet-name>
    <jsp-file>/WEB-INF/example.jsp</jsp-file>
    <init-param>
        <param-name>exampleParameter</param-name>
        <param-value>parameterValue</param-value>
    </init-param>
</servlet>
    
<servlet-mapping>
    <servlet-name>Example</servlet-name>
    <url-pattern>/example.jsp</url-pattern>
</servlet-mapping>
```

[Back to contents](#servlets-jsp-jstl)

## What is the difference between _dynamic_ and _static_ JSP content?
Static JSP content (HTML, JavaScript code, images, etc.) does not change while the web application is running.

Dynamic resources are created in order to display their content depending on user actions. Usually they are represented as EL (Expression Language) expressions, JSP tag libraries, and so on.

[Back to contents](#servlets-jsp-jstl)

## How to comment out code in JSP?
+ `<!-- HTML comment; is displayed on the JSP page -->` such comments will be visible to the client when viewing the source code of the page.
+ `<%-- JSP comment; is not displayed on the JSP page --%>` such comments are described in the created servlet and are not sent to the client. For any comments on the code or debugging information, this type of comment must be used.

[Back to contents](#servlets-jsp-jstl)

## What are the main types of JSP tags?
+ _JSP expression_: `<%= expression %>` - an expression that will be evaluated with its result redirected to the output;
+ _JSP scriptlet_: `<% code %>` - code added to the `service()` method.
+ _JSP declaration_: `<%! code %>` - code added to the body of the servlet class outside the `service()` method.
+ _JSP page directive_: `<%@ page att="value" %>` - directives for the servlet container with information about the parameters.
+ _JSP include directive_: `<%@ include file="url" %>` - a file in the local system, included during the translation of the JSP into a servlet.
+ _JSP comment_: `<%-- comment --%>` - a comment; it is ignored when the JSP page is translated into a servlet.

[Back to contents](#servlets-jsp-jstl)

## What do you know about JSP actions (_Action tag_ and _JSP Action Elements_)?
__Action tag__ and __JSP Action Elements__ provide means of working with Java Beans, including resources, forwarding requests and creating dynamic XML elements. Such elements always begin with the prefix `jsp:` and are used directly inside a JSP page without the need to connect third-party libraries or make additional settings.

The most commonly used JSP Action Elements are:

+ `jsp:include`: `<jsp:include page="relative URL" flush="true"/>` - includes a file when the page is requested. If the file must be included during the translation of the page, the `page` directive is used together with the `include` attribute;
+ `jsp:useBean`: `<jsp:useBean att=value*/>` or `<jsp:useBean att=value*>...</jsp:useBean>` - finds or creates a Java bean;
+ `jsp:setProperty`: `<jsp:setProperty att=value*/>` - sets the properties of a Java bean, either explicitly or by specifying the corresponding value passed with the request;
+ `jsp:forward`: `<jsp:forward page="relative URL"/>` - passes the request to another page;
+ `jsp:plugin`: `<jsp:plugin attribute="value"*>...</jsp:plugin>` - generates (depending on the browser type) the `OBJECT` or `EMBED` tags for an applet that uses the Java Plugin technology.

[Back to contents](#servlets-jsp-jstl)

## _JSP - servlet - JSP_ interaction.
The application architecture _"JSP - servlet - JSP"_ is called _MVC (Model/View/Controller)_:

+ _Model_ - data and business logic classes;

+ _View_ - JSP pages;

+ _Controller_ - servlets.

[Back to contents](#servlets-jsp-jstl)

## What variable scopes exist in JSP?
The scope of an object is determined by the context into which the object is placed. Depending on the scope, the lifetime of the object is also determined.

The following variable (object) scopes are provided in JSP:

+ `request` scope - the object will be available on the current JSP page, on the forwarding page (when `jsp:forward` is used) or on the included page (when `jsp:include` is used);
+ `session` scope - the object will be placed into the user's session, will be available on all JSP pages, and will exist while the user's session exists, or until it is forcibly removed from it;
+ `application` scope - the object will be available to all users on all JSP pages, and will exist throughout the work of the application or until it is forcibly removed and the application context is gone;
+ `page` scope - the object will be available only on the page where it is defined. On included (`jsp:include`) and forwarded (`jsp:forward`) pages this object will no longer be available.

Thus, for an object to be available to all JSP pages, the `application` or `session` scope must be specified, depending on whether access to the object is required by all users or only by the current one.

The `scope` attribute of the `jsp:useBean` tag is used to specify the required scope when defining an object on a JSP page:

```
<jsp:useBean id="myBean" class="ru.javacore.MyBean" scope="session"/>
```

If the `scope` attribute is not specified, the page scope `page` is set by default.

[Back to contents](#servlets-jsp-jstl)

## What implicit (internal) objects and methods are available on a JSP page?
__JSP implicit objects__ are created by the container when the JSP page is converted into servlet code, to help developers. These objects can be used directly in scriptlets to pass information into the service methods; however, we cannot use implicit objects in a JSP Declaration, because such code goes to the class level.

There are 9 kinds of implicit objects that can be used directly on a JSP page. Seven of them are declared as local variables at the beginning of the `_jspService()` method, and the remaining two can be used as arguments of the `_jspService()` method.

+ `out Object`:

```
<strong>Current Time is</strong>: <% out.print(new Date()); %><br>
```

+ `request Object`:

```
<strong>Request User-Agent</strong>: <%=request.getHeader("User-Agent") %><br>
```

+ `response Object`:

```
<strong>Response</strong>: <%response.addCookie(new Cookie("Test","Value")); %>
```

+ `config Object`:

```
<strong>User init param value</strong>: <%=config.getInitParameter("User") %><br>
```

+ `application Object`:

```
<strong>User context param value</strong>: <%=application.getInitParameter("User") %><br>
```

+ `session Object`:

```
<strong>User Session ID</strong>: <%=session.getId() %><br>
```

+ `pageContext Object`:

```
<% pageContext.setAttribute("Test", "Test Value"); %> 
<strong>PageContext attribute</strong>: {Name="Test",Value="<%=pageContext.getAttribute("Test") %>"}<br>
```

+ `page Object`:

```
<strong>Generated Servlet Name</strong>: <%=page.getClass().getName() %>
```

+ `exception Object`:

```
<strong>Exception occured</strong>: <%=exception %><br>
```

[Back to contents](#servlets-jsp-jstl)

## Which implicit objects are not available on an ordinary JSP page?
The implicit exception object of JSP is not available on ordinary JSP pages. It is used on JSP error pages (_errorpage_) only, to catch the exception thrown by a JSP page and then provide some useful information to the client.

[Back to contents](#servlets-jsp-jstl)

## What do you know about `PageContext` and what are the advantages of using it?
The implicit JSP object - an instance of the class `javax.servlet.jsp.PageContext` - provides access to all namespaces associated with the JSP page, as well as to its various attributes.
The other implicit objects are added to `pageContext` automatically.

The `PageContext` class is an abstract class, and its instance can be obtained by calling the method `JspFactory.getPageContext()`, and released by calling the method `JspFactory.releasePageContext()`.

`PageContext` has the following set of features and capabilities:

+ a single API for serving namespaces of different scopes;
+ several convenient APIs for accessing various `public` objects;
+ a mechanism for obtaining the `JspWriter` for output;
+ a mechanism for serving the use of the session by the page;
+ a mechanism for exposing ("showing") the attributes of the `page` directive to the scripting environment;
+ mechanisms for forwarding or including the current request to other components of the application;
+ a mechanism for handling exceptional situations on error pages _errorpage_.

[Back to contents](#servlets-jsp-jstl)

## How to configure initialization parameters for JSP?
The initialization parameters for JSP are set in the `web.xml` file, similarly to servlets - with the `servlet` and `servlet-mapping` elements. The only difference is specifying the location of the JSP page:

```xml
<servlet>
    <servlet-name>Example</servlet-name>
    <jsp-file>/WEB-INF/example.jsp</jsp-file>
    <init-param>
        <param-name>exampleParameter</param-name>
        <param-value>parameterValue</param-value>
    </init-param>
</servlet>
```

[Back to contents](#servlets-jsp-jstl)

## Why is it not recommended to use scriptlets (scripting elements) in JSP?
JSP pages are used mainly for displaying the presentation (_view_), while the whole business logic (_controller_) and the model (_model_) should be implemented in servlets or model classes. The duty of a JSP page is to create an HTML response from the parameters passed through attributes. Most of JSP contains HTML code, and to help the layout designers understand the JSP code of the page, the functionality of _action_ elements, _JSP EL_, _JSP Standard Tag Library_ is provided. It is exactly these that should be used instead of scriptlets to create a bridge between the (JSP)HTML and (JSP)Java parts.

[Back to contents](#servlets-jsp-jstl)

## Can a class be defined inside a JSP page?
A class can be defined inside a JSP page, but this is considered bad practice:

```java
<%!
private static class ExampleOne {
  //...
}
%>

<%
private class ExampleTwo {
  //...
}
%>
```

[Back to contents](#servlets-jsp-jstl)

## What do you know about the JSP Expression Language (JSP EL)?
__JSP Expression Language (EL)__ is a scripting expression language that allows accessing Java components (JavaBeans) from JSP. Starting with JSP 2.0 it is used inside JSP tags to separate Java code from JSP, providing easy access to Java components and reducing the amount of Java code in JSP pages, or even eliminating it completely.

The development of EL was aimed at making it simpler for designers who have minimal knowledge of the Java programming language. Before the appearance of the expression language, JSP had several special tags, such as scriptlets, expressions and so on, which allowed writing Java code directly on the page. With the expression language, a web designer needs to know only how to organize the call of the corresponding Java methods.

The JSP 2.0 expression language includes:

+ Creation and modification of variables.
+ Control of the program execution flow: branching, execution of various types of iterations, etc.
+ Simplified access to built-in JSP objects.
+ The ability to create custom functions.

The expression language is used inside the construction `${ ... }`. Such a construction can be placed either separately or in the right-hand part of the expression of a tag attribute setting.

[Back to contents](#servlets-jsp-jstl)

## What types of EL operators do you know?
Operators in EL support the most frequently used data manipulations.

Types of operators:

+ Standard relational operators: `==` (or `eq`), `!=` (or `neq`), `<` (or `lt`), `>` (or `gt`), `<=` (or `le`), `>=` (or `ge`).
+ Arithmetic operators: `+`, `-`, `*`, `/` (or `div`), `%` (or `mod`).
+ Logical operators: `&&` (or `and`), `||` (or `or`), `!` (or `not`).
+ The `empty` operator - is used to check a variable for `null`, or for an "empty value", which depends on the type of the object being checked. For example, zero length for a string or zero size for a collection.

[Back to contents](#servlets-jsp-jstl)

## Name the implicit (internal) objects of JSP EL and their differences from JSP objects.
The JSP expression language provides many implicit objects that can be used to get attributes in various scopes and values of parameters. It is important to note that they differ from the implicit objects of JSP and contain attributes in the given scope. The most frequently used implicit object in JSP EL and the JSP page is the pageContext object. The table of implicit JSP EL objects is given below.

[Back to contents](#servlets-jsp-jstl)

## How to disable the use of EL in JSP?
There are two ways to make the expression language ignored on a page:

+ use the directive `<%@ page isELIgnored = "true" %>`,
+ configure `web.xml` (better suited for disabling EL on several pages at once):

```xml
<jsp-config>
    <jsp-property-group>
        <url-pattern>*.jsp</url-pattern>
        <el-ignored>true</el-ignored>
    </jsp-property-group>
</jsp-config>
```

[Back to contents](#servlets-jsp-jstl)

## How to find out the type of the HTTP method using JSP EL?
`${pageContext.request.method}`.

[Back to contents](#servlets-jsp-jstl)

## What is _JSTL (JSP Standard tag library)_?
__JavaServer Pages Standard Tag Library, JSTL__ - an extension of the JSP specification (the end result of _JSR 52_), adding a library of JSP tags for common needs, such as parsing XML data, conditional processing, creating loops and supporting internationalization.

JSTL is an alternative to such kinds of logic built into JSP as _scriptlets_ (direct insertions of Java code). Using a standardized set of tags is preferable, because the resulting code is easier to maintain and it is simpler to separate business logic from display logic.

To use JSTL tags it is necessary to:

+ connect the dependencies, for example in `pom.xml`:

```xml
<dependency>
    <groupId>jstl</groupId>
    <artifactId>jstl</artifactId>
    <version>1.2</version>
</dependency>
<dependency>
    <groupId>taglibs</groupId>
    <artifactId>standard</artifactId>
    <version>1.1.2</version>
</dependency>
```

+ specify the namespace of the main JSTL tags by including the following code on the JSP page:

```
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/sql" prefix="sql" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/xml" prefix="x" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
```

[Back to contents](#servlets-jsp-jstl)

## Which groups of tags does the _JSTL_ library consist of?
The JSTL tag groups according to their functionality:

+ _Core Tags_ provide the capabilities of iteration, exception handling, URL, _forward_, _redirect response_, etc.
+ _Formatting Tags_ and _Localization Tags_ provide the capabilities of formatting numbers and dates, and support of _i18n_ localization and _resource bundles_.
+ _SQL Tags_ - support of working with databases.
+ _XML Tags_ are used for working with XML documents: parsing, data transformation, execution of _XPath_ expressions, etc.
+ _JSTL Functions Tags_ provide a set of functions that allow performing various operations on strings and the like. For example, concatenating or splitting strings.

[Back to contents](#servlets-jsp-jstl)

## What is the difference between `<c:set>` and `<jsp:useBean>`?
Both tags create instances and place them in the specified scope, but `<jsp:useBean>` only creates an instance of a specific type, while `<c:set>`, having created an instance, additionally allows retrieving a value, for example from request parameters, the session, etc.

[Back to contents](#servlets-jsp-jstl)

## How does `<c:import>` differ from `<jsp:include>` and from the `<%@include %>` directive?
Compared with the action tag `<jsp:include>` and the directive `<%@include %>`, the tag `<c:import>` provides a more advanced inclusion of dynamic resources, because it accesses the source and reads information from it directly, without buffering, and the content is included into the original JSP line by line.

[Back to contents](#servlets-jsp-jstl)

## How can the functionality of JSP be extended?
## What do you know about writing custom JSP tags?
## Give an example of using custom tags.
JSP can be extended by creating custom tags with the necessary functionality, which can be added to a tag library and then used on a JSP page by specifying the required namespace.

> /WEB-INF/exampleTag.tld

```xml
<?xml version="1.0" encoding="UTF-8"?>
<taglib version="2.1" xmlns="http://java.sun.com/xml/ns/j2ee"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://java.sun.com/xml/ns/j2ee web-jsptaglibrary_2_1.xsd">
    <tlib-version>1.0</tlib-version>
    <short-name>example</short-name>
    <uri>/WEB-INF/exampleTag</uri>
    <tag>
        <name>exampleTag</name>
        <tag-class>xyz.company.ExampleTag</tag-class>
        <body-content>empty</body-content>
        <info>The example tag displays Hello World!</info>
    </tag>
</taglib>
```

> xyz.company.ExampleServlet.java

```java
package xyz.company;

import java.io.IOException;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.tagext.TagSupport;

public class ExampleTag extends TagSupport{
    private static final long serialVersionUID = 1L;

    @Override
    public int doStartTag() throws JspException {
        try {
            pageContext.getOut().print("Hello World!");
        } catch(IOException ioException) {
            throw new JspException("Error: " + ioException.getMessage());
        }       
        return SKIP_BODY;
    }
}
```

> exampleTag.jsp

```
<%@ taglib uri="/WEB-INF/exampleTag.tld" prefix="example"%>
<%@ page session="false" pageEncoding="UTF-8"%>
<html>
<head>
<title>Example Tag</title>
</head>
<body>
    <h1>Example Tag</h1>
    <p><example:exampleTage /><p>
</body>
</html>
```

Custom tags can also accept input parameters. For example, there is a need to format a very long number in some style. For this one can use a custom tag like this:

`<mytags:formatNumber number="123456.789" format="#,## #.00"/>`

Using the input parameters, the number must be converted on the JSP page into the form `123,456.79` according to the pattern. Since JSTL does not provide such functionality, a custom tag must be created to get the required result.

[Back to contents](#servlets-jsp-jstl)

## How to make a line break in HTML using JSP?
To insert a line break, the `c:out` tag and the `escapeXml` attribute can be used, which disables the processing of HTML elements. In this case the browser will receive the following code as a string and will process the `<br>` element as required:

`<c:out value="<br> creates a new line in HTML" escapeXml="true"></c:out>`

[Back to contents](#servlets-jsp-jstl)

## Why should standard JSP tags not be configured in `web.xml`?
Standard JSP tags are not configured in `web.xml`, because the tld files are already located inside the `/META-INF/` directory in the jar files of JSTL.

When the container loads the web application and finds tld files in the `/META-INF/` directory of a jar file, it automatically configures them for direct use on JSP pages. All that remains is to specify the namespace on the JSP page.

[Back to contents](#servlets-jsp-jstl)

## How can errors of JSP pages be handled?
To handle exceptions thrown on a JSP page, it is enough to specify a JSP error page and, when creating it, set the value of the _page directive attribute_ `isErrorPage` to `true`. Thus access to the implicit exception objects in JSP is provided, and it becomes possible to pass custom, more informative error messages to the client. The deployment descriptor is configured as follows:

```xml
<error-page>
     <error-code>404</error-code>
     <location>/error.jsp</location>
</error-page>
  
<error-page>
     <exception-type>java.lang.Throwable</exception-type>
     <location>/error.jsp</location>
</error-page>
```

[Back to contents](#servlets-jsp-jstl)

## How is error handling done with JSTL?
To catch and handle exceptions in the utility methods of the class, the JSTL Core Tags `c:catch` and `c:if` are used.

> The `c:catch` tag catches the exception and wraps it into the variable `exception`, which is available for processing in the `c:if` tag:

```
<c:catch var ="exception">
   <% int x = 42/0;%>
</c:catch>  
<c:if test = "${exception ne null}">
   <p>Exception is : ${exception} <br />
   Exception Message: ${exception.message}</p>
</c:if>
```

Note that the JSP EL expression language is used in the `c:if` tag.

[Back to contents](#servlets-jsp-jstl)

## How is JSP configured in the deployment descriptor?
To configure various parameters of JSP pages, the `jsp-config` element is used, which is responsible for:

+ controlling the scriptlet elements on a page;
+ controlling the execution of the expression language;
+ defining the URL pattern for encoding;
+ defining the size of the buffer used for the objects on the page;
+ designating groups of resources matching a URL pattern that must be processed as XML documents.

```xml
<jsp-config>
    <taglib>
        <taglib-uri>http://company.xyz/jsp/tlds/customtags</taglib-uri>
        <taglib-location>/WEB-INF/exampleTag.tld</taglib-location>
    </taglib>
</jsp-config>
```

[Back to contents](#servlets-jsp-jstl)

## Can JavaScript be used on a JSP page?
Yes, it is possible. Although JSP is a server-side technology, in the end it still creates an `HTML` page, to which JavaScript and CSS can be added.

[Back to contents](#servlets-jsp-jstl)

## Is a session object always created on a JSP page, and can its creation be disabled?
A JSP page, by default, always creates a session. Using the `page` directive with the `session` attribute, this behavior can be changed:

`<%@ page session ="false" %>`

[Back to contents](#servlets-jsp-jstl)

## What is the difference between `JSPWriter` and the servlet `PrintWriter`?
`PrintWriter` is the object responsible for writing the contents of the response to a request. `JspWriter` uses the `PrintWriter` object for buffering. When the buffer is filled or flushed, `JspWriter` uses the `PrintWriter` object to write the contents into the response.

[Back to contents](#servlets-jsp-jstl)

## Describe the general practical principles of working with JSP.
Following these rules is considered good practice when working with the JSP technology:

+ One should avoid using scriptlet elements on the page. If the _action_, _JSTL_ and _JSP EL_ elements do not satisfy the needs, it is desirable to write your own tag.
+ It is recommended to use different kinds of comments: JSP comments are needed at the code level and for debugging, because they will not be shown to the client.
+ Do not place any business logic inside a JSP page. Pages should be used only to create responses to the client.
+ To improve performance it is better to disable the creation of a session on the page when it is not required.
+ The `taglib` and `page` directives at the beginning of a JSP page improve the readability of the code.
+ The `include` directive and the `jsp:include` action element should be used properly. The first is used for static resources, and the second for dynamic runtime resources.
+ Exception handling should be done with the help of error pages. This helps to avoid invoking special utility methods and can improve performance.
+ The CSS and JavaScript used should be placed in separate files and connected at the beginning of the page.
+ In most cases JSTL should be sufficient for all needs. If this is not the case, one should first analyze the logic of the application and try to move the execution of code into a servlet, and then use on the JSP page only the result, passed through attributes.

[Back to contents](#servlets-jsp-jstl)

# Sources
+ [javastudy.ru](http://javastudy.ru/interview/jee-servlet-api-questions/)
+ [java2ee.ru](http://www.java2ee.ru/servlets/)
+ [Java-online](http://java-online.ru/jsp-questions.xhtml)
+ [Codenet](http://www.codenet.ru/webmast/java/jsp.php)
+ [JavaTalks Articles](https://articles.javatalks.ru/articles/24)

[Interview questions](README.md)
