[Interview questions](README.md)

# JMS

+ [What is JNDI?](#what-is-jndi)
+ [What is JMS?](#what-is-jms)
+ [What is MOM?](#what-is-mom)
+ [What components does the messaging architecture consist of?](#what-components-does-the-messaging-architecture-consist-of)
+ [What messaging models do you know in JMS? Describe them.](#what-messaging-models-do-you-know-in-jms-describe-them)
+ [Name the main JMS interfaces and say what they are for.](#name-the-main-jms-interfaces-and-say-what-they-are-for)
+ [What does the algorithm for creating programs that work with JMS look like?](#what-does-the-algorithm-for-creating-programs-that-work-with-jms-look-like)
+ [What standard message types are defined in JMS?](#what-standard-message-types-are-defined-in-jms)
+ [What parts does a JMS message consist of?](#what-parts-does-a-jms-message-consist-of)
+ [What parameters can the message header contain?](#what-parameters-can-the-message-header-contain)
+ [What message acknowledgment modes do you know?](#what-message-acknowledgment-modes-do-you-know)

## What is JNDI?

JNDI is an API for accessing directory services that allows clients to bind and look up objects by name. JNDI is defined in Java SE and does not depend on the underlying implementation, that is, you can look up objects in a Lightweight Directory Access Protocol (LDAP) directory or in the Domain Name System (DNS) using the standard API.

[Back to contents](#jms)

## What is JMS?

JMS, Java Message Service, is a Java API (that is, a set of interfaces and classes) for working with Message-Oriented Middleware, originally developed by Sun to let developers create flexible and loosely coupled applications using asynchronous data exchange between applications (clients/servers) through an intermediary. Asynchrony is the main reason JMS was created and is used.

This API is defined in the javax.jms package in the J2EE package tree. JMS supports two messaging models: point-to-point and publish-subscribe.

[Back to contents](#jms)

## What is MOM?

MOM, Message-Oriented Middleware - intermediate-layer middleware software oriented toward message exchange in a distributed environment. It is primarily intended for implementing deferred message exchange, on which a Messaging System is built.

Unlike traditional systems, in a Messaging System applications do not communicate directly but through MOM. If one component of the system wants to send a message to another component, it sends this message to MOM, and MOM then forwards it to the recipient.

[Back to contents](#jms)

## What components does the messaging architecture consist of?

At a high level, the messaging architecture consists of the following components.

Provider. JMS is only an API, so it needs an implementation of the way messages are exchanged, that is, a provider (also known as a message broker). The provider handles the buffering and delivery of messages.

Clients. A client is any Java application or component that produces or consumes messages through the provider. "Client" is a general term for a producer, sender, publisher, consumer, receiver and subscriber.

Messages. An object that clients send to or receive from the provider.

Administered objects. The message broker must provide the client with administered objects (connection factories and destinations) through a JNDI lookup or injection (as you will see later).

[Back to contents](#jms)

## What messaging models do you know in JMS? Describe them.

There are two "basic" messaging models:

Point-to-Point (P2P) model - in this model the destination used to store messages is called a queue, a Queue object. In this model one client puts a message into the queue, and another receives it. As soon as receipt of the message is acknowledged, the message provider removes it from the queue.

Publisher-Subscriber model - the destination is called a topic, a Topic object. When this model is used, a client publishes a message to a topic, and all subscribers of this topic receive the message.

[Back to contents](#jms)

## Name the main JMS interfaces and say what they are for.

Let us consider the main interfaces:

ConnectionFactory - an object responsible for creating a JMS Connection. The MOM administrator creates this object and binds it to the JNDI tree, so that a JMS client can access the ConnectionFactory using the standard JNDI lookup mechanism. The data of your JMS server must be passed in the initialization parameters. In the case of the point-to-point model javax.jms.QueueConnectionFactory is used, and in the case of the pub-sub model - javax.jms.TopicConnectionFactory.

Connection - an abstract representation of the real connection between a JMS client and MOM. It creates a Session object. In the case of the point-to-point model javax.jms.QueueConnection is used, and in the case of the pub-sub model - javax.jms.TopicConnection.

Session - an object created by a JMS Connection and used by clients to send and receive messages. In the case of point-to-point javax.jms.QueueSession is used, and in the case of pub-sub - javax.jms.TopicSession. In fact, this is the main "workhorse" of JMS.

Destination - either a queue or a topic, depending on the model used: javax.jms.Queue or javax.jms.Topic. Like ConnectionFactory, the destination is bound to the JNDI tree.

MessageProducer - the object that actually sends messages. In the point-to-point model it is javax.jms.QueueSender, and in the pub-sub model - javax.jms.TopicPublisher.

MessageConsumer - the object that receives messages. In the point-to-point model it is javax.jms.QueueReceiver, and in the pub-sub model - javax.jms.TopicSubscriber.

Message - a message. The types of messages are discussed below.

[Back to contents](#jms)

## What does the algorithm for creating programs that work with JMS look like?

The whole algorithm can be worked out from the table of interfaces. It looks like this:

Connect to the server using a ConnectionFactory.

Get a Connection from the ConnectionFactory.

Create a single-threaded Session context from the connection.

Get the Destination buffer bound to a specific address in order to create the interfaces for sending and receiving messages.

Create a MessageProducer object for sending or a MessageConsumer object for receiving messages.

Separately comes the stage of creating the message to be sent.

[Back to contents](#jms)

## What standard message types are defined in JMS?

JMS defines the following standard message types:

StreamMessage - a stream of Java primitive types. It can be read from standard input/output interfaces.

MapMessage - contains information in the form of a collection of key-value pairs (String, Object).

TextMessage - an ordinary text message containing a string.

ObjectMessage - for transferring Serializable objects.

BytesMessage - a list of uninterpreted bytes. It can be used to transfer files.

In addition, some implementations (for example, OpenFusion and WebLogic) provide one more "almost standard" type:

XMLMessage - an extension of TextMessage, used to deliver XML messages.

All message types are subclasses of javax.jms.Message.

[Back to contents](#jms)

## What parts does a JMS message consist of?

Any JMS message has 3 component parts:

Header. A set of properties supplied by default for any message, containing standard information for identifying and routing messages.

Properties. Name/value pairs that the application can set or read; properties also allow the destination to filter messages based on their values.

Body. Actually contains the message and can have one of several formats (text, bytes, object, etc.).

[Back to contents](#jms)

## What parameters can the message header contain?

The message header contains additional information that the developer can use in the application. JMS provides get and set methods for each header field. Some of them are set automatically, others can be used by the application developer.

JMSDestination (type String) - contains the name of the destination to which the message is sent.

JMSDeliveryMode (type int) - determines whether the message is persistent or not. It can have only two values: DeliveryMode.PERSISTENT and DeliveryMode.NON_PERSISTENT. A persistent message is delivered "once and only once"; a non-persistent message is delivered "at most once". "At most once" implies that delivery may not take place at all.

JMSExpiration (type long) - determines when the message expires and is removed from the system. 0 means that the message will live until it is delivered.

JMSPriority (type int) - as the name suggests, determines the priority of the message (from 0 to 9). By default it is 4.

JMSMessageID (type String) - a unique identifier of the message.

JMSTimestamp (type long) - contains information about when exactly MOM accepted the message from the producer.

JMSCorrelationID (type String) - can be used by the developer to correlate messages: for example, if you want to send a number of messages combined into one logical group (such as a set of goods in an order), you can add the order number to this header field of each message about a product.

JMSReplyTo (type Destination) - can be used by the developer so that the consumer knows to which destination it should send a reply, if it wishes to.

JMSType (type String) - the field can be used by the developer to give the application information on how to handle this message. The type here is understood as an application-specific type, not the one used above in the section "message types".

JMSRedelivered (type Boolean) - means that the message was delivered to the recipient, but the recipient did not acknowledge receiving it.

[Back to contents](#jms)

## What message acknowledgment modes do you know?

JMS supports three "basic" message acknowledgment modes.

AUTO_ACKNOWLEDGE - in the case of synchronous message receipt, the acknowledgment is performed automatically when the receive() method returns a value without throwing an exception. In the case of asynchronous message receipt, the acknowledgment is performed when the onMessage() method returns.

DUPS_OK_ACKNOWLEDGE - the work of acknowledging the receipt of a message is delegated to the Session. Messages will be redelivered in case of an error or a "crash" of the system.

CLIENT_ACKNOWLEDGE - the client must call the acknowledge() method of the javax.jms.Message interface to explicitly acknowledge receipt of a message. When this method is called, the receipt of the current and all previously received messages is acknowledged.

[Back to contents](#jms)


[Interview questions](README.md)
