[Interview questions](README.md)

# Web Basics
+ [What is _WWW_?](#what-is-www)
+ [What is _W3C_?](#what-is-w3c)
+ [What are the layers of the _OSI_ model?](#what-are-the-layers-of-the-osi-model)
+ [What is _TCP/IP_?](#what-is-tcpip)
+ [What is _UDP_?](#what-is-udp)
+ [How do _TCP_ and _UDP_ differ?](#how-do-tcp-and-udp-differ)
+ [What is a data transfer protocol? What protocols do you know?](#what-is-a-data-transfer-protocol-what-protocols-do-you-know)
+ [What are _HTTP_ and _HTTPS_? How do they differ?](#what-are-http-and-https-how-do-they-differ)
+ [What is _FTP_?](#what-is-ftp)
+ [How do the _GET_ and _POST_ methods differ?](#how-do-the-get-and-post-methods-differ)
+ [What is a _MIME type_?](#what-is-a-mime-type)
+ [What is a _Web server_?](#what-is-a-web-server)
+ [What is a _Web application_?](#what-is-a-web-application)
+ [What is an _Application server_?](#what-is-an-application-server)
+ [How do a _Web server_ and an _Application server_ differ?](#how-do-a-web-server-and-an-application-server-differ)
+ [What is _AJAX_? How is this technology fundamentally organized?](#what-is-ajax-how-is-this-technology-fundamentally-organized)
+ [What is _WebSocket_?](#what-is-websocket)
+ [What is _JSON_?](#what-is-json)
+ [What is a _JSON schema_?](#what-is-a-json-schema)
+ [What are _cookies_?](#what-are-cookies)
+ [What is a _"session"_?](#what-is-a-session)
+ [What are _"authorization"_ and _"authentication"_? How do they differ?](#what-are-authorization-and-authentication-how-do-they-differ)

## What is _WWW_?
__WWW, World Wide Web__ is a distributed system that provides access to interlinked documents located on various computers connected to the Internet. The word _web_ is also used to refer to this term.

[Back to contents](#web-basics)

## What is _W3C_?
__W3C, World Wide Web Consortium__ is an organization that develops and implements technological standards for the WWW.

W3C develops common principles and standards for the Internet, called _"recommendations" (W3C Recommendations)_, which are then implemented by manufacturers of software and equipment. In this way compatibility between software products and hardware of different companies is achieved.

[Back to contents](#web-basics)

## What are the layers of the _OSI_ model?
| # | Layer | Data type (PDU) | Functions | Examples |
|--:|--------------------------------------------------|:-----------------------------------------:|----------------------------------------------------------|:--------------------------:|
| 7 | Application | - | Access to network services | HTTP, FTP |
| 6 | Presentation | - | Data representation and encryption | ASCII, JPEG |
| 5 | Session | - | Management of the communication session | RPC, PAP |
| 4 | Transport | Segments / Datagrams | Direct communication between end points and reliability | TCP, UDP |
| 3 | Network | Packets | Route determination and logical addressing | IP, AppleTalk |
| 2 | Data link | Bits / Frames | Physical addressing | Ethernet, IEEE 802.2, L2TP |
| 1 | Physical | Bits | Work with the transmission medium, signals and binary data | USB, twisted pair |

[Back to contents](#web-basics)

## What is _TCP/IP_?
__TCP/IP__ are the two main network protocols of the Internet. This name is often also used to refer to networks that work on their basis.

__IP (Internet Protocol)__ is a routable protocol responsible for IP addressing, routing, fragmentation and reassembly of packets. Its task is to move a packet between networks - from one router to another, until the packet reaches the destination network. Unlike the protocols of the application and transport layers, the IP protocol is deployed not only on hosts, but also on all gateways (routers). This protocol works without establishing a connection and without guaranteed delivery.

Currently the following two versions of the IP protocol are used:

+ _IPv6_ - the IP address has a length of 128 bits and is written as eight 16-bit fields, using the hexadecimal number system, with the possibility of abbreviating two or more consecutive zero fields to `::`, for example: `2001:db8:42::1337:cafe`
+ _IPv4_ - the IP address has a length of 32 bits and is written as four decimal numbers in the range 0 … 255 separated by dots, for example: `192.0.2.34`.

__TCP (Transmission Control Protocol)__ is a protocol that provides reliable communication between two computers that requires a logical connection. It is responsible for establishing the connection, ordering the sent packets and recovering packets lost during transmission.

The _TCP/IP_ protocol stack includes four layers:

1. _link layer_ - for example Ethernet, IEEE 802.11 Wireless Ethernet, the physical medium and the principles of information encoding
2. _Internet layer_ - for example IP
3. _transport layer_ - for example TCP, UDP
4. _application layer_ - for example HTTP, FTP, DNS

A TCP connection between two nodes begins with a _handshake_:

+ Node _A_ sends node _B_ a special `SYN` packet - an invitation to connect
+ _B_ responds with a `SYN-ACK` packet - agreement to establish the connection
+ _A_ sends an `ACK` packet - confirmation that the agreement has been received

After this the _TCP connection_ is considered established, and the applications running on these nodes can send each other packets with data.

The header of a _TCP/IP_ packet specifies:

+ the IP address of the sender
+ the IP address of the recipient
+ the port number

[Back to contents](#web-basics)

## What is _UDP_?
__UDP, User Datagram Protocol__ is a protocol that provides delivery without requiring a connection with the remote UDP module and without mandatory confirmation of receipt.

UDP adds only four fields of 2 bytes each to the header of the IP packet:

1. _source port field_
2. _destination port field_
3. _length field_
4. _checksum field_

The "source port" and "checksum" fields are not mandatory for use in IPv4. In IPv6, only the "source port" field is optional.

UDP is used by _DNS_, _SNMP_, _DHCP_ and other applications.

[Back to contents](#web-basics)

## How do _TCP_ and _UDP_ differ?
__TCP__ is a connection-oriented protocol, which means a "handshake" is necessary to establish a connection between two hosts. As soon as the connection is established, users can send data in both directions.

+ _Reliability_ - TCP manages acknowledgment, retransmission and timeout of messages. Many attempts are made to deliver a message. If it is lost on the way, the server will request the lost part again. In TCP there is no missing data, nor (in case of numerous timeouts) broken connections.
+ _Ordering_ - if two messages are sent in sequence, the first message will reach the receiving application first. If pieces of data arrive in the wrong order, TCP puts the out-of-order data into a buffer until all the data can be ordered and passed to the application.
+ _Heaviness_ - TCP needs three packets to establish a connection before it sends data. TCP monitors reliability and congestion.
+ _Streaming_ - data is read as a stream of bytes; no special markers are transmitted for message boundaries or segments.

__UDP__ is a simpler, message-based protocol without connection establishment. Protocols of this type do not establish a dedicated connection between two hosts. Communication is achieved by transmitting information in one direction from the source to the receiver, without checking the readiness or the state of the receiver.

+ _Unreliability_ - when a message is sent, it is not known whether it will reach its destination - it may be lost on the way. There are no concepts such as acknowledgment, retransmission, timeout.
+ _Unordering_ - if two messages are sent to one recipient, the order in which they arrive cannot be predicted.
+ _Lightweightness_ - no ordering of messages, no tracking of connections, etc. It is only the transport layer.
+ _Datagrams_ - packets are sent separately and are checked for integrity only if they arrived. Packets have definite boundaries, which are preserved on receipt, that is, a read operation on the receiver will return the message exactly as it was originally sent.
+ _No congestion control_ - for applications with high throughput there is a chance of causing congestion collapse, unless they implement control measures at the application level.

[Back to contents](#web-basics)

## What is a data transfer protocol? What protocols do you know?
__A data transfer protocol__ is a set of logical-level interface agreements that define the exchange of data between different programs. These agreements set a uniform way of transmitting messages and handling errors when software on geographically separated hardware connected by some interface interacts.

The best-known data transfer protocols:

+ HTTP (Hyper Text Transfer Protocol)
+ FTP (File Transfer Protocol)
+ POP3 (Post Office Protocol)
+ SMTP (Simple Mail Transfer Protocol)
+ TELNET (TErminaL NETwork)

[Back to contents](#web-basics)

## What are _HTTP_ and _HTTPS_? How do they differ?
__HTTP, HyperText Transfer Protocol__ is an application-layer protocol for transferring data.

HTTP is based on the "client-server" technology:

+ _Consumers (clients)_, which initiate the connection and send a request;
+ _Providers (servers)_, which wait for a connection to receive a request, perform the necessary actions and send back a message with the result.

HTTP uses global URIs to identify resources.

HTTP is stateless. This means there is no preservation of intermediate state between "request-response" pairs.

The structure of the protocol:

1. _Starting line_ - defines the type of the message;
2. _Headers_ - characterize the message body, the transfer parameters and other information;
3. _Message body_ - the actual data of the message. It must be separated from the headers by an empty line.

The headers and the message body may be absent, but the starting line is a mandatory element, since it specifies the type of the request/response.

__HTTPS, HyperText Transfer Protocol Secure__ is an extension of the HTTP protocol that supports encryption. The data transmitted over HTTPS is "wrapped" in the cryptographic protocol SSL or TLS, which protects against attacks based on eavesdropping on the network connection (provided that encryption is used and the server certificate is verified and trusted).

__Differences between _HTTP_ and _HTTPS___:

+ HTTPS is an extension of HTTP.

+ HTTP uses an unencrypted connection. A connection over HTTPS supports encryption.

+ HTTP works faster and is less resource-intensive, since HTTPS encryption requires additional overhead.

+ Default ports: for HTTP it is TCP port `80`, for HTTPS - TCP port `443`.

[Back to contents](#web-basics)

## What is _FTP_?
__FTP, File Transfer Protocol__ is a protocol for transferring files between computers in a TCP network. With its help you can connect to FTP servers, browse the contents of their directories and download files from the server or upload them to the server. The protocol is built on the "client-server" architecture and uses different network connections to transfer commands and data between the client and the server.

By default it uses TCP port `21`.

[Back to contents](#web-basics)

## How do the _GET_ and _POST_ methods differ?
__GET__ passes data to the server using the URL, whereas __POST__ passes data in the body of the HTTP request. The length of a URL is limited to 1024 characters, and this is the upper limit for the data that can be sent via GET. POST can send much larger volumes of data. The limit is set by the web server and is usually about 2 MB.

Transmitting data with POST is more secure than with GET, because secret data (for example, a password) is not displayed directly in the user's web client, unlike the URL, which is almost always visible. Sometimes this advantage turns into a disadvantage - you will not be able to send data on behalf of someone else.

[Back to contents](#web-basics)

## What is a _MIME type_?
__MIME, Multipurpose Internet Mail Extensions__ is a specification for transferring files of different types over the network: images, music, texts, videos, archives, etc. In HTML, specifying the MIME type is used when transferring form data and inserting various objects on a page.

[Back to contents](#web-basics)

## What is a _Web server_?
__Web server__ is a server that accepts HTTP requests from clients and returns HTTP responses to them. This name is used both for the software that performs the functions of a web server and for the computer on which this software runs.

Web servers can have various additional functions, for example:

+ automation of web page operation;
+ keeping a log of user accesses to resources;
+ user authentication and authorization;
+ support of dynamically generated pages;
+ support of HTTPS for secure connections with clients.

The best-known web servers:

+ Apache
+ Microsoft IIS
+ nginx

[Back to contents](#web-basics)

## What is a _Web application_?
__Web application__ is a client-server application in which the client is a browser and the server is a web server. The logic of a web application is distributed between the server and the client, data is stored mainly on the server, and information is exchanged over the network. One of the advantages of this approach is that clients do not depend on the specific operating system of the user, so a web application is a cross-platform service.

[Back to contents](#web-basics)

## What is an _Application server_?
__Application Server__ is a program that is a server which handles the system support of applications and ensures their life cycle in accordance with the rules defined in the specifications. It can work as a full-fledged independent web server or be a provider of pages for another web server. It provides the exchange of data between applications and clients, takes on functions such as creating the software environment for a running application, identifying and authorizing clients, and organizing a session for each of them.

The best-known Java application servers:

+ Apache Tomcat
+ Jetty
+ JBoss
+ GlassFish
+ IBM WebSphere
+ Oracle Weblogic

[Back to contents](#web-basics)

## How do a _Web server_ and an _Application server_ differ?
The notion of a web server refers rather to a way of transferring data (specifically, over the HTTP protocol), while the notion of an application server refers to a way of running applications (specifically, remote processing of client requests with the help of some programs hosted on the server). These notions cannot be put on the same level. They denote different characteristics of a program. Some programs satisfy only one of these characteristics, and some satisfy several at once.

Can Apache Tomcat run applications? Yes, so it is an application server. Can Apache Tomcat deliver data over HTTP? Yes. Therefore it is a web server.

Take a database in which complex logic is described in stored procedures, and which can even send an SMS in response to SQL queries. Such a database can be called an application server, but not a web server, because it does not work with the client over the HTTP protocol.

Take a plain Apache with no modules enabled for supporting programming languages. It can only serve static files and pictures over the HTTP protocol. This is a web server, but not an application server. Enable the module for supporting PHP and place there a PHP program that makes requests to a database and dynamically generates pages. Now Apache has become an application server too.

[Back to contents](#web-basics)

## What is _AJAX_? How is this technology fundamentally organized?
__AJAX, Asynchronous JavaScript and XML__ is an approach to building interactive user interfaces of web applications, consisting in "background" data exchange between the browser and the web server. As a result, when data is updated the web page is not reloaded completely, and web applications become faster and more convenient.

When using AJAX:

1. The user opens a web page and interacts with one of its elements.
2. A JavaScript script determines what information is needed to update the page.
3. The browser sends the corresponding request to the web server.
4. The web server returns only the part of the document that the request was for.
5. The script makes changes taking the received information into account (without a full page reload).

AJAX is based on two main principles:

1. using the technology of dynamic server calls "on the fly" (without reloading the page completely), through the dynamic creation of:
    + _child frames_;
    + _`<script>` tags_;
    + _`<img>` tags_.
2. using _DHTML_ to dynamically change the content of the page.

AJAX is not an independent technology; it is a concept of using several related technologies:

+ _(X)HTML_, _CSS_ for presenting and styling information;
+ _DOM model_, whose operations are performed by JavaScript on the client side, to provide dynamic display of and interaction with information;
+ _XMLHttpRequest_ or another transport (_IFrame_, _SCRIPT tag_, _..._) for asynchronous data exchange with the web server;
+ _JSON_ or any other suitable format (_formatted HTML_, _text_, _XML_, _..._) for data exchange.

[Back to contents](#web-basics)

## What is _WebSocket_?
__WebSocket__ is a full-duplex communication protocol over a TCP connection, designed for exchanging messages between the browser and the web server in real time.

The _WebSocket_ protocol defines two URI schemes:

+ `ws:` - an unencrypted connection
+ `wss:` - an encrypted connection

[Back to contents](#web-basics)

## What is _JSON_?
__JSON, JavaScript Object Notation__ is a text format for data exchange based on JavaScript.

JSON represents (in encoded form) one of two structures:

+ _A set of "key:value" pairs_;
+ _An ordered list of values_.

The key can only be a string (case-sensitive: names with letters in different cases are considered different).

The following can be used as values:

+ _Object_ - an unordered set of "key:value" pairs enclosed in curly braces `{ }`. The key is described by a string, and the symbol `:` stands between it and the value. The key-value pairs are separated from each other by commas;
+ _Array (one-dimensional)_ - an ordered set of values. The array is enclosed in square brackets `[ ]`. The values are separated by commas.
+ _Number_;
+ _Literals_ `true`, `false` and `null`;
+ _String_ - an ordered set of zero or more Unicode characters, enclosed in quotes `" "`. Characters can be specified using escape sequences beginning with the backslash `\`, or written as a hexadecimal code in UTF-8 encoding in the form `\uFFFF`.

[Back to contents](#web-basics)

## What is a _JSON schema_?
__JSON Schema__ is one of the languages for describing the structure of a JSON document, using the JSON syntax.

It is a self-describing language: the same serialization/deserialization tools can be used both for processing data and for describing its validity.

[Back to contents](#web-basics)

## What are _cookies_?
__Cookies__ are a small piece of data sent by the web server and stored on the user's device. Every time the user tries to open a page of the site, the web client sends the cookies belonging to this site to the web server as part of the HTTP request. They are used to store data on the user's side, and in practice they are usually used for:

+ user authentication;
+ storing the user's personal preferences and settings;
+ tracking the state of the user's access session;
+ keeping various statistics.

[Back to contents](#web-basics)

## What is a _"session"_?
__A session__ is the period of time between the first and the last requests that the user sends from his device to the site's server. A session ends if no requests have come from the user for a certain period of time, or when the connection is broken.

[Back to contents](#web-basics)

## What are _"authorization"_ and _"authentication"_? How do they differ?
__Authentication__ is the verification that a subject is who he claims to be, using some unique information (fingerprints, iris color, voice, etc.), in the simplest case - using a login name and a password.

__Authorization__ is the verification and determination of permissions to perform certain actions (for example, reading a file), in accordance with the previously performed authentication.

Obviously these are different notions, but one cannot exist without the other. That is, having permission to work, you cannot get to your workplace without showing your pass, and likewise there is no point in showing your pass if you do not plan to work. It is precisely the fact that one never exists without the other that leads people to believe they are the same thing.

[Back to contents](#web-basics)

# Sources
+ [Wikipedia](https://ru.wikipedia.org/)

[Interview questions](README.md)
