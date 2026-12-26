[Interview questions](README.md)

# Java Server Faces (JSF) (part 1)

+ [What is JSF?](#what-is-jsf)
+ [What is a Managed Bean?](#what-is-a-managed-bean)
+ [What are the three types of tags for text fields in JSF?](#what-are-the-three-types-of-tags-for-text-fields-in-jsf)
+ [What does the @ManagedProperty annotation mean?](#what-does-the-managedproperty-annotation-mean)
+ [What does the @ApplicationScoped annotation indicate?](#what-does-the-applicationscoped-annotation-indicate)
+ [What is resource binding in JSF?](#what-is-resource-binding-in-jsf)
+ [Explain the difference between the required and requiredMessage attributes of the `<h:inputText>` tag.](#explain-the-difference-between-the-required-and-requiredmessage-attributes-of-the-hinputtext-tag)
+ [What types of page navigation are supported in JSF?](#what-types-of-page-navigation-are-supported-in-jsf)
+ [What JSF lifecycle phases do you know?](#what-jsf-lifecycle-phases-do-you-know)
+ [Explain the purpose of the `<h:form>` tag.](#explain-the-purpose-of-the-hform-tag)
+ [Which tags are used for action and navigation?](#which-tags-are-used-for-action-and-navigation)
+ [Which components are used to display data in a table?](#which-components-are-used-to-display-data-in-a-table)
+ [What is an event?](#what-is-an-event)
+ [How can we get a generated event?](#how-can-we-get-a-generated-event)
+ [What different types of events exist in JSF?](#what-different-types-of-events-exist-in-jsf)
+ [What is a listener class?](#what-is-a-listener-class)
+ [What is the purpose of Facelets tags?](#what-is-the-purpose-of-facelets-tags)
+ [Name several Facelets tags.](#name-several-facelets-tags)
+ [What different types of validation are used in JSF?](#what-different-types-of-validation-are-used-in-jsf)
+ [What types of expressions are supported by the JSF EL (Expression Language)?](#what-types-of-expressions-are-supported-by-the-jsf-el-expression-language)
+ [What is the difference between immediate and deferred expressions?](#what-is-the-difference-between-immediate-and-deferred-expressions)
+ [Explain the difference between a value expression and a method expression.](#explain-the-difference-between-a-value-expression-and-a-method-expression)
+ [Tell me about the @ViewScoped, @SessionScoped, @CustomScoped and @RequestScoped annotations.](#tell-me-about-the-viewscoped-sessionscoped-customscoped-and-requestscoped-annotations)
+ [What ways are there to declare a class as a JSF managed bean?](#what-ways-are-there-to-declare-a-class-as-a-jsf-managed-bean)
+ [How are the name and eager attributes used in a Managed Bean?](#how-are-the-name-and-eager-attributes-used-in-a-managed-bean)
+ [What validation tags exist in JSF?](#what-validation-tags-exist-in-jsf)

## What is JSF?

JavaServer Faces (JSF) is a web application framework written in Java. It serves to make it easier to develop user interfaces for Java EE applications. Unlike other MVC frameworks, which are request-driven, the JSF approach is based on the use of components. The state of the user interface components is saved when the user requests a new page and then restored if the request is repeated.

JavaServer Faces includes a set of APIs for representing user interface (UI) components and managing their state, handling events and validating input, defining navigation, as well as support for internationalization (i18n) and accessibility. In JSF 2.0 the Facelets technology is used as the view handler; it replaced JSP.

[Back to contents](#java-server-faces-jsf-part-1)

## What is a Managed Bean?

In JSF technology, managed beans are used to save the state of web pages. The creation of beans and their manipulation are controlled by the JSF implementation, which does the following:

Creates and destroys beans as needed (this explains the origin of the term "managed beans"). The @ManagedBean annotation can be used for creation.

Reads the properties of a bean when a web page is rendered

Sets the properties of a bean when a form is submitted

[Back to contents](#java-server-faces-jsf-part-1)

## What are the three types of tags for text fields in JSF?

`<h:inputText>` - a standard text field for entering data.

`<h:inputSecret>` - the entered data is hidden (for example, with dots).

`<h:inputTextarea>` - used for entering large amounts of text.

[Back to contents](#java-server-faces-jsf-part-1)

## What does the @ManagedProperty annotation mean?

The @ManagedProperty annotation allows injecting one managed bean into another.

[Back to contents](#java-server-faces-jsf-part-1)

## What does the @ApplicationScoped annotation indicate?

The @ApplicationScoped annotation indicates that the managed bean will be available for the lifetime of the application.

[Back to contents](#java-server-faces-jsf-part-1)

## What is resource binding in JSF?

Storing UI labels, dates, messages and other text information of graphical components in various properties files is called resource binding. A typical example is application localization, when several resourcebundle.properties files contain versions of labels for several languages. This makes it possible not to hardcode information in views, but to bind the view dynamically to the code in a managed bean or to a properties file.

This information can then be bound on an xhtml page:

Data on an xhtml page can also be bound to a managed bean with the help of getters and setters.

[Back to contents](#java-server-faces-jsf-part-1)

## Explain the difference between the required and requiredMessage attributes of the `<h:inputText>` tag.

These two attributes declare that the text field must be filled in, as well as the message that will be shown when this rule is violated. This approach is used for validating components, for example, to require a user name, password or email to be entered in the corresponding fields.

[Back to contents](#java-server-faces-jsf-part-1)

## What types of page navigation are supported in JSF?

JSF supports the following types of page navigation:

Implicit Navigation,

Navigation through Managed Bean,

Navigation through faces-config.xml,

Forward versus Redirect navigation

Conditional Navigation

[Back to contents](#java-server-faces-jsf-part-1)

## What JSF lifecycle phases do you know?

Lifecycle phases:

Restore View - for the requested page either the component tree is retrieved (if the page was requested before), or a new component tree is created (if the page is requested for the first time). For the components of the requested page their previous states are restored (the web form is filled with the entered values).

Apply Request Values - all objects of the component tree are assigned the corresponding values from the request. Also, in this phase, events (a click on a button or a link) are added to the event queue if necessary.

Process Validations - the submitted string values are converted to "local values", which can be objects of any type. Validators are applied.

Update Model Values - the properties of the beans bound to the components are changed.

Invoke Application - the action method of the button or link whose click caused the form submission is executed. This method can perform any application processing. It returns a string that is passed to the navigation handler.

Render Response - HTML is generated and sent to the client.

[Back to contents](#java-server-faces-jsf-part-1)

## Explain the purpose of the `<h:form>` tag.

The `<h:form>` tag generates an HTML form element, which uses a "POST" request to submit the form and send the form data. Decoding behavior: it gets the Map from the "requestParameterMap" property of ExternalContext. If the map contains the "clientId" of this UIForm component, then setSubmitted(true) is called on the form, otherwise setSubmitted(false) is called on the form.

Encoding behavior: the value of the "method" attribute must be "post". The value of the "action" attribute must be the result of passing the identifier of the current view to the getActionURL() method of the application's ViewHandler, and then passing the String to the encodeActionURL() method of ExternalContext. ViewHandler.writeState() must be called before the "form" element is closed. You can read more about the details of the form's behavior on the Oracle website.

[Back to contents](#java-server-faces-jsf-part-1)

## Which tags are used for action and navigation?

The tags for action commands and navigation include:

`<h:commandButton>` - generates an HTML button that submits the form and thus allows processing the data entered by the user.

`<h:commandLink>` - generates an HTML hyperlink equivalent to the HTML anchor tag. It can be bound to a managed bean or to an Action class for handling events.

[Back to contents](#java-server-faces-jsf-part-1)

## Which components are used to display data in a table?

The main component for working with tables is `<h:dataTable>`. It has extensive settings for display and for interaction between the view and the managed beans.

[Back to contents](#java-server-faces-jsf-part-1)

## What is an event?

An event is a reaction to a user action, for example pressing a button, activating a link or changing a component. JSF supports listeners, which react to various events that occur and allow processing them.

[Back to contents](#java-server-faces-jsf-part-1)

## How can we get a generated event?

To get a generated event we can use the following entry:

[Back to contents](#java-server-faces-jsf-part-1)

## What different types of events exist in JSF?

JSF distinguishes three kinds of events:

Action Events: an event created by a UI component, for example a command button or a command hyperlink. It is handled in a ManagedBean with the processAction(ActionEvent ae) method.

Value Change Events: an event related to a change of the value of a UI component. Components that can generate value change events include: textfield, radio button, list box, etc. This type of event is created immediately after the value in the UI component changes. It is handled in a ManagedBean with the method someMethod(ValueChangeEvent vc).

Phase Events: this type of event occurs in one of the six JSF lifecycle phases and is executed either at the beginning or at the end of each phase. It is handled in a ManagedBean with the methods: beforePhase(PhaseEvent pe), afterPhase(PhaseEvent pe), PhaseId getPhaseId().

[Back to contents](#java-server-faces-jsf-part-1)

## What is a listener class?

A class associated with an event that occurs is called a listener class. Such a class can be created by implementing the PhaseListener or ActionListener interfaces, or a method with an input parameter (ValueChangeEvent ev).

[Back to contents](#java-server-faces-jsf-part-1)

## What is the purpose of Facelets tags?

JSF provides a special set of tags that gives great flexibility for managing common tags/parts in one place for several applications. These tags make it possible to create a single template that can be used in different applications. Facelets tags are enabled as follows:

[Back to contents](#java-server-faces-jsf-part-1)

## Name several Facelets tags.

The most common Facelets tags: `<ui:component>`, `<ui:composition>`, `<ui:decorate>`, `<ui:define>`, `<ui:fragment>`, `<ui:include>`, `<ui:insert>`, `<ui:param>`, `<ui:remove>`, `<ui:repeat>`.

[Back to contents](#java-server-faces-jsf-part-1)

## What different types of validation are used in JSF?

JSF has two types of validation: Declarative Validations - validation that is triggered by the standard JSF validators or Bean validators. Imperative validation - the standard validation messages are usually not enough, and validation that overrides the standard one belongs to the imperative type of checks.

It is also possible to create your own validator class by implementing the Validator interface and overriding the required method.

[Back to contents](#java-server-faces-jsf-part-1)

## What types of expressions are supported by the JSF EL (Expression Language)?

There are three types of expressions in the JSF Expression Language:

Immediate value expressions - executed immediately when the page is rendered. They are written as ${}.

Deferred value expressions - executed when needed (when they are accessed). Syntax: #{expression}. They are divided into value expressions and method expressions.

Value expression and method expression. Value expressions are divided into read-only and read-write. They are written as #{beanName.propertyName}. Method expressions allow calling a method from the view. Syntax: #{beanName.methodName()}.

[Back to contents](#java-server-faces-jsf-part-1)

## What is the difference between immediate and deferred expressions?

Immediate expressions are executed and evaluated at the stage of rendering the view. Deferred expressions are executed when they are directly invoked. For example, executing a method when a button is pressed, or getting the value of a property when building a fragment of the view (for example, when building a table you need to get the data values).

[Back to contents](#java-server-faces-jsf-part-1)

## Explain the difference between a value expression and a method expression.

A value expression is used to work with properties in a managed bean. If a property has only a getter, such an expression is considered read-only. If a property has both a getter and a setter, the property is readable and writable.

A method expression is used to call a method in a managed bean and get its result (if needed) for further processing in the view or other code.

[Back to contents](#java-server-faces-jsf-part-1)

## Tell me about the @ViewScoped, @SessionScoped, @CustomScoped and @RequestScoped annotations.

@ViewScoped: means that the managed bean exists for the lifetime of the JSF view (while the page is shown).

@SessionScoped: the bean will be available for the whole HTTP session.

@CustomScoped: the bean will live as long as it is in the Map that is created to control the lifetime of beans.

@RequestScoped: the bean exists for the lifetime of the HTTP request-response.

[Back to contents](#java-server-faces-jsf-part-1)

## What ways are there to declare a class as a JSF managed bean?

To declare a class as a managed bean, the annotation is used.

Another way to declare a managed bean is to specify it in faces-config.xml:

[Back to contents](#java-server-faces-jsf-part-1)

## How are the name and eager attributes used in a Managed Bean?

name: specifies the unique name of the class (bean) in JSF. If the name is not specified, the name is the class name with the first letter in lower case.

eager: specifies when the bean is created. If it is true, the bean will be created at application startup; if false, the bean will be created on the first request to it.

[Back to contents](#java-server-faces-jsf-part-1)

## What validation tags exist in JSF?

f:validateLength: checks the length of a string,

f:validateLongRange: checks a numeric range,

f:validateDoubleRange: checks a range for float and double types,

f:validateRegex: checks the value against a regular expression.

[Back to contents](#java-server-faces-jsf-part-1)


[Interview questions](README.md)
