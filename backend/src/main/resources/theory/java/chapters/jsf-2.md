[Interview questions](README.md)

# Java Server Faces (JSF) (part 2)

+ [What are the advantages of using the JSF Framework?](#what-are-the-advantages-of-using-the-jsf-framework)
+ [What different JSF tags are used for conversion?](#what-different-jsf-tags-are-used-for-conversion)
+ [List the advantages of the expression language.](#list-the-advantages-of-the-expression-language)
+ [Explain the name "backing bean".](#explain-the-name-backing-bean)
+ [What standard JSF tag libraries do you know?](#what-standard-jsf-tag-libraries-do-you-know)
+ [What main functions does a method in a backing bean perform?](#what-main-functions-does-a-method-in-a-backing-bean-perform)
+ [What are the different implementations of the JSF API?](#what-are-the-different-implementations-of-the-jsf-api)
+ [Explain the architecture of JSF.](#explain-the-architecture-of-jsf)
+ [How are the various components rendered on a JSF page?](#how-are-the-various-components-rendered-on-a-jsf-page)
+ [Can JSF contain several configuration files?](#can-jsf-contain-several-configuration-files)
+ [What is the difference between a backing bean and a managed bean?](#what-is-the-difference-between-a-backing-bean-and-a-managed-bean)
+ [How are error messages displayed in JSF?](#how-are-error-messages-displayed-in-jsf)
+ [Explain the purpose of the selectOne menu tag in JSF.](#explain-the-purpose-of-the-selectone-menu-tag-in-jsf)
+ [Explain the difference between the immediate and rendered attributes.](#explain-the-difference-between-the-immediate-and-rendered-attributes)
+ [What two binding methods does JSF support?](#what-two-binding-methods-does-jsf-support)
+ [What is the minimal configuration required for a JSF application?](#what-is-the-minimal-configuration-required-for-a-jsf-application)
+ [What does a navigation rule mean in JSF?](#what-does-a-navigation-rule-mean-in-jsf)
+ [Tell me about the purpose of converter tags in JSF.](#tell-me-about-the-purpose-of-converter-tags-in-jsf)
+ [List the advantages of the data table in JSF.](#list-the-advantages-of-the-data-table-in-jsf)
+ [How do you implement internationalization (localization) (i18n) in JSF?](#how-do-you-implement-internationalization-localization-i18n-in-jsf)
+ [What rendering model is used in JSF?](#what-rendering-model-is-used-in-jsf)
+ [What is a render kit?](#what-is-a-render-kit)
+ [What is a view object?](#what-is-a-view-object)
+ [What is meant by Bean Scope?](#what-is-meant-by-bean-scope)
+ [What is the difference between JSF-1 and JSF-2?](#what-is-the-difference-between-jsf-1-and-jsf-2)
+ [Can a JSF application lack faces-config.xml?](#can-a-jsf-application-lack-faces-configxml)
+ [Compare JSF and the Spring Framework.](#compare-jsf-and-the-spring-framework)
+ [Can we integrate JSF with other popular frameworks such as Spring, Hibernate, etc.?](#can-we-integrate-jsf-with-other-popular-frameworks-such-as-spring-hibernate-etc)

## What are the advantages of using the JSF Framework?

• Separation of business logic from the presentation.

• Management of the state of the UI user interface across several requests to the server.

• Support for implementing custom components.

• Easy transfer of data between different components.

• JSF is a JEE standard, which gives confidence that the declared functions will work. There are many third-party libraries for JSF, for example the PrimeFaces component library.

[Back to contents](#java-server-faces-jsf-part-2)

## What different JSF tags are used for conversion?

• f:convertNumber: used to convert a string to a number.

• f:convertDateTime: used to convert a string to a date format.

• CustomConverter: a user-created JSF converter.

[Back to contents](#java-server-faces-jsf-part-2)

## List the advantages of the expression language.

• Arithmetic, logical and relational operations can be used in the expression language.

• Automatic type conversion.

• Shows empty or missing values as empty strings instead of a NullPointerException.

• Provides easy access to predefined objects, such as the request.

[Back to contents](#java-server-faces-jsf-part-2)

## Explain the name "backing bean".

A Backing Bean is a special JavaBean (a Java class) that collects values from components, reacts to events, and interacts with business logic. It is associated with each component. There may be several of them, and a bean is not mandatory for a UI component; it simply uses it. A backing bean contains fields that are filled from the component (it receives the values entered by the user). A JSF component does not work with Java classes or anything other than a backing bean.

[Back to contents](#java-server-faces-jsf-part-2)

## What standard JSF tag libraries do you know?

The JSF Core Tags library and the JSF HTML Tags library. A namespace can be declared in an xhtml page as follows:

After that, using the specified prefixes, you can use components such as `<h:form>`, `<c:validator>`, etc.

[Back to contents](#java-server-faces-jsf-part-2)

## What main functions does a method in a backing bean perform?

• Validates component data

• Handles component events

• Processes the request to determine which page to navigate to next.

[Back to contents](#java-server-faces-jsf-part-2)

## What are the different implementations of the JSF API?

• ADF Faces: an implementation of the JSF standard by Oracle.

• Reference Implementation (RI): from Sun Microsystems.

• Apache MyFaces: an open source implementation of JavaServer Faces (JSF).

• PrimeFaces: a powerful JSF component library with support for Ajax and JavaScript.

[Back to contents](#java-server-faces-jsf-part-2)

## Explain the architecture of JSF.

JSF is based on the MVC design pattern, which means the separation of business logic from the views. A JSF application contains:

UI components, which represent the states of objects on the server.

Helper classes on the server side.

Validators, event handlers and navigation handlers.

The configuration of the application and of the resources used.

JavaBeans components, which are used as the model with the necessary functionality and information.

Custom tag libraries for working with event handlers and validators.

Custom tag libraries for working with graphical components.

The JSF architecture scheme is presented below:

[Back to contents](#java-server-faces-jsf-part-2)

## How are the various components rendered on a JSF page?

JSF components are displayed on an xhtml page that includes tag libraries such as the JSF core, HTML and Facelets tags.

[Back to contents](#java-server-faces-jsf-part-2)

## Can JSF contain several configuration files?

Yes, it can. They must be specified in web.xml.

[Back to contents](#java-server-faces-jsf-part-2)

## What is the difference between a backing bean and a managed bean?

Currently there is an opinion that these concepts should not be distinguished (Spring, for example, does this). But if one must answer differently, then:

A backing bean should be defined in request scope. A backing bean is tied to a form.

A managed bean can be defined in request, session, or application scope. This type of bean is registered in the context of the JSF application and can be called or created at any time and place. Managed beans work with JSF graphical components.

[Back to contents](#java-server-faces-jsf-part-2)

## How are error messages displayed in JSF?

System errors can be displayed with the `<h:messages>` tag, which can refer to a graphical component using the for attribute.

[Back to contents](#java-server-faces-jsf-part-2)

## Explain the purpose of the selectOne menu tag in JSF.

The selectOneMenu component allows choosing one value from a list. The component can look like a list box, radio buttons or a menu.

[Back to contents](#java-server-faces-jsf-part-2)

## Explain the difference between the immediate and rendered attributes.

The immediate attribute, when set to true, allows skipping some phases of the JSF lifecycle. For example, when a submit button is pressed and the form must be submitted, validation and conversion will be skipped. The data of, for example, an inputTextField component will not be sent to the model. In general, the view does not reach its model, and the commands on a button with the attribute immediate='true' are executed.

The rendered attribute indicates whether the component should be created (rendered) on the view. This attribute can be set with a boolean expression.

[Back to contents](#java-server-faces-jsf-part-2)

## What two binding methods does JSF support?

Binding the value of a component to a property in a bean or to an external resource.

Binding an instance of a component to a property in a bean.

[Back to contents](#java-server-faces-jsf-part-2)

## What is the minimal configuration required for a JSF application?

At least two configuration files must be set up:

web.xml - the main configuration file of the web application. It contains the deployment details, application configuration and JSF handlers.

faces-config.xml - provides the settings of the application, managed beans, navigation, converters and validators.

[Back to contents](#java-server-faces-jsf-part-2)

## What does a navigation rule mean in JSF?

A navigation rule describes the navigation rules in the application.

[Back to contents](#java-server-faces-jsf-part-2)

## Tell me about the purpose of converter tags in JSF.

Using a converter tag in a component allows transforming data into the required form. For example, in the `<h:outputText>` tag you can specify a converter that will trim a string that is too long:

[Back to contents](#java-server-faces-jsf-part-2)

## List the advantages of the data table in JSF.

Using the table component in JSF provides wide possibilities for working with collections or arrays and displaying their contents in tabular form. Iteration is supported, and there are capabilities for transforming data into the required form, and much more.

[Back to contents](#java-server-faces-jsf-part-2)

## How do you implement internationalization (localization) (i18n) in JSF?

There are various ways to implement localization in JSF, both with standard methods and with other frameworks (for example, Spring). The main point of localization in JSF is the absence of hardcoded values of components, text data, etc. in the code. You need to define a property and bind it with the help of a resource bundle file, which stores a set of values for each language (locale).

[Back to contents](#java-server-faces-jsf-part-2)

## What rendering model is used in JSF?

The JavaServer Faces rendering architecture is based on components. The state of the user interface components is saved when the user requests a new page and then restored if the request is repeated.

[Back to contents](#java-server-faces-jsf-part-2)

## What is a render kit?

A render kit defines a set of components and classes suitable for rendering for a particular client. For example, `<f:view renderKitId="PRIMEFACES_MOBILE"/>` means using the mobile set of components of the PrimeFaces library.

[Back to contents](#java-server-faces-jsf-part-2)

## What is a view object?

A view object is used specifically for the presentation, but is defined outside of it. It contains the information that must be displayed in the view, as well as the validation logic and event handlers, and defines the interaction with the business logic code.

[Back to contents](#java-server-faces-jsf-part-2)

## What is meant by Bean Scope?

Bean scope is a mechanism for binding beans and other objects so that they can be accessed from different components of the web application.

[Back to contents](#java-server-faces-jsf-part-2)

## What is the difference between JSF-1 and JSF-2?

JSF 1 does not support Ajax, annotations, or the use of templates, and it was rather unstable.

[Back to contents](#java-server-faces-jsf-part-2)

## Can a JSF application lack faces-config.xml?

The XML file can be omitted when annotations are used in the code.

[Back to contents](#java-server-faces-jsf-part-2)

## Compare JSF and the Spring Framework.

Spring uses Inversion of Control (IoC) and Dependency Injection (DI), while JSF does not.

Spring consists of many different modules, such as Spring Data, Security, MVC and many other well-integrated parts. This helps to create large applications at lower cost, while JSF will most likely require more coding for many of the necessary functions.

Using DI in Spring makes it possible to inject POJO classes, while JSF can work only with the JEE architecture.

[Back to contents](#java-server-faces-jsf-part-2)

## Can we integrate JSF with other popular frameworks such as Spring, Hibernate, etc.?

Yes, this is possible with all popular frameworks. Usually the application configuration for JSF, Spring, Hibernate, etc. to work together is not complicated, but because of the amount of code required, it is not given here. See the documentation of the required framework.

[Back to contents](#java-server-faces-jsf-part-2)


[Interview questions](README.md)
