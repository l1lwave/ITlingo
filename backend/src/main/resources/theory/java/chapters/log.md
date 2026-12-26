[Interview questions](README.md)

# Logging
+ [What types of logs exist?](#what-types-of-logs-exist)
+ [What are the parts of the log4j logging system?](#what-are-the-parts-of-the-log4j-logging-system)
+ [What is a _Logger_ in log4j?](#what-is-a-logger-in-log4j)
+ [What is an _Appender_ in log4j?](#what-is-an-appender-in-log4j)
+ [What is a _Layout_ in log4j?](#what-is-a-layout-in-log4j)
+ [List the logging levels in log4j. Name their order of priority.](#list-the-logging-levels-in-log4j-name-their-order-of-priority)
+ [What ways of configuring log4j exist?](#what-ways-of-configuring-log4j-exist)

## What types of logs exist?
+ system (System);
+ security (Security);
+ application (Application, Business).

> A user logs into an application, and the password is checked. This action belongs to security (Security). Then the user starts some module. This is an application-level event (Application). When it starts, the module calls another module to get some additional data and makes other calls - these are system actions (System).

[Back to contents](#logging)

## What are the parts of the log4j logging system?
The logging system consists of three main parts:

+ the part that controls logging - __logger__;
+ the part that adds records to the log - __appender__;
+ the part that defines the format of the record - __layout__.

[Back to contents](#logging)

## What is a _Logger_ in log4j?
__Logger__ is an object of the class `org.apache.log4j.Logger`, which is used as the control interface for logging messages, with the ability to set the level of detail. The logger checks whether the message needs to be processed. If logging is required, the message is passed to the appender; if not, the system stops processing this message.

[Back to contents](#logging)

## What is an _Appender_ in log4j?
__Appender__ is a named log event object that implements the interface `org.apache.log4j.Appender` and adds events to the log. The appender calls various helper tools - a layout, a filter, an error handler (if they are defined and needed). During this work it is finally decided whether the message must be written, and the message is given its final content and form.

In log4j, the log can be represented by:

+ a console;
+ a file;
+ a socket;
+ an object of a class implementing `java.io.Writer` or `java.io.OutputStream`;
+ a JDBC storage;
+ a JMS topic;
+ the NT Event Log;
+ SMTP;
+ Syslog;
+ Telnet.

The most commonly used log4j appenders:

+ `org.apache.log4j.ConsoleAppender` - output to the console;
+ `org.apache.log4j.FileAppender` - appending to a file;
+ `org.apache.log4j.DailyRollingFileAppender` - appending to a file, with the file rolled over after a given period of time;
+ `org.apache.log4j.RollingFileAppender` - appending to a file, with the file rolled over when it reaches a certain size;
+ `org.apache.log4j.varia.ExternallyRolledFileAppender` - an extension of _RollingFileAppender_ that rolls the file over on a command received through a given port;
+ `org.apache.log4j.net.SMTPAppender` - sending a message by SMTP;
+ `org.apache.log4j.AsyncAppender` - allows asynchronous work using a separate thread, when messages are written only once an intermediate buffer reaches a certain fill level;
+ `org.apache.log4j.nt.NTEventLogAppender` - adding to the NT Event Log;
+ `org.apache.log4j.net.SyslogAppender` - adding to Syslog;
+ `org.apache.log4j.jdbc.JDBCAppender` - writing to a JDBC storage;
+ `org.apache.log4j.lf5.LF5Appender` - the message is passed to a special GUI interface, LogFactor5;
+ `org.apache.log4j.net.SocketAppender` - sending the message to the given address and port;
+ `org.apache.log4j.net.SocketHubAppender` - sending the message to several remote servers at once, connected on a given port;
+ `org.apache.log4j.net.TelnetAppender` - sending the message over the Telnet protocol;
+ `org.apache.log4j.net.JMSAppender` - adding the message to JMS.

[Back to contents](#logging)

## What is a _Layout_ in log4j?
__Layout__ is a subclass of `org.apache.log4j.Layout` that provides the ability to format a message before it is added to the log.

In log4j the following types of layouts exist:

+ `org.apache.log4j.SimpleLayout` - the output is a string containing only the logging level and the message;
+ `org.apache.log4j.HTMLLayout` - formats the message as an HTML table element;
+ `org.apache.log4j.xml.XMLLayout` - composes the message in XML format;
+ `org.apache.log4j.TTCCLayout` - the output message is supplemented with information about the time, thread, logger name and nested diagnostic context;
+ `org.apache.log4j.PatternLayout` / `org.apache.log4j.EnhancedPatternLayout` - message formatting configured with a pattern defined by the user.

[Back to contents](#logging)

## List the logging levels in log4j. Name their order of priority.
+ __OFF__ - no logging;
+ __FATAL__ - fatal error;
+ __ERROR__ - error;
+ __WARN__ - warning;
+ __INFO__ - information;
+ __DEBUG__ - detailed information for debugging;
+ __TRACE__ - tracing of all messages.

The logging levels have the following order of priority:

`ALL < TRACE < DEBUG < INFO < WARN < ERROR < FATAL < OFF`

[Back to contents](#logging)

## What ways of configuring log4j exist?
For log4j to start working, it must be given a configuration. This can be done in several ways:

+ Create the configuration programmatically, i.e. get a logger, set the logging level, attach an appender and set the formatting method.
+ Specify a file or URL as an argument when starting the Java virtual machine: `-Dlog4j.configuration=path/to/configuration/file`, and then read it in the program with `PropertyConfigurator.configure(...)` or `DOMConfigurator.configure(...)` for the `.properties` or `XML` format, respectively.
+ Load the configuration from a file in `XML` or `.properties` format: log4j looks for the configuration file on the classpath. It first looks for the file `log4j.xml` and, if it is not found, for the file `log4j.properties`.

[Back to contents](#logging)

# Sources
+ [Quizful](http://www.quizful.net/)
+ [Skipy](http://skipy.ru/useful/logging.html#log4j_concepts_logger)

[Interview questions](README.md)
