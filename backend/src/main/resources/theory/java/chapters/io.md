[Interview questions](README.md)

# Java Input/Output Streams
+ [What is the difference between IO and NIO?](#what-is-the-difference-between-io-and-nio)
+ [What NIO features do you know?](#what-nio-features-do-you-know)
+ [What are _"channels"_?](#what-are-channels)
+ [What kinds of input/output streams exist?](#what-kinds-of-inputoutput-streams-exist)
+ [Name the main classes of input/output streams.](#name-the-main-classes-of-inputoutput-streams)
+ [In which packages are the input/output stream classes located?](#in-which-packages-are-the-inputoutput-stream-classes-located)
+ [What subclasses of the `InputStream` class do you know, and what are they for?](#what-subclasses-of-the-inputstream-class-do-you-know-and-what-are-they-for)
+ [What is `PushbackInputStream` used for?](#what-is-pushbackinputstream-used-for)
+ [What is `SequenceInputStream` used for?](#what-is-sequenceinputstream-used-for)
+ [Which class allows reading data from a byte input stream in the format of primitive data types?](#which-class-allows-reading-data-from-a-byte-input-stream-in-the-format-of-primitive-data-types)
+ [What subclasses of the `OutputStream` class do you know, and what are they for?](#what-subclasses-of-the-outputstream-class-do-you-know-and-what-are-they-for)
+ [What subclasses of the `Reader` class do you know, and what are they for?](#what-subclasses-of-the-reader-class-do-you-know-and-what-are-they-for)
+ [What subclasses of the `Writer` class do you know, and what are they for?](#what-subclasses-of-the-writer-class-do-you-know-and-what-are-they-for)
+ [What is the difference between the `PrintWriter` class and `PrintStream`?](#what-is-the-difference-between-the-printwriter-class-and-printstream)
+ [How do `InputStream`, `OutputStream`, `Reader` and `Writer` differ, and what do they have in common?](#how-do-inputstream-outputstream-reader-and-writer-differ-and-what-do-they-have-in-common)
+ [Which classes allow converting byte streams into character streams and back?](#which-classes-allow-converting-byte-streams-into-character-streams-and-back)
+ [Which classes allow speeding up reading/writing by using a buffer?](#which-classes-allow-speeding-up-readingwriting-by-using-a-buffer)
+ [Which class is intended for working with file system elements?](#which-class-is-intended-for-working-with-file-system-elements)
+ [What methods of the `File` class do you know?](#what-methods-of-the-file-class-do-you-know)
+ [What do you know about the `FileFilter` interface?](#what-do-you-know-about-the-filefilter-interface)
+ [How do you select all elements of a certain directory by a criterion (for example, with a certain extension)?](#how-do-you-select-all-elements-of-a-certain-directory-by-a-criterion-for-example-with-a-certain-extension)
+ [What do you know about `RandomAccessFile`?](#what-do-you-know-about-randomaccessfile)
+ [What access modes does `RandomAccessFile` have?](#what-access-modes-does-randomaccessfile-have)
+ [Which classes support reading and writing streams in compressed format?](#which-classes-support-reading-and-writing-streams-in-compressed-format)
+ [Is it possible to redirect the standard input/output streams?](#is-it-possible-to-redirect-the-standard-inputoutput-streams)
+ [Which character is the separator when specifying a path in the file system?](#which-character-is-the-separator-when-specifying-a-path-in-the-file-system)
+ [What are an _"absolute path"_ and a _"relative path"_?](#what-are-an-absolute-path-and-a-relative-path)
+ [What is a _"symbolic link"_?](#what-is-a-symbolic-link)

[Back to contents](#java-inputoutput-streams)

## What is the difference between IO and NIO?
+ Java IO (input-output) is stream-oriented, while Java NIO (new/non-blocking io) is buffer-oriented. Stream-oriented input/output means reading from or writing to a stream one or several bytes at a time, in sequence. This data is not cached anywhere. Thus, it is impossible to move freely forward or backward through the data stream. In Java NIO the data is first read into a buffer, which gives more flexibility in processing the data.
+ The input/output streams in Java IO are blocking. This means that when the `read()` or `write()` method of any class from the package `java.io.*` is called in a thread, the thread is blocked until the data has been read or written. The thread cannot do anything else at that moment. The non-blocking mode of Java NIO allows requesting data to be read from a channel and getting only what is available at the moment, or nothing at all if there is no available data yet. Instead of staying blocked until data becomes available for reading, the thread can do something else. The same is true for non-blocking output. A thread can request that some data be written to a channel, without waiting until it has been completely written.
+ Java NIO has selectors, which allow one thread to monitor several input channels. That is, it is possible to register several channels with a selector and then use one thread to serve the channels that have data available for processing, or to select the channels that are ready for writing.

[Back to contents](#java-inputoutput-streams)

## What NIO features do you know?
+ __Channels and selectors__: NIO supports various types of channels. A channel is an abstraction of lower-level file system objects (for example, memory-mapped files and file locks), which allows data to be transferred at a higher speed. Channels are non-blocking, and therefore Java also provides such tools as the selector, which allows choosing a ready channel for data transfer, and the socket, which is a blocking tool.
+ __Buffers__: buffering is available for all wrapper classes of primitives (except Boolean). The abstract class Buffer appeared, which provides operations such as clear, flip, mark, etc. Its subclasses provide methods for getting and setting data.
+ __Encodings__: encoders and decoders appeared for mapping bytes and Unicode characters.

[Back to contents](#java-inputoutput-streams)

## What are _"channels"_?
Channels are logical (not physical) portals, abstractions of lower-level file system objects (for example, memory-mapped files and file locks), through which the input/output of data is carried out, while buffers are the sources or receivers of this transferred data. When output is organized, the data to be sent is placed into a buffer, which is then passed to the channel. On input, the data from the channel is placed into a buffer provided in advance.

Channels resemble pipelines through which data is efficiently transported between byte buffers and the entities on the other side of the channels. Channels are gateways that give access to the operating system's input/output services with minimal overhead, while buffers are the internal endpoints of these gateways, used for sending and receiving data.

[Back to contents](#java-inputoutput-streams)

## What kinds of input/output streams exist?
## Name the main classes of input/output streams.
Two kinds of input/output streams are distinguished:

+ __byte streams__ - `java.io.InputStream`, `java.io.OutputStream`;
+ __character streams__ - `java.io.Reader`, `java.io.Writer`.

[Back to contents](#java-inputoutput-streams)

## In which packages are the input/output stream classes located?
`java.io`, `java.nio`. To work with streams of compressed data, the classes from the package `java.util.zip` are used.

[Back to contents](#java-inputoutput-streams)

## What subclasses of the `InputStream` class do you know, and what are they for?
+ `InputStream` - an abstract class describing an input stream;
+ `BufferedInputStream` - a buffered input stream;
+ `ByteArrayInputStream` allows using an in-memory buffer (a byte array) as a data source for an input stream;
+ `DataInputStream` - an input stream for byte data, including methods for reading standard Java data types;
+ `FileInputStream` - an input stream for reading information from a file;
+ `FilterInputStream` - an abstract class providing an interface for wrapper classes that add useful properties to existing streams;
+ `ObjectInputStream` - an input stream for objects;
+ `StringBufferInputStream` turns a string (`String`) into an `InputStream` data stream;
+ `PipedInputStream` implements the concept of an input pipe;
+ `PushbackInputStream` - a kind of buffering that makes it possible to read a byte and then return it to the stream; it allows you to "look into" the input stream and see what will come next, without extracting the information.
+ `SequenceInputStream` is used to merge two or more `InputStream` streams into a single one.

[Back to contents](#java-inputoutput-streams)

## What is `PushbackInputStream` used for?
A kind of buffering that makes it possible to read a byte and then return it to the stream. The class `PushbackInputStream` provides a mechanism to "look into" the input stream and see what will come next, without extracting the information.

The class has an additional method, unread().

[Back to contents](#java-inputoutput-streams)

## What is `SequenceInputStream` used for?
The class `SequenceInputStream` allows concatenating several instances of the class `InputStream` together. The constructor accepts as an argument either a pair of `InputStream` objects or an `Enumeration` interface.

While working, the class reads from the first `InputStream` object to its end, and then switches to the second. When the interface is used, the work continues through all the `InputStream` objects. Upon reaching the end, the associated stream is closed. Closing the stream created by the `SequenceInputStream` object leads to the closing of all open streams.

[Back to contents](#java-inputoutput-streams)

## Which class allows reading data from a byte input stream in the format of primitive data types?
The class `DataInputStream` represents an input stream and is intended for reading data of primitive types, such as `int`, `double`, etc. Each primitive type has its own method for reading:

+ `boolean readBoolean()`: reads a boolean one-byte value from the stream
+ `byte readByte()`: reads 1 byte from the stream
+ `char readChar()`: reads a `char` value from the stream
+ `double readDouble()`: reads an 8-byte `double` value from the stream
+ `float readFloat()`: reads a 4-byte `float` value from the stream
+ `int readInt()`: reads an integer `int` value from the stream
+ `long readLong()`: reads a `long` value from the stream
+ `short readShort()`: reads a `short` value
+ `String readUTF()`: reads a string in UTF-8 encoding from the stream

[Back to contents](#java-inputoutput-streams)

## What subclasses of the `OutputStream` class do you know, and what are they for?
+ `OutputStream` - an abstract class defining stream-based byte output;
+ `BufferedOutputStream` - a buffered output stream;
+ `ByteArrayOutputStream` - all data sent to this stream is placed in a preallocated buffer;
+ `DataOutputStream` - an output stream of bytes, including methods for writing standard Java data types;
+ `FileOutputStream` - writing data to a file on a physical medium;
+ `FilterOutputStream` - an abstract class providing an interface for wrapper classes that add useful properties to existing streams;
+ `PrintStream` - an output stream including the methods `print()` and `println()`;
+ `ObjectOutputStream` - an output stream for writing objects;
+ `PipedOutputStream` implements the concept of an output pipe.

[Back to contents](#java-inputoutput-streams)

## What subclasses of the `Reader` class do you know, and what are they for?
+ `Reader` - an abstract class describing character input;
+ `BufferedReader` - a buffered input character stream;
+ `CharArrayReader` - an input stream that reads from a character array;
+ `FileReader` - an input stream that reads a file;
+ `FilterReader` - an abstract class providing an interface for wrapper classes;
+ `InputStreamReader` - an input stream that translates bytes into characters;
+ `LineNumberReader` - an input stream that counts lines;
+ `PipedReader` - an input pipe;
+ `PushbackReader` - an input stream that allows characters to be returned to the stream;
+ `StringReader` - an input stream that reads from a string.

[Back to contents](#java-inputoutput-streams)

## What subclasses of the `Writer` class do you know, and what are they for?
+ `Writer` - an abstract class describing character output;
+ `BufferedWriter` - a buffered output character stream;
+ `CharArrayWriter` - an output stream that writes to a character array;
+ `FileWriter` - an output stream that writes to a file;
+ `FilterWriter` - an abstract class providing an interface for wrapper classes;
+ `OutputStreamWriter` - an output stream that translates characters into bytes;
+ `PipedWriter` - an output pipe;
+ `PrintWriter` - an output character stream including the methods `print()` and `println()`;
+ `StringWriter` - an output stream that writes to a string;

[Back to contents](#java-inputoutput-streams)

## What is the difference between the `PrintWriter` class and `PrintStream`?
First of all, the class `PrintWriter` uses an improved way of working with Unicode characters and a different output buffering mechanism: in the class PrintStream the output buffer was flushed every time the method `print()` or `println()` was called, while when using the class `PrintWriter` it is possible to refuse the automatic flushing of buffers and perform it explicitly with the method `flush()`.

Besides, the methods of the class `PrintWriter` never throw exceptions. To check for errors, the method `checkError()` must be called explicitly.

[Back to contents](#java-inputoutput-streams)

## How do `InputStream`, `OutputStream`, `Reader` and `Writer` differ, and what do they have in common?
+ `InputStream` and its subclasses - a set for obtaining byte data from various sources;
+ `OutputStream` and its subclasses - a set of classes defining stream-based byte output;
+ `Reader` and its subclasses define stream-based input of Unicode characters;
+ `Writer` and its subclasses define stream-based output of Unicode characters.

[Back to contents](#java-inputoutput-streams)

## Which classes allow converting byte streams into character streams and back?
+ `OutputStreamWriter` - a "bridge" between the class `OutputStream` and the class `Writer`. Characters written to the stream are converted into bytes.
+ `InputStreamReader` - the counterpart for reading. Using the methods of the class `Reader`, bytes are read from the `InputStream` and then converted into characters.

[Back to contents](#java-inputoutput-streams)

## Which classes allow speeding up reading/writing by using a buffer?
+ `BufferedInputStream(InputStream in)` / `BufferedInputStream(InputStream in, int size)`,
+ `BufferedOutputStream(OutputStream out)` / `BufferedOutputStream(OutputStream out, int size)`,
+ `BufferedReader(Reader r)` / `BufferedReader(Reader in, int sz)`,
+ `BufferedWriter(Writer out)` / `BufferedWriter(Writer out, int sz)`

[Back to contents](#java-inputoutput-streams)

## Which class is intended for working with file system elements?
`File` works directly with files and directories. This class allows creating new elements and obtaining information about existing ones: size, access rights, creation date and time, path to the parent directory.

[Back to contents](#java-inputoutput-streams)

## What methods of the `File` class do you know?
The most commonly used methods of the class `File`:

+ `boolean createNewFile()`: attempts to create a new file;
+ `boolean delete()`: attempts to delete a directory or a file;
+ `boolean mkdir()`: attempts to create a new directory;
+ `boolean renameTo(File dest)`: attempts to rename a file or a directory;
+ `boolean exists()`: checks whether a file or a directory exists;
+ `String getAbsolutePath()`: returns the absolute path for the path passed to the object's constructor;
+ `String getName()`: returns the short name of the file or directory;
+ `String getParent()`: returns the name of the parent directory;
+ `boolean isDirectory()`: returns `true` if a directory is located at the specified path;
+ `boolean isFile()`: returns `true` if a file is located at the specified path;
+ `boolean isHidden()`: returns `true` if the directory or file is hidden;
+ `long length()`: returns the size of the file in bytes;
+ `long lastModified()`: returns the time of the last modification of the file or directory;
+ `String[] list()`: returns an array of the files and subdirectories located in a certain directory;
+ `File[] listFiles()`: returns an array of the files and subdirectories located in a certain directory.

[Back to contents](#java-inputoutput-streams)

## What do you know about the `FileFilter` interface?
The `FileFilter` interface is used to check whether a `File` object meets some condition. This interface contains a single method, `boolean accept(File pathName)`. This method must be overridden and implemented. For example:

```java
public boolean accept(final File file) {
    return file.isExists() && file.isDirectory();
}
```

[Back to contents](#java-inputoutput-streams)

## How do you select all elements of a certain directory by a criterion (for example, with a certain extension)?
The method `File.listFiles()` returns an array of `File` objects contained in the directory. The method can take as a parameter an object of a class implementing `FileFilter`. This allows including in the list only those elements for which the method `accept` returns `true` (the criterion can be the length of the file name or its extension).

[Back to contents](#java-inputoutput-streams)

## What do you know about `RandomAccessFile`?
The class `java.io.RandomAccessFile` provides reading and writing of data at an arbitrary place in a file. It is not part of the `InputStream` or `OutputStream` hierarchy. It is a completely separate class with its own (mostly _native_) methods. The explanation for this may be that `RandomAccessFile` behaves quite differently from the other input/output classes, since it allows moving forward and backward within the file.

`RandomAccessFile` has specific methods such as:

+ `getFilePointer()` to determine the current position in the file;
+ `seek()` to move to a new position in the file;
+ `length()` to find out the size of the file;
+ `setLength()` to set the size of the file;
+ `skipBytes()` to try to skip a certain number of bytes;
+ `getChannel()` to work with the unique file channel associated with the given file;
+ methods for performing ordinary and formatted input from the file (`read()`, `readInt()`, `readLine()`, `readUTF()`, etc.);
+ methods for ordinary or formatted writing to the file with direct access (`write()`, `writeBoolean()`, `writeByte()`, etc.).

It should also be noted that the constructors of `RandomAccessFile` require a second argument specifying the required access mode to the file - read-only (`"r"`), read and write (`"rw"`), or one of their variants.

[Back to contents](#java-inputoutput-streams)

## What access modes does `RandomAccessFile` have?
+ `"r"` opens the file for reading only. Calling any method that writes data will throw an `IOException`.
+ `"rw"` opens the file for reading and writing. If the file has not been created yet, an attempt is made to create it.
+ `"rws"` opens the file for reading and writing, like `"rw"`, but requires the system to synchronously write every change of the file contents or metadata to the physical storage.
+ `"rwd"` opens the file for reading and writing, like `"rws"`, but requires the system to synchronously write changes to the physical storage only for changes to the file contents. If the metadata changes, synchronous writing is not required.

[Back to contents](#java-inputoutput-streams)

## Which classes support reading and writing streams in compressed format?
+ `DeflaterOutputStream` - data compression in the deflate format.
+ `Deflater` - data compression in the ZLIB format.
+ `ZipOutputStream` - a descendant of `DeflaterOutputStream` for compressing data in the Zip format.
+ `GZIPOutputStream` - a descendant of `DeflaterOutputStream` for compressing data in the GZIP format.
+ `InflaterInputStream` - data decompression in the deflate format.
+ `Inflater` - data decompression in the ZLIB format.
+ `ZipInputStream` - a descendant of `InflaterInputStream` for decompressing data in the Zip format.
+ `GZIPInputStream` - a descendant of `InflaterInputStream` for decompressing data in the GZIP format.

[Back to contents](#java-inputoutput-streams)

## Is it possible to redirect the standard input/output streams?
The class `System` allows you to redirect the standard input, output and error output streams with a simple call of a static method:

+ `setIn(InputStream)` - for input;
+ `setOut(PrintStream)` - for output;
+ `setErr(PrintStream)` - for error output.

[Back to contents](#java-inputoutput-streams)

## Which character is the separator when specifying a path in the file system?
The separator character differs between operating systems. For Windows it is `\`, for Linux - `/`.

In Java, the separator for the current operating system can be obtained by accessing the static field `File.separator`.

[Back to contents](#java-inputoutput-streams)

## What are an _"absolute path"_ and a _"relative path"_?
__An absolute (full) path__ is a path that points to the same place in the file system, regardless of the current working directory or other circumstances. A full path always starts from the root directory.

__A relative path__ is a path relative to the current working directory of the user or the active application.

[Back to contents](#java-inputoutput-streams)

## What is a _"symbolic link"_?
__A symbolic link__ (also "symlink", Symbolic link) is a special file in the file system which, instead of user data, contains the path to the file that must be opened when an attempt is made to access this link (file). The target of a link can be any object: for example, another link, a file, a directory, or even a non-existent file (in the latter case, an attempt to open it should produce a message that the file is missing).

Symbolic links are used to organize the structure of files on a computer more conveniently, since they:

+ allow one file or directory to have several names and different attributes;
+ are free from some restrictions inherent in hard links (the latter work only within one file system (one partition) and cannot refer to directories).

[Back to contents](#java-inputoutput-streams)

# Sources
+ [Quizful](http://www.quizful.net/post/java-nio-tutorial)
+ [Habrahabr](https://habrahabr.ru/post/235585/)
+ [Learn programming while playing](http://developer.alexanderklimov.ru/android/java/io.php)
+ [Metanit](http://metanit.com/java/tutorial/6.1.php)
+ [javastudy.ru](http://javastudy.ru/interview/input-output/)
+ [Bruce Eckel "Thinking in Java"](http://iais.kemsu.ru/odocs/java/Chapter11.html)

[Interview questions](README.md)
