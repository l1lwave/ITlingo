[Interview questions](README.md)

# Serialization
+ [What is _"serialization"_?](#what-is-serialization)
+ [Describe the serialization/deserialization process using `Serializable`.](#describe-the-serializationdeserialization-process-using-serializable)
+ [How do you change the standard serialization/deserialization behavior?](#how-do-you-change-the-standard-serializationdeserialization-behavior)
+ [How do you exclude fields from serialization?](#how-do-you-exclude-fields-from-serialization)
+ [What does the `transient` keyword mean?](#what-does-the-transient-keyword-mean)
+ [What effect do the `static` and `final` field modifiers have on serializability?](#what-effect-do-the-static-and-final-field-modifiers-have-on-serializability)
+ [How do you prevent serialization?](#how-do-you-prevent-serialization)
+ [How do you create your own serialization protocol?](#how-do-you-create-your-own-serialization-protocol)
+ [What is the role of the `serialVersionUID` field in serialization?](#what-is-the-role-of-the-serialversionuid-field-in-serialization)
+ [When should the value of the `serialVersionUID` field be changed?](#when-should-the-value-of-the-serialversionuid-field-be-changed)
+ [What is the problem with serializing a Singleton?](#what-is-the-problem-with-serializing-a-singleton)
+ [What ways exist to control the values of a deserialized object?](#what-ways-exist-to-control-the-values-of-a-deserialized-object)

## What is _"serialization"_?
__Serialization__ is the process of converting a data structure into a linear sequence of bytes for further transmission or storage. Serialized objects can then be restored (deserialized).

In Java, according to the Java Object Serialization specification, there are two standard ways of serialization: standard serialization, using the interface `java.io.Serializable`, and "extended" serialization - `java.io.Externalizable`.

Serialization allows a class to be changed within certain limits. Here are the most important changes that the Java Object Serialization specification can handle automatically:

+ adding new fields to the class;
+ changing fields from static to non-static;
+ changing fields from transient to non-transient.

The reverse changes (from non-static fields to static ones, and from non-transient to transient ones) or the removal of fields require additional processing, depending on the degree of backward compatibility that is needed.

[Back to contents](#serialization)

## Describe the serialization/deserialization process using `Serializable`.
When `Serializable` is used, the serialization algorithm uses reflection (Reflection API) to perform the following:

+ writes to the stream the metadata about the class associated with the object (the class name, the `serialVersionUID` identifier, the identifiers of the class fields);
+ recursively writes to the stream the description of the superclasses up to the `java.lang.Object` class (not inclusive);
+ writes the primitive values of the fields of the serializable instance, starting with the fields of the topmost superclass;
+ recursively writes the objects that are fields of the serializable object.

Previously serialized objects are not serialized again, which allows the algorithm to work correctly with cyclic references.

To perform deserialization, memory is allocated for the object, after which its fields are filled with values from the stream. The object's constructor is not called in this process. However, during deserialization the no-argument constructor of the first non-serializable parent class will be called, and its absence will cause a deserialization error.

[Back to contents](#serialization)

## How do you change the standard serialization/deserialization behavior?
+ Implement the interface `java.io.Externalizable`, which allows the use of custom serialization logic. The way of serialization and deserialization is described in the methods `writeExternal()` and `readExternal()`. During deserialization the no-argument constructor is called, and then the `readExternal` method is called on the created object.
+ If a serializable object implements one of the following methods, the serialization mechanism will use it instead of the default method:
    + `writeObject()` - writing the object to the stream;
    + `readObject()` - reading the object from the stream;
    + `writeReplace()` - allows replacing itself with an instance of another class before writing;
    + `readResolve()` - allows replacing another object with itself after reading.

[Back to contents](#serialization)

## How do you exclude fields from serialization?
To control serialization, the `transient` keyword can be used when declaring fields, thus excluding the fields from the general serialization process.

[Back to contents](#serialization)

## What does the `transient` keyword mean?
Fields of a class marked with the `transient` modifier are not serialized.

Usually such fields store an intermediate state of the object, which is, for example, easier to compute. Another example of such a field is a reference to an object instance that does not need to be serialized or cannot be serialized.

[Back to contents](#serialization)

## What effect do the `static` and `final` field modifiers have on serializability?
In standard serialization, fields with the `static` modifier are not serialized. Accordingly, after deserialization such a field does not change its value. When using an `Externalizable` implementation, a static field can be serialized and deserialized, but this is not recommended, because it may be accompanied by hard-to-detect errors.

Fields with the `final` modifier are serialized just like ordinary ones. With one exception - they cannot be deserialized when using `Externalizable`, because `final` fields must be initialized in the constructor, and after that it is impossible to change the value of this field in `readExternal()`. Accordingly, if an object with a `final` field must be serialized, only standard serialization should be used.

[Back to contents](#serialization)

## How do you prevent serialization?
To prevent automatic serialization, you can override the `private` methods so that they throw the exception `NotSerializableException`.

```java
private void writeObject(ObjectOutputStream out) throws IOException {
    throw new NotSerializableException();
}

private void readObject(ObjectInputStream in) throws IOException {
    throw new NotSerializableException();
}
```

Any attempt to write or read this object now leads to an exception.

[Back to contents](#serialization)

## How do you create your own serialization protocol?
To create your own serialization protocol it is enough to implement the `Externalizable` interface, which contains two methods:

```java
public void writeExternal(ObjectOutput out) throws IOException;
public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException;
```

[Back to contents](#serialization)

## What is the role of the `serialVersionUID` field in serialization?
`serialVersionUID` is used to specify the version of the serialized data.

When we do not declare `serialVersionUID` explicitly in our class, the Java runtime generates it for us, but this process is sensitive to many metadata of the class, including the number of fields, the type of fields, the access modifiers of fields, the interfaces implemented by the class, and so on.

It is recommended to declare `serialVersionUID` explicitly, because when attributes of the class are added or removed, the dynamically generated value may change, and at runtime an `InvalidClassException` will be thrown.

```java
private static final long serialVersionUID = 20161013L;
```
[Back to contents](#serialization)

## When should the value of the `serialVersionUID` field be changed?
`serialVersionUID` should be changed when incompatible changes are made to the class, for example when one of its attributes is removed.

[Back to contents](#serialization)

## What is the problem with serializing a Singleton?
The problem is that after deserialization we get a different object. Thus, serialization makes it possible to create the Singleton one more time, which is unacceptable. There are two ways to avoid this:

+ explicitly forbid serialization.
+ define a method with the signature `(default/public/private/protected/) Object readResolve() throws ObjectStreamException`, whose purpose is to return a replacement object instead of the object on which it was called.

[Back to contents](#serialization)

## What ways exist to control the values of a deserialized object?
If there is a need to validate the values of a deserialized object, you can use the `ObjectInputValidation` interface by overriding the `validateObject()` method.

```java
// If the validateObject() method is called after the object is deserialized, an InvalidObjectException will be thrown when the age is outside the range 39...60.
public class Person implements java.io.Serializable,
                               java.io.ObjectInputValidation {
    ...
    @Override
    public void validateObject() throws InvalidObjectException {
        if ((age < 39) || (age > 60))
            throw new InvalidObjectException("Invalid age");
    }
}
```

There are also signing and encryption methods that make it possible to make sure the data has not been changed:

+ by describing the logic in `writeObject()` and `readObject()`.

+ by placing the object in the wrapper classes `javax.crypto.SealedObject` and/or `java.security.SignedObject`. These classes are serializable, so wrapping an object in a `SealedObject` creates a kind of "gift wrapping" around the original object. For encryption, a symmetric key must be created, which must be managed separately. Similarly, the `SignedObject` class can be used to verify data, which also requires a symmetric key managed separately.

[Back to contents](#serialization)

# Sources
+ [IBM developerWorks](https://www.ibm.com/developerworks/ru/library/j-5things1/)
+ [Java-online.ru](http://java-online.ru/blog-serialization.xhtml)
+ [Learn the secrets of the Java Serialization API](http://ccfit.nsu.ru/~deviv/courses/oop/java_ser_rus.html)
+ [JavaRush](http://bit.ly/1xwRA2D)
+ [Notes of a sober practitioner](http://www.skipy.ru/technics/serialization.html)

[Interview questions](README.md)
