[Interview questions](README.md)

# Web services

+ [What are web services?](#what-are-web-services)
+ [What is the difference between SOA and a web service?](#what-is-the-difference-between-soa-and-a-web-service)
+ [What is SOAP?](#what-is-soap)
+ [What is REST?](#what-is-rest)
+ [What is the difference between REST and SOAP web services?](#what-is-the-difference-between-rest-and-soap-web-services)
+ [How would you decide which of REST or SOAP web services to use?](#how-would-you-decide-which-of-rest-or-soap-web-services-to-use)
+ [Explain the concept of WSDL.](#explain-the-concept-of-wsdl)
+ [What is JAX-WS?](#what-is-jax-ws)
+ [Tell me about JAXB.](#tell-me-about-jaxb)
+ [Can we send SOAP messages with an attachment?](#can-we-send-soap-messages-with-an-attachment)
+ [What is MTOM?](#what-is-mtom)
+ [What is XOP?](#what-is-xop)
+ [Explain the SOAP envelope element.](#explain-the-soap-envelope-element)
+ [How is the SOAP namespace defined?](#how-is-the-soap-namespace-defined)
+ [What do you know about encoding in SOAP (encoding)?](#what-do-you-know-about-encoding-in-soap-encoding)
+ [What does the encodingStyle attribute define in SOAP?](#what-does-the-encodingstyle-attribute-define-in-soap)
+ [Which two endpoint types of web services does JAX-WS use?](#which-two-endpoint-types-of-web-services-does-jax-ws-use)
+ [What rules exist for encoding a header entry?](#what-rules-exist-for-encoding-a-header-entry)
+ [What do you know about the wsimport tool?](#what-do-you-know-about-the-wsimport-tool)
+ [What do you know about the wsgen tool?](#what-do-you-know-about-the-wsgen-tool)
+ [What differences can you point out between SOAP and other remote access techniques?](#what-differences-can-you-point-out-between-soap-and-other-remote-access-techniques)

## What are web services?

A web service is a software system identified by a web address with standardized interfaces. Web services can interact with each other and with third-party applications by means of messages based on certain protocols (SOAP, XML-RPC, REST, etc.). A web service is a unit of modularity when using a service-oriented architecture of an application. The characteristics of web services include:

+ Interoperability
+ Extensibility
+ The ability of the description to be processed by machines

[Back to contents](#web-services)

## What is the difference between SOA and a web service?

Service-oriented architecture (SOA) is a modular approach to software development based on the use of distributed, loosely coupled, replaceable components equipped with standardized interfaces for interaction over standardized protocols. Software systems developed in accordance with a service-oriented architecture are usually implemented as a set of web services interacting over the SOAP protocol, but other implementations exist too (for example, based on Jini, CORBA, or REST). Web services implementing this concept use XML, JSON, etc., as well as internet protocols such as HTTP(S), SMTP, etc.

[Back to contents](#web-services)

## What is SOAP?

SOAP (from Simple Object Access Protocol - up to the 1.2 specification) is a protocol for exchanging structured messages in a distributed computing environment. Originally SOAP was intended mainly for implementing remote procedure calls (RPC). Now the protocol is used for exchanging arbitrary messages in XML format, not only for calling procedures. The official specification of the latest version 1.2 of the protocol does not expand the name SOAP. SOAP is an extension of the XML-RPC protocol.

SOAP can be used with any application-level protocol: SMTP, FTP, HTTP, HTTPS, etc. However, its interaction with each of these protocols has its own peculiarities, which must be defined separately. Most often SOAP is used on top of HTTP.

[Back to contents](#web-services)

## What is REST?

REST (short for Representational State Transfer) is an architectural style of interaction between components of a distributed application in a network. REST is a coherent set of constraints taken into account when designing a distributed hypermedia system. In certain cases (online shops, search engines, other data-based systems) this leads to improved performance and simpler architecture. In the broad sense, components in REST interact much like clients and servers interact on the World Wide Web. REST is an alternative to RPC.

On the Internet, a remote procedure call can be a regular HTTP request (usually GET or POST; such a request is called a REST request), and the necessary data is passed as request parameters. Web services built taking REST into account, that is, not violating the constraints imposed on them, are called "RESTful".

[Back to contents](#web-services)

## What is the difference between REST and SOAP web services?

Some differences:

+ REST supports various formats: text, JSON, XML; SOAP - only XML,
+ REST works only over HTTP(S), while SOAP can work with various protocols,
+ REST works with resources. Each URL is a representation of some resource. SOAP works with operations that implement some business logic through several interfaces,
+ SOAP based on reading cannot be cached, whereas in that case REST can be cached,
+ SOAP supports SSL and WS-Security, while REST supports only SSL,
+ SOAP supports ACID (Atomicity, Consistency, Isolation, Durability). REST supports transactions, but not all ACID properties are compatible with two-phase commit.

[Back to contents](#web-services)

## How would you decide which of REST or SOAP web services to use?

REST versus SOAP can be rephrased as "Simplicity versus Standard". With REST (simplicity) you get speed, extensibility and support for many formats. With SOAP you get more security features (WS-Security) and transactional security (ACID).

[Back to contents](#web-services)

## Explain the concept of WSDL.

WSDL (Web Services Description Language) is a language for describing web services and access to them, based on XML.

+ Every WSDL 1.1 document can be divided into the following logical parts:
+ type definitions (types) - definition of the kind of XML messages sent and received by the service
+ message elements (message) - messages used by the web service
+ abstract operations (portType) - a list of operations that can be performed with the messages
+ service binding (binding) - the way in which the message will be delivered

[Back to contents](#web-services)

## What is JAX-WS?

Java API for XML Web Services (JAX-WS) is an application programming interface of the Java language for creating web services, which is part of the Java EE platform. JAX-WS is a replacement for the JAX-RPC technology, providing a more document-oriented message model and simplifying the development of web services through the use of annotations, which first appeared in Java SE 5. The JAX-WS technology is a standard and is described in JSR 224. Some advantages:

Using annotations eliminates the need to create web service descriptors.

Endpoints are declared directly in Java classes.

Direct integration with JAXB 2.0.

Resource injection.

MTOM support.

The ability to choose between two development approaches: bottom-up (the programmer develops the endpoint classes himself) and top-down (Java classes are generated from WSDL).

[Back to contents](#web-services)

## Tell me about JAXB.

Java Architecture for XML Binding (JAXB) allows Java developers to map Java classes to XML representations. JAXB provides two main capabilities: serialization of Java objects into XML and vice versa, that is, deserialization from XML back into a Java object. In other words, JAXB makes it possible to store and retrieve data in memory in any XML format, without the need to perform a specific set of loading and saving procedures for XML.

JAXB is especially useful when the specification is complex and changing. In this case, constantly changing XML schema definitions to keep them in sync with Java definitions can take a lot of time and be error-prone.

[Back to contents](#web-services)

## Can we send SOAP messages with an attachment?

Yes, it is possible. Various formats can be sent as attachments: PDF, images or other binary data. SOAP messages work together with the MIME extension, which provides multipart/related:

[Back to contents](#web-services)

## What is MTOM?

MTOM (Message Transmission Optimization Mechanism) is the use of message encoding with the help of a message transmission optimization mechanism. It is a mechanism for transmitting large binary attachments with SOAP messages as raw bytes, as is acceptable for smaller messages.

[Back to contents](#web-services)

## What is XOP?

XOP (XML-binary Optimized Packaging) is a mechanism recommended by the W3C for embedding binary data into the set of XML Information Set items.

[Back to contents](#web-services)

## Explain the SOAP envelope element.

The SOAP envelope element is the root element of a SOAP message and defines the XML document as a SOAP message.

[Back to contents](#web-services)

## How is the SOAP namespace defined?

[Back to contents](#web-services)

## What do you know about encoding in SOAP (encoding)?

SOAP encoding is a method of structuring a request, offered within the SOAP specification, known as SOAP serialization.

[Back to contents](#web-services)

## What does the encodingStyle attribute define in SOAP?

The SOAP encodingStyle defines the serialization rules used in a SOAP message. This attribute can appear on any element, and the scope of this attribute extends to all child elements, even those that do not have this attribute explicitly. For SOAP messages, encoding is undefined by default.

[Back to contents](#web-services)

## Which two endpoint types of web services does JAX-WS use?

JAX-WS uses the following types of web services:

+ RPC (remote procedure call) style web service in JAX-WS;
+ document style web service in JAX-WS.

[Back to contents](#web-services)

## What rules exist for encoding a header entry?

Rules for encoding a header entry:

the header must be identified by a fully qualified name, which contains the namespace URI and the local name. All immediate child elements of the SOAP header must be defined in a namespace.

the SOAP encodingStyle attribute must be used to specify the encoding style of the header.

the SOAP mustUnderstand attribute and the SOAP actor attribute must be used to specify how the entry is to be processed and by whom.

[Back to contents](#web-services)

## What do you know about the wsimport tool?

The wsimport tool is used to parse an existing Web Services Description Language (WSDL) file and generate the necessary files (JAX-WS portable artifacts) for a web service client to access the published web service.

[Back to contents](#web-services)

## What do you know about the wsgen tool?

The wsgen tool is used to analyze an existing web service implementation class and create the necessary files (JAX-WS portable artifacts) for deploying web services.

[Back to contents](#web-services)

## What differences can you point out between SOAP and other remote access techniques?

Some differences:

SOAP is easier to use, because it is not symmetric like DCOM or CORBA.

SOAP is more platform- and language-independent than DCOM or CORBA.

SOAP uses HTTP as the transport protocol and the data is stored in XML format, which can be read by humans, whereas DCOM or CORBA have their own binary formats that are used for transporting data in a complex way.

SOAP identifies an object other than the final URL. SOAP objects are independent and difficult to maintain. With other remote access methods the work may be simpler in this case.

[Back to contents](#web-services)


[Interview questions](README.md)
