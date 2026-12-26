[Interview questions](README.md)

# JSON

+ [What is JSON?](#what-is-json)
+ [What is JSON Schema?](#what-is-json-schema)
+ [What is a JSON object?](#what-is-a-json-object)
+ [What are the syntax rules of a JSON object (array)? Give an example of a JSON object.](#what-are-the-syntax-rules-of-a-json-object-array-give-an-example-of-a-json-object)
+ [What data types are supported in JSON?](#what-data-types-are-supported-in-json)
+ [What are the disadvantages of JSON?](#what-are-the-disadvantages-of-json)
+ [What is JSONP?](#what-is-jsonp)
+ [What is the JSON file extension?](#what-is-the-json-file-extension)
+ [What is the MIME type of JSON?](#what-is-the-mime-type-of-json)
+ [What is JSON used for?](#what-is-json-used-for)
+ [What are the advantages of using JSON?](#what-are-the-advantages-of-using-json)
+ [Which browsers support JSON?](#which-browsers-support-json)
+ [Which function is used to convert JSON text into an object?](#which-function-is-used-to-convert-json-text-into-an-object)
+ [What is a JSON parser?](#what-is-a-json-parser)
+ [What is JSON-RPC?](#what-is-json-rpc)
+ [What is JSON-RPC-Java?](#what-is-json-rpc-java)
+ [What is the role of JSON.stringify?](#what-is-the-role-of-jsonstringify)
+ [How do you create JSON from a PHP array?](#how-do-you-create-json-from-a-php-array)
+ [How do you get a PHP array from a JSON object?](#how-do-you-get-a-php-array-from-a-json-object)
+ [How do you parse JSON in jQuery?](#how-do-you-parse-json-in-jquery)
+ [Which function is used to encode JSON in PHP?](#which-function-is-used-to-encode-json-in-php)
+ [How do you parse JSON in JavaScript?](#how-do-you-parse-json-in-javascript)
+ [How do you create a JSON object in JavaScript?](#how-do-you-create-a-json-object-in-javascript)
+ [How do you validate JSON in PHP?](#how-do-you-validate-json-in-php)
+ [How do you validate JSON in JavaScript?](#how-do-you-validate-json-in-javascript)
+ [How do you validate JSON in jQuery?](#how-do-you-validate-json-in-jquery)
+ [How do you get a JSON response in Ajax?](#how-do-you-get-a-json-response-in-ajax)

## What is JSON?

JSON (JavaScript Object Notation) is a simple data exchange format that is easy for both humans and computers to read and write. It is based on JavaScript. JSON is a text format that is completely independent of the implementation language, but it uses conventions familiar to programmers of C-like languages, such as C, C++, C#, Java, JavaScript, Perl, Python and many others. These properties make JSON an ideal data exchange language.

[Back to contents](#json)

## What is JSON Schema?

JSON Schema is a standard for describing data structures in the JSON format. It uses JSON syntax. Schemas described by this standard have the MIME type "application/schema+json". The standard is convenient for validating and documenting data structures consisting of numbers, strings, arrays and key-value structures.

[Back to contents](#json)

## What is a JSON object?

A JSON object is an unordered set of key/value pairs. An object begins with { (opening curly brace) and ends with } (closing curly brace). Each name is followed by : (colon), and key/value pairs are separated by , (comma).

[Back to contents](#json)

## What are the syntax rules of a JSON object (array)? Give an example of a JSON object.

There are several basic rules for creating a JSON string:

+ A JSON string contains either an array of values or an object (an associative array of name/value pairs).
+ An array is enclosed in square brackets ([ and ]) and contains a comma-separated list of values.
+ An object is enclosed in curly braces ({ and }) and contains a comma-separated list of name/value pairs.
+ A name/value pair consists of a field name in double quotes, followed by a colon (:) and the field value.

To include double quotes in a string, a backslash must be used: \". As in many programming languages, control characters and hexadecimal codes can be placed in a string by preceding them with a backslash.

Below is an example of an order placed in JSON format:

[Back to contents](#json)

## What data types are supported in JSON?

A value in an array or object can be:

+ A number (integer or floating point)
+ A string (in double quotes)
+ A boolean value (true or false)
+ Another array (enclosed in square brackets)
+ Another object (enclosed in curly braces)
+ The null value

[Back to contents](#json)

## What are the disadvantages of JSON?

The disadvantages of JSON are:

+ it is hard for a user to read and parse, it has no visual clarity.
+ there is no syntax for specifying the type of an object.
+ a lot of syntactic noise.

[Back to contents](#json)

## What is JSONP?

JSONP, or "JSON with padding", is an extension of JSON that allows making asynchronous requests in a uniform style to services located on another domain - an operation that is forbidden in typical web browsers because of the domain restriction policy.

[Back to contents](#json)

## What is the JSON file extension?

.json

[Back to contents](#json)

## What is the MIME type of JSON?

"application/json"

[Back to contents](#json)

## What is JSON used for?

The most common use of JSON is transferring data between the server and the browser, as well as storing data. JSON data is usually delivered with AJAX, which allows the browser and the server to exchange data without reloading the page.

[Back to contents](#json)

## What are the advantages of using JSON?

Comparative advantages of JSON:

+ A much smaller volume of data (saving traffic, plus a gain in site speed)
+ Less load on both the processor and the client and the server
+ Almost unlimited extensibility (because a function can be executed)
+ Its statements are easy to read and write for both humans and computers.
+ It is easy to convert into a data structure for most programming languages (numbers, strings, booleans, arrays, and so on)
+ Many programming languages have functions and libraries for reading and creating JSON structures.

[Back to contents](#json)

## Which browsers support JSON?

JSON support is included in the following browsers starting from:

+ Firefox (Mozilla) 3.5+
+ Internet Explorer 8+
+ Chrome
+ Opera 10+
+ Safari 4+

[Back to contents](#json)

## Which function is used to convert JSON text into an object?

The "eval()" function is used to convert JSON text into an object.

[Back to contents](#json)

## What is a JSON parser?

The call JSON.parse(str) turns a string with data in JSON format into a JavaScript object/array/value, possibly transforming the values obtained during parsing.

[Back to contents](#json)

## What is JSON-RPC?

JSON-RPC (short for JavaScript Object Notation Remote Procedure Call) is a remote procedure call protocol that uses JSON to encode messages. It is a very simple protocol (very similar to XML-RPC) that defines only a few data types and commands. JSON-RPC supports notifications (information sent to the server that does not require a response) and multiple calls.

[Back to contents](#json)

## What is JSON-RPC-Java?

JSON-RPC-Java is an implementation of the JSON-RPC protocol in Java.

[Back to contents](#json)

## What is the role of JSON.stringify?

The JSON.stringify() method converts JavaScript objects into a string in JSON format, possibly replacing values if a replacer function is given, or including only certain properties if a replacer array is given. It is used when data must be sent over the network from JavaScript.

[Back to contents](#json)

## How do you create JSON from a PHP array?

A simple example:

[Back to contents](#json)

## How do you get a PHP array from a JSON object?

A simple example:

[Back to contents](#json)

## How do you parse JSON in jQuery?

To parse JSON in jQuery we use the $.parseJSON() method, which converts a string with JSON data into a JavaScript object.

A simple example:

[Back to contents](#json)

## Which function is used to encode JSON in PHP?

The json_encode() function is used to encode JSON in PHP. It returns the JSON-encoded string on success and false on failure.

Note:

In case of an encoding error, json_last_error() can be used to determine the exact error.

[Back to contents](#json)

## How do you parse JSON in JavaScript?

A simple example:

[Back to contents](#json)

## How do you create a JSON object in JavaScript?

A simple example:

[Back to contents](#json)

## How do you validate JSON in PHP?

A simple example:

[Back to contents](#json)

## How do you validate JSON in JavaScript?

A simple example:

[Back to contents](#json)

## How do you validate JSON in jQuery?

A simple example:

[Back to contents](#json)

## How do you get a JSON response in Ajax?

A simple example:

[Back to contents](#json)


[Interview questions](README.md)
