[Interview questions](README.md)

# XML
+ [What is _XML_?](#what-is-xml)
+ [What is _DTD_?](#what-is-dtd)
+ [How does _well-formed XML_ differ from _valid XML_?](#how-does-well-formed-xml-differ-from-valid-xml)
+ [What is an "_XML namespace_"?](#what-is-an-xml-namespace)
+ [What is XSD? What are its advantages over XML DTD?](#what-is-xsd-what-are-its-advantages-over-xml-dtd)
+ [What types exist in XSD?](#what-types-exist-in-xsd)
+ [What methods of reading XML do you know? Describe the strengths and weaknesses of each method.](#what-methods-of-reading-xml-do-you-know-describe-the-strengths-and-weaknesses-of-each-method)
+ [When should you use _DOM_ parsers, and when _SAX_ or _StAX_ parsers?](#when-should-you-use-dom-parsers-and-when-sax-or-stax-parsers)
+ [What ways of writing XML do you know?](#what-ways-of-writing-xml-do-you-know)
+ [What is _JAXP_?](#what-is-jaxp)
+ [What is _XSLT_?](#what-is-xslt)

## What is _XML_?
__XML, eXtensible Markup Language__ is a language with a simple formal syntax, well suited for creating and processing documents by programs, and at the same time convenient for people to read and create documents.

XML is extensible: it does not fix the markup used in documents, and the developer is free to create markup according to the needs of a specific domain, limited only by the syntactic rules of the language.

[Back to contents](#xml)

## What is _DTD_?
__DTD, Document Type Definition__ is a predefined set of rules that specifies the relationships between elements and attributes.

> For example, the DTD for HTML says that the `DIV` tag must be inside the `BODY` tag and may occur many times, `TITLE` must be inside `HEAD` and occur only once, and `SCRIPT` may occur any number of times in both places.

A DTD is usually described directly in the document as a declaration starting with `<!DOCTYPE ... >`, or in a separate file.

[Back to contents](#xml)

## How does _well-formed XML_ differ from _valid XML_?
Depending on the level of conformance to the standards, a document may be "well-formed" (correctly constructed), or "valid" (conforming).

The main features of _well-formed XML_ follow from the formal description of the standard:

+ The document has exactly one root element, which contains all the others. That is, `<document>...</document><appendix>...</appendix>` is not an XML document.
+ All opened tags must be closed. HTML, for example, allows many tags not to be closed (`<p>`, `<body>`, `<li>`, `<td>` and many others). In XML this is not allowed.
+ Single tags (such as `<br>`) have a special notation to distinguish them from opening tags: `<br/>`. But it is also possible to write the full form `<br></br>`.
+ Tag names are case-sensitive. If you open a tag `<SiteDescription>`, it must be closed with exactly the same name; `</sitedescription>` is not allowed.
+ Tags must not overlap. Something like this must not appear: `<em><b>...</em></b>`.
+ All attribute values must be enclosed in double quotes (`"`).
+ There are three characters - `<`, `>` and `&` - which must always be escaped with `&lt;`, `&gt;` and `&amp;`. Inside attribute values, the double quote must also be escaped with `&quot;`.
+ All characters in the document must conform to the declared encoding.

A document is _valid_ if it is formed in compliance with all the syntactic rules of a specific XML language, i.e. it conforms to its _DTD_.

__*well-formed XML* is syntactically correct (it can be parsed by a parser), while _valid XML_ is correct both syntactically and semantically (it satisfies the rules of a predefined vocabulary and grammar (DTD)).__

[Back to contents](#xml)

## What is an "_XML namespace_"?
__XML namespace__ is a collection of names, identified by a URI reference, used in XML documents to designate element types and name attributes. An XML namespace differs from the "namespaces" usually used in computer science in that, in the XML variant, it has an internal structure and, from a mathematical point of view, is not a set.

> Namespaces are declared with the XML attribute `xmlns`, whose value must be a _URI_, and a prefix that uniquely identifies the namespace of each element.

All element names within a namespace must be unique.

In general, an XML namespace does not require that its vocabulary be defined.

An XML document may contain element and attribute names from several XML vocabularies. Each vocabulary has its own namespace - this is how the ambiguity of element and attribute names is resolved.

[Back to contents](#xml)

## What is XSD? What are its advantages over XML DTD?
__XSD, XML Schema Definition, XML Schema__ is a language for describing the structure of an XML document. In particular, XML Schema describes:

+ the _vocabulary_ - the names of elements and attributes;
+ the _content model_ - the relationships between elements and attributes, as well as their _structure_ in the document;
+ the _data types_ used.

__The advantages of XSD over DTD__ are the following:

+ Unlike XSD, DTD is not XML and has its own syntax. Because of this, various problems with encoding and validation of XML documents may arise.

+ When using XSD, the XML parser can check not only the correctness of the XML document's syntax, but also its structure, content model and data types. XML DTD has only one data type - the string - so if, for example, a numeric field contains text, the document can still pass validation, because XML DTD cannot check data types.

+ A single XML document cannot be associated with more than one DTD, and therefore it can be validated only against one DTD description. XSD is extensible and allows several vocabularies to be included for describing typical tasks.

+ XSD has built-in documentation facilities that allow creating self-contained documents that do not require additional description.

[Back to contents](#xml)

## What types exist in XSD?
__Simple type__ is a type definition for a value that can be used as the content of an element or an attribute. This type cannot contain elements or have attributes.

```xsd
<xsd:element name='price' type='xsd:decimal'/>
...
<price>45.50</price>
```

__Complex type__ is a type definition for elements that can contain attributes and other elements.

```xsd
<xsd:element name='price'>
    <xsd:complexType base='xsd:decimal'>
        <xsd:attribute name='currency' type='xsd:string'/>
    </xsd:complexType>
</xsd:element>
...
<price currency='US'>45.50</price>
```
[Back to contents](#xml)

## What methods of reading XML do you know? Describe the strengths and weaknesses of each method.
__DOM (Document Object Model)__ - _object-based_ - reads XML, recreating it in memory as an object structure; the XML document is represented as a set of tags - nodes. Each node can have an unlimited number of child nodes. Each child can also contain several levels of descendants, or none at all. Thus the result is a kind of tree.

> ➖ Low speed.

> ➖ Consumes a lot of memory.

> ➕ Simple to program.

> ➕ If the XML contains many objects with cross-references to each other, it is enough to pass through the document twice: the first time create the objects without references and fill a "name-object" dictionary, the second time restore the references.

> ➕ If there is an error in the XML, a half-built structure remains in memory, which will be destroyed automatically.

> ➕ Suitable both for reading and for writing.

__SAX (Simple API for XML)__ - _event-based_ - reads an XML document, reacting to the events that occur (an opening or closing tag, a string, an attribute) by calling event handlers provided by the application. Unlike DOM, it does not keep the document in memory.

> ➕ High speed.

> ➕ Consumes little memory.

> ➗ Rather complicated to program.

> ➖ If the XML contains many objects with cross-references to each other, one has to organize temporary storage of string references, so that they can later be converted into pointers once the document has been read.

> ➖ If there is an error in the XML, a half-built structure of the domain remains in memory; the programmer must destroy it correctly by hand.

> ➖ Suitable only for reading.

__StAX (Stream API for XML)__ - _streaming_ - consists of two sets of APIs for processing XML that provide different levels of abstraction. The cursor-based API allows applications to work with XML as a stream of tokens (or events); the application can check the status of the parser and get information about the last parsed token, and then move on to the next one. The second, higher-level API, which uses event iterators, allows the application to process XML as a series of event objects, each of which interacts with a fragment of the application's XML structure. All that is required from the application is to determine the type of the parsed event, cast it to the corresponding concrete type, and use the appropriate methods to get the information related to the event.

> ➗ Keeps the advantages that SAX has over DOM.

> ➕ It is not based on callback handlers, so the application does not have to maintain the emulated state of the parser, as it does when using SAX.

> ➖ Suitable only for reading.

[Back to contents](#xml)

## When should you use _DOM_ parsers, and when _SAX_ or _StAX_ parsers?

DOM is the natural choice when the object of the domain is the XML itself: when you need to know and be able to change the structure of the document, and also when information from the document is used many times.

For a quick one-time reading, SAX or StAX is optimal.

[Back to contents](#xml)

## What ways of writing XML do you know?

__Direct writing__ - writes XML tag by tag, attribute by attribute.

> ➕ High speed.

> ➕ Memory saving: no intermediate objects are created when it is used.

> ➖ Suitable only for writing.

__DOM writing (Document Object Model)__ - creates the full XML structure and only then writes it out.

> ➖ Low speed.

> ➖ Non-optimal memory consumption.

> ➕ Suitable both for writing and for reading.

[Back to contents](#xml)

## What is _JAXP_?
__JAXP, The Java API for XML Processing__ is a set of APIs that simplify the processing of XML data in programs written in Java. It contains implementations of DOM, SAX and StAX parsers, supports XSLT and the ability to work with DTDs.

[Back to contents](#xml)

## What is _XSLT_?
__XSLT, eXtensible Stylesheet Language Transformations__ is a language for transforming XML documents.

XSLT was created for use in _XSL (eXtensible Stylesheet Language)_, a style language for XML. During an XSL transformation, the XSLT processor reads the XML document and the XSLT stylesheet(s). Based on the instructions the processor finds in the XSLT stylesheet(s), it produces a new XML document or a fragment of it.

[Back to contents](#xml)

# Sources
+ [Wikipedia](https://ru.wikipedia.org/wiki/XML)
+ [CIT Forum](http://citforum.ru/internet/xnamsps/index.shtml#ns-decl)
+ [Quizful](http://www.quizful.net/interview/java/xml-and-parsers)

[Interview questions](README.md)
