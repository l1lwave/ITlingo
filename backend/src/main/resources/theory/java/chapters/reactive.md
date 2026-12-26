[Interview questions](README.md)

# Reactive Programming
* [What is reactive programming and how is it different from procedural programming?](#what-is-reactive-programming-and-how-is-it-different-from-procedural-programming)
* [Explain the concept of data streams in reactive programming](#explain-the-concept-of-data-streams-in-reactive-programming)
* [What is the Observer pattern and how does it underlie reactive programming?](#what-is-the-observer-pattern-and-how-does-it-underlie-reactive-programming)
* [Describe the role of Observable and Observer in reactive programming](#describe-the-role-of-observable-and-observer-in-reactive-programming)
* [What is backpressure in the context of reactive programming?](#what-is-backpressure-in-the-context-of-reactive-programming)
* [Explain the difference between Hot and Cold Observable](#explain-the-difference-between-hot-and-cold-observable)
* [What is the role of Subscription in reactive programming?](#what-is-the-role-of-subscription-in-reactive-programming)
* [How do you unsubscribe from a stream to prevent memory leaks?](#how-do-you-unsubscribe-from-a-stream-to-prevent-memory-leaks)
* [What operators exist in Project Reactor and what are they used for?](#what-operators-exist-in-project-reactor-and-what-are-they-used-for)

## What is reactive programming and how is it different from procedural programming?

### Basic principles

**Procedural programming** is an approach in which a program consists of a sequence of instructions executed one after another.
Procedural programming focuses on defining functions and procedures that perform certain tasks.
This approach is well suited to solving tasks that require a clear algorithm of actions.

**Reactive programming**, on the other hand, focuses on processing data streams and events.
In reactive programming, a program reacts to changes in data or to events that occur in real time.
Reactive programming makes it possible to create more flexible and efficient systems that can adapt to changes
in data and events without the need for explicit management of asynchronous tasks.

Procedural programming represents data as a single value stored in a variable.
Reactive programming represents a continuous stream of data to which several observers can subscribe.

[Back to contents](#reactive-programming)

## Explain the concept of data streams in reactive programming

The concept of data streams in reactive programming consists of representing data as a continuously changing flow,
which is automatically propagated through the system. This differs from traditional imperative programming, where data
is usually processed as individual elements and changes must be explicitly initiated by the code.

In reactive programming, data is represented as a stream of events, each of which may contain a new value or a change of state.
The system automatically reacts to these changes, updating its state accordingly. This makes it possible to create
applications that efficiently process large volumes of data and quickly respond to changes occurring in real time.

An example is a data management system that automatically updates the user interface when the data in the database changes.
In such a case, the user interface will be updated automatically every time the data changes,
without the need for an explicit request for an update from the user.

Reactive programming is based on the Observer pattern.

### Key components
* **Observable** represents a data source. When its state changes (or when new data is created), the changes are passed to the observers
* **Observer** subscribes to an Observable and receives notifications about any changes of state or new data
* **Subscription** establishes the relationship between the observable and the observer. A subscription can be "one to one" or "one to many"
* **Operators** are often called transformation functions; they make it possible to change or adapt the data from the observable before it reaches the observer
* **Schedulers** help manage the timing and order of execution of operations in scenarios such as background work and user interface updates
* **Subjects** combine the roles of an observable and an observer. They can be both sources of data and consumers of data

### Data transfer process
* **Emission** - data is created in the observable and sent to its observers
* **Filtering** - operators can inspect incoming data, forwarding only those that match certain criteria
* **Transformation** - data is changed, for example by mapping it before passing it to the observer
* **Notification** - informing the observers when new data arrives

### Main characteristics of streams
* **Continuous** - the data stream is maintained, which makes real-time interaction possible
* **Asynchronous** - it is not guaranteed that events will occur in a certain order, which makes non-blocking operations possible
* **One-directional** - data is passed from the Observable to its subscribers, providing a one-way flow

### Types of streams by the number of subscribers
* **Unicast Streams** - each observer has an exclusive connection to the observable source
* **Broadcast Streams** - allow several observers to subscribe to one observable. Each observer
receives the full set of data, which can be problematic if data confidentiality is at stake

### Types of streams by behavior
* **Hot Observable** - these sequences transmit data regardless of the presence of observers.
If a new observer subscribes, it starts receiving data from the point of subscription
* **Cold Observable** - here data transmission starts only after the subscription. Any new observer will receive the data from the very beginning

### Backpressure
This mechanism regulates the speed at which data is published into the stream. It is necessary to deal with potential overflows or bottlenecks
caused by differences in data processing speeds.

For example, in RxJava the interfaces `Observable` and `Flowable` differ in that the latter includes support for backpressure.
With `Flowable` you can use a configurable backpressure strategy to control the rate at which the Observable publishes relative to the rate at which the Subscriber consumes.

### Practical application
Whether it is processing asynchronous API calls or managing user input, data streams provide a reliable
and flexible foundation for many everyday programming tasks.

A number of operators, such as `map`, `filter`, `debounce` and `throttle`, can be used to transform data
and manipulate it according to specific requirements.

The wide adoption of reactive libraries, such as RxJava for Android or RxJS for the Web, emphasizes the usefulness of data streams in modern software development.

[Back to contents](#reactive-programming)

## What is the Observer pattern and how does it underlie reactive programming?

The Observer pattern, also known as Publish/Subscribe or Event Listener, is a behavioral design pattern
that allows objects to watch for changes in other objects and react to them. It is one of the most popular and
useful patterns, which simplifies code and increases its flexibility. The basic idea of reactive programming is that
the system should react to changes in external data sources or events. The Observer pattern is ideally suited for
implementing this concept, because it allows objects to automatically receive notifications about changes in other objects
and to update their state accordingly.

An example of using the Observer pattern in web development may include a notification system for users. When a new
article is added to the site, all subscribers must be notified about it. In this case, the Subject class will be responsible
for managing the subscribers and notifying them about changes, while the Observer class will be a simple observer
that displays a message about the new article when it receives a notification. This way **loose coupling** is ensured.

Applying the Observer pattern in web development can be useful for handling user interface events,
implementing a notification system for users, and tracking and reacting to changes in the state of the application.
However, it is important to remember that excessive use of the pattern can make the code more complicated and harder to debug.

### Key components
* **Subject** - a source of data or events. Observers subscribe to the Subject to receive notifications about changes
* **Observer** - the observer receives notifications when the state of the Subject changes

In a reactive configuration the Subject is responsible for publishing changes, and the Observers subscribe to these changes.
This removes the explicit access to the data sources and emphasizes the **data stream model**.

### Example code of the Observer pattern

```java
import java.util.ArrayList;
import java.util.List;

interface Observer {
    void update();
}

class Subject {
    private List<Observer> observers = new ArrayList<>();
    private int state;

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
        notifyAllObservers();
    }

    public void attach(Observer observer) {
        observers.add(observer);
    }

    public void notifyAllObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }
}

class ConcreteObserver implements Observer {
    private String name;
    private Subject subject;

    public ConcreteObserver(String name, Subject subject) {
        this.name = name;
        this.subject = subject;
    }

    @Override
    public void update() {
        System.out.println("Observer " + name + " updated. New state: " + subject.getState());
    }
}

public class Main {
    public static void main(String[] args) {
        Subject subject = new Subject();
        ConcreteObserver observer1 = new ConcreteObserver("One", subject);
        ConcreteObserver observer2 = new ConcreteObserver("Two", subject);

        subject.attach(observer1);
        subject.attach(observer2);

        subject.setState(5);
    }
}
```
In this example the Subject keeps a list of subscribed Observers and notifies them when its state changes.

[Back to contents](#reactive-programming)

## Describe the role of Observable and Observer in reactive programming

**Observers** are the consumers of data, while **observables** are the source or the producer of data.

### Key concepts
* **Observable** - passes data or signals, which can be of any type, including custom events
* **Observer** - receives a notification when the Observable sends data
* **Subscription** - the link between the observable and the observer
* **Operators** - make it possible to transform, filter, combine or process the data stream published by the observable before it reaches the observer

### Code example: Observable and Observer

### Java 9

**Define a Subscriber**

```java
import java.util.concurrent.Flow;

public class SimpleSubscriber implements Flow.Subscriber<String> {
    private Flow.Subscription subscription;

    @Override
    public void onSubscribe(Flow.Subscription subscription) {
        this.subscription = subscription;
        subscription.request(1); // Request the first item
    }

    @Override
    public void onNext(String item) {
        System.out.println("Received: " + item);
        subscription.request(1); // Request the next item
    }

    @Override
    public void onError(Throwable throwable) {
        System.err.println("Error: " + throwable.getMessage());
    }

    @Override
    public void onComplete() {
        System.out.println("All items received");
    }
}
```

**Define a Publisher**

```java
import java.util.concurrent.Flow;
import java.util.concurrent.SubmissionPublisher;
import java.util.concurrent.TimeUnit;

public class SimplePublisher {

    public static void main(String[] args) throws InterruptedException {
        // Create the publisher
        SubmissionPublisher<String> publisher = new SubmissionPublisher<>();

        // Create the subscriber
        SimpleSubscriber subscriber = new SimpleSubscriber();

        // Register the subscriber with the publisher
        publisher.subscribe(subscriber);

        // Publish the items
        System.out.println("Publishing data items...");
        String[] items = {"item1", "item2", "item3"};
        for (String item : items) {
            publisher.submit(item);
            TimeUnit.SECONDS.sleep(1);
        }

        // Close the publisher
        publisher.close();

        // Wait some time so that the subscriber processes all the items
        TimeUnit.SECONDS.sleep(3);
    }
}
```

### Project Reactor

```java
import reactor.core.publisher.Flux;

public class ReactorExample {

    public static void main(String[] args) {
        // Create a Flux to publish data
        Flux<String> flux = Flux.just("Hello", "World", "From", "Reactor");

        // Subscribe to the Flux and print each item
        flux.subscribe(
            item -> System.out.println("Received: " + item),
            error -> System.err.println("Error: " + error),
            () -> System.out.println("All items received")
        );
    }
}
```

[Back to contents](#reactive-programming)

## What is backpressure in the context of reactive programming?

**Backpressure** is a concept in reactive programming that deals with the situation when the producer (or publisher)
generates data faster than the consumer (or subscriber) can process it. Managing backpressure allows the system
to remain responsive and not become overloaded.

### Key concepts of backpressure

* **Producer (Publisher)** - the component that produces data
* **Consumer (Subscriber)** - the component that consumes data
* **Flow Control** - a mechanism that ensures the producer does not overwhelm the consumer with too much data

### Why is backpressure important?

In a reactive system, if the consumer cannot keep up with the speed at which the producer produces data, this can lead to the following problems:
* **Memory Overflow** - unprocessed items can accumulate in memory, leading to out-of-memory errors
* **Latency Increase** - the system may stop responding as the queue of unprocessed items grows
* **Resource Exhaustion** - system resources (CPU, memory) can be exhausted, leading to degraded performance or failures

### Backpressure management strategies in Project Reactor

* **Buffering** - incoming items are stored in a buffer until the consumer can process them
  * **onBackpressureBuffer(100)**

```java
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

public class BackpressureExample {

    public static void main(String[] args) {
        Flux<Integer> flux = Flux.range(1, 1000)
                .onBackpressureBuffer(100); // Set the backpressure strategy
        
        flux.publishOn(Schedulers.boundedElastic())
            .subscribe(
                item -> {
                    try {
                        Thread.sleep(10); // Simulate a slow consumer
                        System.out.println("Received: " + item);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                },
                error -> System.err.println("Error: " + error),
                () -> System.out.println("All items received")
            );
    }
}
```

* **Dropping** - drops the items if the consumer cannot process them
  * **onBackpressureDrop()**
* **Latest** - keeps only the latest items, removing the previous ones
  * **onBackpressureLatest()**
* **Error** - signals an error when the backpressure cannot be handled
  * **onBackpressureError()**
* **Controlling the request rate** - explicitly controls the rate at which the consumer requests items from the producer
  * **request(n)** - a method in the Subscriber implementation for controlling the flow

```java
import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.Flux;

public class ControlledRequestExample {

    public static void main(String[] args) {
        Flux<Integer> flux = Flux.range(1, 1000);

        flux.subscribe(new BaseSubscriber<Integer>() {
            @Override
            protected void hookOnSubscribe(Subscription subscription) {
                request(1); // Request one item upon subscription
            }

            @Override
            protected void hookOnNext(Integer value) {
                try {
                    Thread.sleep(10); // Emulate a slow process
                    System.out.println("Received: " + value);
                    request(1); // Request the next item after processing the current one
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void hookOnComplete() {
                System.out.println("All items received");
            }

            @Override
            protected void hookOnError(Throwable throwable) {
                System.err.println("Error: " + throwable.getMessage());
            }
        });
    }
}
```

[Back to contents](#reactive-programming)

## Explain the difference between Hot and Cold Observable

In reactive programming, the terms hot and cold observable (or publishers in the context of Project Reactor) describe how they
create data streams and process them. The main difference between them is how they handle subscriptions
and when they start emitting elements.

### Cold Observables

They start emitting elements only when a subscriber subscribes to them. Each subscriber receives the whole sequence
of elements from the very beginning. This means that each time a new subscriber subscribes, the Observable replays the entire sequence of elements.

#### Characteristics

* **Lazy Evaluation** - data is not produced until there is at least one subscriber
* **Multiple Subscriptions** - each subscriber receives the complete sequence of elements, independently of the other subscribers
* **Reproducibility** - each subscriber sees the same sequence of elements from the beginning, which makes the stream reproducible

#### Example

```java
import reactor.core.publisher.Flux;

public class ColdObservableExample {

  public static void main(String[] args) {
    Flux<String> coldFlux = Flux.just("A", "B", "C", "D")
            .doOnSubscribe(subscription -> System.out.println("Subscribed to Cold Observable"));

    // First subscription
    coldFlux.subscribe(item -> System.out.println("Subscriber 1: " + item));

    // Second subscription
    coldFlux.subscribe(item -> System.out.println("Subscriber 2: " + item));
  }
}
```

### Hot Observables

They start emitting elements regardless of whether there are subscribers. Subscribers receive only the elements that were sent
after their subscription. This means that if a subscriber subscribes late, it will miss the elements that were sent before the subscription.

#### Characteristics

* **Eager Evaluation** - the elements are published right after creation, even if there are no subscribers
* **Shared Data Stream** - all subscribers use the same data source and receive the elements sent after their subscription
* **Non-Reproducibility** - subscribers may see different parts of the sequence depending on when they subscribed

#### Example

```java
import reactor.core.publisher.Flux;
import reactor.core.publisher.ConnectableFlux;

import java.time.Duration;

public class HotObservableExample {

    public static void main(String[] args) throws InterruptedException {
        ConnectableFlux<String> hotFlux = Flux.just("A", "B", "C", "D")
                                              .delayElements(Duration.ofMillis(500))
                                              .publish();

        // Start publishing the elements
        hotFlux.connect();

        // First subscription (starts receiving data immediately)
        hotFlux.subscribe(item -> System.out.println("Subscriber 1: " + item));
        Thread.sleep(750); // Wait for the elements to be sent

        // Second subscription (misses the first element)
        hotFlux.subscribe(item -> System.out.println("Subscriber 2: " + item));

        // Keep the main thread running to see the output
        Thread.sleep(2000);
    }
}

```

### Key differences

| Criterion      | Hot Observables                                        | Cold Observables                                                                          |
|----------------|--------------------------------------------------------|-------------------------------------------------------------------------------------------|
| Data sharing   | One stream for all subscribers                         | Each subscriber has its own independent stream                                            | 
| Subscription time | Receives data depending on the time of subscription | Receives all the data, even if it subscribes later                                        |
| Life cycle     | Works independently of subscriptions                   | Starts generating data only when there is a subscription                                  |
| Asynchrony     | Can generate and transmit data without subscribers     | Data transmission starts after subscription, which often leads to synchronous transmission |

### Practical application

Cold Observables are useful for:
* Data that must be replayed for each subscriber, such as reading from a file, making an HTTP request, or
generating a new random sequence.
* Scenarios in which the sequence of elements must be consistent and reproducible for each subscriber.

Hot Observables are useful for:
* Data that is generated continuously and must be shared among several subscribers, such as mouse events, stock price updates or sensor data.
* Scenarios in which subscribers should receive only current and future events, not past ones.

[Back to contents](#reactive-programming)

## What is the role of Subscription in reactive programming?

A subscription abstracts away how the data is obtained or generated.

### Main functions
`Subscription` usually offers two main methods:
* **Request** - informs the data source how many elements the consumer is ready to receive
* **Cancel** - stops the data stream, releasing any resources such as file handles or network connections

### General concept
`Subscription` is an interface that acts as a contract between the data source and the data consumer. It provides
data transfer with regard to flow control, backpressure and resources.

### Backpressure management
The implementations of the `Publisher` interface in reactive streams evaluate the readiness of the subscriber to process incoming data
taking into account the current state of the data stream. This mechanism, known as backpressure, aims to prevent overload
by signaling the data source to adapt the rate of data transfer accordingly.

The `request` method of the `Subscription` interface is the main channel through which the subscriber informs the data source
about its current ability to accept data, thereby regulating backpressure.

### Resource management
Certain data sources, such as files, I/O streams or databases, may require certain
resources. The `Subscription` interface provides the means to release these resources when the data transfer is no longer needed.

After the `cancel` method is called, the data source can take appropriate actions, such as closing a file or
stopping network communication.

[Back to contents](#reactive-programming)

## How do you unsubscribe from a stream to prevent memory leaks?

* Use `Disposable`: get a Disposable from the subscription and call the `dispose` method to cancel it
* Use `BaseSubscriber`: extend the BaseSubscriber class and then call the `dispose` method
* Use operators when creating the stream:
  * `take`: automatically cancels the subscription after receiving a certain number of elements
  * `timeout`: automatically cancels the subscription if no elements are sent within the specified period

Best practice: configure the cancellation of the subscription, binding it to the life cycle of some component.

[Back to contents](#reactive-programming)

## What operators exist in Project Reactor and what are they used for?

Operators in reactive programming serve to create, transform, filter or combine different data streams.

### Creation operators
* `just`: creates a Flux/Mono that publishes the specified elements
* `fromArray`: creates a stream that generates the elements of an array
* `fromIterable`: creates a Flux that generates the elements of an iterable object
* `fromStream`: creates a Flux from a Java stream
* `fromCallable`: creates a Mono from a Callable
* `fromRunnable`: creates a Mono from a Runnable
* `fromSupplier`: creates a Mono from a Supplier
* `range`: creates a Flux that emits a range of integers
* `interval`: creates a Flux that emits long values at regular intervals of time
* `empty`: creates an empty Flux/Mono that completes immediately
* `error`: creates a Flux/Mono that immediately signals an error
* `never`: creates a Flux/Mono that emits no elements and does not complete
* `defer`: creates a new Flux/Mono for each subscription

### Transformation operators
* `map`: transforms the objects published by a Flux/Mono.
* `flatMap`: transforms each element into a stream, and then merges them into one stream
* `concatMap`: like flatMap, but preserves the order of the published elements
* `switchMap`: when it receives data from a new stream, it immediately unsubscribes from the previous one and subscribes to the new one
* `scan`: accumulates the state across the elements.
* `buffer`: collects the elements into a list inside a Flux
* `window`: publishes a collection of elements as a Flux (a window of fixed size) inside a Flux
* `groupBy`: groups the elements by key

### Filtering operators
* `filter`: passes only those elements that satisfy the condition
* `distinct`: passes only unique elements
* `take`: limits the number of elements published by the stream
* `takeWhile`: publishes elements while the condition is true
* `takeUntil`: publishes elements until the condition becomes true
* `skip`: skips a certain number of elements at the beginning of the stream
* `skipWhile`: skips elements while the condition is true
* `skipUntil`: skips elements until the condition becomes true

### Combining operators
* `merge`: merges streams into one in parallel, preserving the order of the elements (active subscription)
* `concat`: merges streams sequentially, waiting for the first stream to complete, then the second, and so on (deferred subscription)
* `zip`: combines the elements from several streams into pairs
* `combineLatest`: combines the latest values from several streams in the specified way
* `startWith`: adds new element(s) to the beginning of the stream before the original elements

[Back to contents](#reactive-programming)
