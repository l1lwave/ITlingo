[Interview questions](README.md)

# Spring Framework (part 3)

+ [What is a controller in Spring MVC?](#what-is-a-controller-in-spring-mvc)
+ [What is the difference between the @Component, @Repository and @Service annotations in Spring?](#what-is-the-difference-between-the-component-repository-and-service-annotations-in-spring)
+ [Tell me what you know about DispatcherServlet and ContextLoaderListener.](#tell-me-what-you-know-about-dispatcherservlet-and-contextloaderlistener)
+ [What is ViewResolver in Spring?](#what-is-viewresolver-in-spring)
+ [What is MultipartResolver and when should it be used?](#what-is-multipartresolver-and-when-should-it-be-used)
+ [How do you upload a file in Spring MVC?](#how-do-you-upload-a-file-in-spring-mvc)
+ [How do you handle exceptions in the Spring MVC Framework?](#how-do-you-handle-exceptions-in-the-spring-mvc-framework)
+ [What are the minimal settings needed to create a Spring MVC application?](#what-are-the-minimal-settings-needed-to-create-a-spring-mvc-application)
+ [How would you relate the Spring MVC Framework and the MVC architecture?](#how-would-you-relate-the-spring-mvc-framework-and-the-mvc-architecture)
+ [How do you achieve localization in Spring MVC applications?](#how-do-you-achieve-localization-in-spring-mvc-applications)
+ [How can we use Spring to create a RESTful web service that returns JSON?](#how-can-we-use-spring-to-create-a-restful-web-service-that-returns-json)
+ [How do you validate form data in the Spring Web MVC Framework?](#how-do-you-validate-form-data-in-the-spring-web-mvc-framework)
+ [What do you know about the Spring MVC Interceptor and how is it used?](#what-do-you-know-about-the-spring-mvc-interceptor-and-how-is-it-used)
+ [Tell me about Spring Security.](#tell-me-about-spring-security)

## What is a controller in Spring MVC?

The key interface in Spring MVC is Controller. A controller processes requests for actions performed by users in the user interface, interacting with the service layer, updating the model, and directing users to the appropriate views depending on the results of execution. Controller is the management, the link between the model and the view.

The main controller in Spring MVC is org.springframework.web.servlet.DispatcherServlet. A controller is marked with the @Controller annotation and is often used together with the @RequestMapping annotation, which specifies which requests will be handled by this controller.

[Back to contents](#spring-framework-part-3)

## What is the difference between the @Component, @Repository and @Service annotations in Spring?

@Component - used to mark a class as a Spring component. When annotation scanning is used, such a class will be configured as a Spring bean.

@Controller - a special type of class used in MVC applications. It handles requests and is often used together with the @RequestMapping annotation.

@Repository - indicates that the class is used for searching, retrieving and storing data. The annotation can be used to implement the DAO pattern.

@Service - indicates that the class is a service that implements business logic (in fact it does not differ from Component, but it helps the developer to indicate the semantic meaning of the class).

Any of these annotations can be used to tell the container that a class is a bean. But the different names make it possible to distinguish the purpose of a particular class.

[Back to contents](#spring-framework-part-3)

## Tell me what you know about DispatcherServlet and ContextLoaderListener.

DispatcherServlet is the dispatcher servlet. This servlet analyzes requests and directs them to the appropriate controller for processing. In Spring MVC the DispatcherServlet class is the central servlet, which receives requests and directs them to the appropriate controllers. A Spring MVC application can have any number of DispatcherServlet instances, intended for different purposes (for example, for handling user interface requests, REST web service requests, etc.). Each DispatcherServlet instance has its own WebApplicationContext configuration, which defines the servlet-level characteristics, such as the controllers that serve the servlet, handler mapping, view resolution, internationalization, theming, validation, type conversion and formatting, and so on.

ContextLoaderListener is a listener for the start and shutdown of the root Spring WebApplicationContext class. Its main purpose is to bind the lifecycle of the ApplicationContext to the ServletContext, as well as to create the ApplicationContext automatically. This class can be used to access beans from different Spring contexts. It is configured in web.xml:

[Back to contents](#spring-framework-part-3)

## What is ViewResolver in Spring?

ViewResolver is a view resolver. The ViewResolver interface in Spring MVC (from the org.springframework.web.servlet package) supports the resolution of views based on the logical name returned by the controller. There are many implementation classes to support various view resolution mechanisms. For example, the UrlBasedViewResolver class supports direct conversion of logical names into URLs. The ContentNegotiatingViewResolver class supports dynamic view resolution depending on the media type supported by the client (XML, PDF, JSON, etc.). There are also several implementations for integration with various view technologies, such as FreeMarker (FreeMarkerViewResolver), Velocity (VelocityViewResolver) and JasperReports (JasperReportsViewResolver).

InternalResourceViewResolver is an implementation of ViewResolver that makes it possible to find the views returned by the controller for subsequent forwarding to them. It searches by the given path, prefix, suffix and name.

[Back to contents](#spring-framework-part-3)

## What is MultipartResolver and when should it be used?

The MultipartResolver interface is used for uploading files. There are two implementations: CommonsMultipartResolver and StandardServletMultipartResolver, which allow the framework to upload files. By default this interface is not enabled in the application, and it must be specified in the configuration file. After it is configured, any multipart request will be sent to this interface.

[Back to contents](#spring-framework-part-3)

## How do you upload a file in Spring MVC?

Spring provides the MultipartResolver interface for file uploads. In practice you need to configure the configuration file to specify the file upload handler, and then define the necessary method in the Spring controller.

[Back to contents](#spring-framework-part-3)

## How do you handle exceptions in the Spring MVC Framework?

In Spring MVC the HandlerExceptionResolver interface (from the org.springframework.web.servlet package) is intended for dealing with unexpected exceptions that occur during the execution of handlers. By default the DispatcherServlet registers the DefaultHandlerExceptionResolver class (from the org.springframework.web.servlet.mvc.support package). This resolver handles certain standard Spring MVC exceptions by setting a special response status code. You can also implement your own exception handler by annotating a controller method with the @ExceptionHandler annotation and passing the exception type to it as an attribute. In general, exception handling can be described in this way:

Controller Based - specify methods for handling the exception in the controller class. To do this, such methods must be marked with the @ExceptionHandler annotation.

Global Exception Handler - to handle global exceptions Spring provides the @ControllerAdvice annotation.

HandlerExceptionResolver implementation - common exceptions most of the time serve static pages. The Spring Framework provides the HandlerExceptionResolver interface, which makes it possible to define a global exception handler. An implementation of this interface can be used to create your own global exception handlers in the application.

[Back to contents](#spring-framework-part-3)

## What are the minimal settings needed to create a Spring MVC application?

To create a simple Spring MVC application, you need to go through the following steps:

Add the spring-context and spring-webmvc dependencies to the project.

Specify DispatcherServlet in web.xml to handle requests within the application.

Define the Spring bean definitions (with annotations or in XML).

Add the view resolver definition for the views.

Configure the controller class to handle client requests.

[Back to contents](#spring-framework-part-3)

## How would you relate the Spring MVC Framework and the MVC architecture?

Model - any Java bean in Spring acts as the model. Various attributes and properties can be defined inside the class for use in the view.

View - a JSP page, an HTML file, etc. serve to display the necessary information to the user. The view passes the processing of requests to the servlet dispatcher (the controller).

DispatcherServlet (Controller) - this is the main controller in a Spring MVC application, which handles all incoming requests and passes them for processing to various methods in the controllers.

[Back to contents](#spring-framework-part-3)

## How do you achieve localization in Spring MVC applications?

Spring MVC provides a very simple and convenient way to localize an application. To do this, you need to do the following:

Create a resource bundle file, in which the various variants of localized information will be defined.

Define a messageSource in the Spring configuration using the ResourceBundleMessageSource or ReloadableResourceBundleMessageSource classes.

Define a localeResolver of the CookieLocaleResolver class to enable the ability to switch the locale.

With the spring:message element, the DispatcherServlet will determine where in the response the localized message needs to be inserted.

[Back to contents](#spring-framework-part-3)

## How can we use Spring to create a RESTful web service that returns JSON?

The Spring Framework allows creating RESTful web services and returning data in JSON format. Spring provides integration with the Jackson JSON API to make it possible to send JSON responses in a RESTful web service. To send a JSON response from a Spring MVC application, the following settings are required:

Add the Jackson JSON dependencies. With Maven this is done as follows:

Configure the RequestMappingHandlerAdapter bean in the Spring configuration file and set its messageConverters property to use the MappingJackson2HttpMessageConverter bean.

In the controller, use the @ResponseBody annotation to return an Object:

[Back to contents](#spring-framework-part-3)

## How do you validate form data in the Spring Web MVC Framework?

Spring supports the validation annotations from JSR-303, as well as the ability to create your own validator classes. Example of using the annotations:

[Back to contents](#spring-framework-part-3)

## What do you know about the Spring MVC Interceptor and how is it used?

Spring interceptors (Spring Interceptor) are an analogue of the Servlet Filter and make it possible to intercept client requests and process them. A client request can be intercepted in three places: preHandle, postHandle and afterCompletion.

preHandle - the method is used to process requests that have not yet been passed to the controller handler method. It must return true to pass the request to the next interceptor or to the handler method. False indicates that the request is processed by the handler itself and does not need to be passed further. The method can throw exceptions and forward errors to the view.

postHandle - called after the handler method, but before processing by the DispatcherServlet for passing to the view. It can be used to add parameters to the ModelAndView object.

afterCompletion - called after the view is rendered.

To create an interceptor, you need to extend the abstract class HandlerInterceptorAdapter or implement the HandlerInterceptor interface. The interceptors must also be specified in the Spring configuration file.

[Back to contents](#spring-framework-part-3)

## Tell me about Spring Security.

The Spring Security project provides extensive capabilities for protecting an application. In addition to standard settings for authentication, authorization and role distribution, and mapping of available pages, links, etc., it protects against various kinds of attacks (for example, CSRF). It has many different settings but remains easy to use.

[Back to contents](#spring-framework-part-3)

[Interview questions](README.md)
