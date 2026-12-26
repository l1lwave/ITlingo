[Interview questions](README.md)

# Apache Kafka
* [What is Apache Kafka?](#what-is-apache-kafka)
* [Main components of Kafka](#main-components-of-kafka)

**Component architecture**

* Topic
  * [Topic architecture](#topic-architecture)
  * [Kafka topic settings](#kafka-topic-settings)
* Broker
  * [Broker architecture](#broker-architecture)
  * [Kafka broker settings](#kafka-broker-settings)
* Producer
  * [Producer architecture](#producer-architecture)
  * [Producer settings](#producer-settings)
  * [Kafka Producer configuration example](#kafka-producer-configuration-example)
* Consumer
  * [Consumer architecture](#consumer-architecture)
  * [Consumer settings](#consumer-settings)
  * [Kafka Consumer configuration example](#kafka-consumer-configuration-example)

**Kafka API**

* [Main Kafka APIs](#main-kafka-apis)
* [What is the role of the Producer API?](#what-is-the-role-of-the-producer-api)
* [What is the role of the Consumer API?](#what-is-the-role-of-the-consumer-api)
* [What is the role of the Connector API?](#what-is-the-role-of-the-connector-api)
* [What is the role of the Streams API?](#what-is-the-role-of-the-streams-api)
* [What is the role of the Transactions API?](#what-is-the-role-of-the-transactions-api)
* [What is the role of the Quota API?](#what-is-the-role-of-the-quota-api)
* [What is the role of the AdminClient API?](#what-is-the-role-of-the-adminclient-api)

**Kafka Consumer**

* [What is the group coordinator for?](#what-is-the-group-coordinator-for)
* [What is the consumer heartbeat thread for?](#what-is-the-consumer-heartbeat-thread-for)
* [How does Kafka process messages?](#how-does-kafka-process-messages)
* [How does Kafka handle consumer lag?](#how-does-kafka-handle-consumer-lag)
* [What are the subscribe() and poll() methods for?](#what-are-the-subscribe-and-poll-methods-for)
* [What is the position() method for?](#what-is-the-position-method-for)
* [What are the commitSync() and commitAsync() methods for?](#what-are-the-commitsync-and-commitasync-methods-for)

**Other questions**

* [What is the idempotent producer for?](#what-is-the-idempotent-producer-for)
* [What is the Partitioner interface for?](#what-is-the-partitioner-interface-for)
* [What is the Broker log cleaner thread for?](#what-is-the-broker-log-cleaner-thread-for)
* [What is Kafka Mirror Maker for?](#what-is-kafka-mirror-maker-for)
* [What is Schema Registry for?](#what-is-schema-registry-for)
* [What is Streams DSL for?](#what-is-streams-dsl-for)
* [How does Kafka provide message versioning?](#how-does-kafka-provide-message-versioning)
* [How do consumers receive messages from the broker?](#how-do-consumers-receive-messages-from-the-broker)

**Comparison with other components and systems**

* [What is the difference between Kafka Consumer and Kafka Streams?](#what-is-the-difference-between-kafka-consumer-and-kafka-streams)
* [What is the difference between Kafka Streams and Apache Flink?](#what-is-the-difference-between-kafka-streams-and-apache-flink)
* [What is the difference between Kafka and Flume?](#what-is-the-difference-between-kafka-and-flume)
* [What is the difference between Kafka and RabbitMQ?](#what-is-the-difference-between-kafka-and-rabbitmq)


## What is Apache Kafka?

It is a distributed open-source system designed for high-speed transfer of large volumes of data with minimal latency.

### Advantages

* Data persistence
* High performance
* Independence of processing pipelines
* Ability to re-read the history of records
* Flexibility of use

### When to use

* Lambda architecture or Kappa architecture
* Big data streaming
* Many clients (producers and consumers)
* Multiple scaling is required

### What Kafka does not provide out of the box

* It is not a message broker
* Delayed messages
* DLQ (dead letter queue)
* AMQP / MQTT
* TTL for a message
* Priority queues

[Back to contents](#apache-kafka)

## Main components of Kafka

* **Producer** - an application that publishes messages to Kafka topics
* **Consumer** - an application that subscribes to topics and reads messages
* **Broker** - a Kafka server that accepts, stores and distributes messages. A Kafka cluster can have several brokers
* **Topic** - a logical division by which data is organized. Producers send messages to topics, and consumers read from them
* **Partition** - each topic is split into partitions for parallel processing. Messages within a partition are ordered
* **ZooKeeper** - a service used by Kafka to manage the state of the cluster and coordinate brokers.
In newer versions of Kafka, ZooKeeper is being dropped in favor of its own metadata mechanism, KRaft (Kafka Raft).
This is a new internal metadata architecture of Kafka that removes the dependency on ZooKeeper. It is based on Raft consensus,
allowing Kafka brokers to manage metadata on their own and coordinate their interaction with each other.

[Back to contents](#apache-kafka)

## Topic architecture

* **A topic is split into partitions** - messages in a topic are distributed across partitions for more efficient parallel processing and storage
* **Partitions are stored on disk** - Kafka saves data to disk, which allows messages to be stored for a long time
* **Partitions are split into segments** - a segment is a regular file on disk; segments are divided into passive ones and one active one.
  Writes go to the active segment
* **Data is deleted either by time or by size**. Deletion happens segment by segment, starting with the oldest segment
  * **retention.bytes** - by maximum size
  * **retention.ms** - by time
* **A message can be quickly found by its offset** - each message in a partition is assigned a unique sequential index (offset), by which the message can easily be located

[Back to contents](#apache-kafka)

## Kafka topic settings

### Replication

* `replication.factor`
  * **Description**: Number of replicas for each partition of the topic
  * **Example**: `replication.factor=3`
* `min.insync.replicas`
  * **Description**: Minimum number of in-sync replicas
  * **Example**: `min.insync.replicas=2`

### Data storage

* `retention.ms`
  * **Description**: Time for which messages are kept in the topic, in milliseconds
  * **Example**: `retention.ms=604800000` (7 days)
* `retention.bytes`
  * **Description**: Maximum amount of data in the topic, after which old messages are deleted
  * **Example**: `retention.bytes=10737418240` (10 GB)
* `segment.bytes`
  * **Description**: Size of a topic log segment
  * **Example**: `segment.bytes=1073741824` (1 GB)

### Cleanup policies

* `cleanup.policy`
  * **Description**: How Kafka handles old messages
  * **Values**: `delete`, `compact`
  * **Example**: `cleanup.policy=delete`

### Partitions

* `num.partitions`
  * **Description**: Number of partitions in the topic
  * **Example**: `num.partitions=3`

[Back to contents](#apache-kafka)

## Broker architecture

* **Each partition has its own leader** - in Kafka, a leader broker is assigned to each partition of a topic and is responsible
  for writing and reading data
* **Messages are written to the leader** - producers send messages directly to the leader broker of the partition
* **Data is replicated between brokers** - for fault tolerance, Kafka replicates partition data to other brokers, which become replicas
* **Automatic leader failover** - if the leader broker fails, Kafka automatically assigns a new leader from among the replicas,
  keeping the system working seamlessly

[Back to contents](#apache-kafka)

## Kafka broker settings

### Replication and consistency

* `min.insync.replicas`
  * **Description**: Minimum number of in-sync replicas required to acknowledge a write
  * **Example**: `min.insync.replicas=2`
* `unclean.leader.election.enable`
  * **Description**: Allows electing a leader from out-of-date replicas if there are no in-sync replicas
  * **Example**: `unclean.leader.election.enable=false`

### Logging and data storage

* `log.dirs`
  * **Description**: Directory on disk where partition logs are stored
  * **Example**: `log.dirs=/var/lib/kafka/logs`
* `log.retention.hours`
  * **Description**: Maximum time that data is kept in the logs
  * **Example**: `log.retention.hours=168` (7 days)
* `log.segment.bytes`
  * **Description**: Maximum size of a log segment, after which a new one is created
  * **Example**: `log.segment.bytes=1073741824` (1 GB)

### Performance and latency

* `num.network.threads`
  * **Description**: Number of threads for processing network requests
  * **Example**: `num.network.threads=3`
* `num.io.threads`
  * **Description**: Number of threads for I/O
  * **Example**: `num.io.threads=8`
* `socket.send.buffer.bytes`
  * **Description**: Size of the buffer for sending data over the network
  * **Example**: `socket.send.buffer.bytes=102400`

### Message management

* `message.max.bytes`
  * **Description**: Maximum size of a message that the broker can accept
  * **Example**: `message.max.bytes=1048576` (1 MB)
* `replica.fetch.max.bytes`
  * **Description**: Maximum size of data for a replica fetch request
  * **Example**: `replica.fetch.max.bytes=1048576` (1 MB)

### Security

* `ssl.keystore.location`
  * **Description**: Path to the SSL key store
  * **Example**: `ssl.keystore.location=/var/private/ssl/kafka.keystore.jks`
* `ssl.truststore.location`
  * **Description**: Path to the trust store of trusted certificates
  * **Example**: `ssl.truststore.location=/var/private/ssl/kafka.truststore.jks`

[Back to contents](#apache-kafka)

## Producer architecture

* **Creating a message (Record)**: The producer forms a message containing a key (optional), a value and metadata,
  such as the send time. The message is sent to a topic, which consists of one or more partitions
* **Choosing a partition**: If the message has a key, Kafka uses it for hashing to determine which partition
  to write the message to (messages with the same key go to the same partition). If there is no key, Kafka distributes
  messages across partitions using round-robin or other rules
* **Batching**: To improve performance, the Kafka producer does not send each message separately, but groups several messages into batches
  before sending them to the broker. This reduces network latency and the load on the broker
* **Compression**: To reduce the volume of transmitted data, the producer can compress messages using algorithms such as
  GZIP, Snappy or LZ4. Compression reduces network and storage load, but adds a small CPU overhead
* **Asynchronous sending**: The producer sends batches of messages asynchronously. This means that messages are written into the memory
  buffer and sent to the broker without waiting for previous operations to complete. This increases throughput
* **Acknowledgments**: Kafka allows you to configure the level of acknowledgments from the brokers
* **Retries and idempotence**: If sending a message fails, the producer can retry the send.
  You can also enable the idempotent mode of the producer, which prevents the same message from being sent again in
  case of a failure, ensuring that a unique message is delivered exactly once
* **Error handling**: The producer handles errors when sending messages. Depending on the settings, the producer
  may try to resend the message or report the problem through a callback

### Summary

* The producer chooses the partition for a message
* The producer chooses the delivery guarantee level
* The producer's performance can be tuned

[Back to contents](#apache-kafka)

## Producer settings

### Bootstrap servers (`bootstrap.servers`)

* **Description**: Specifies the addresses of the Kafka brokers the producer should connect to in order to send messages
* **Example**: `bootstrap.servers: localhost:9092,localhost:9093`
* **Why it is needed**: The Kafka producer uses these brokers to get metadata about the cluster (for example, information about topics and partitions). These brokers serve as entry points into the Kafka cluster.

### Key and value serialization

The producer must convert (serialize) data into byte format before sending it to Kafka

* **Key setting for key serialization:**
  * `key.serializer`
  * Example: `key.serializer: org.apache.kafka.common.serialization.StringSerializer`
* **Key setting for value serialization:**
  * `value.serializer`
  * Example: `value.serializer: org.apache.kafka.common.serialization.StringSerializer`

**Serializer options:**
* `StringSerializer` for strings
* `ByteArraySerializer` for byte arrays
* `LongSerializer` for numbers
* You can also implement your own serializers

### Buffering messages

The Kafka producer sends messages asynchronously, and message buffering is used for this

* **batch.size**: The size of one batch that the producer sends to the broker
  * **Description**: Defines the number of bytes of messages that can be buffered in one batch before it is sent to the broker
  * **Example**: `"batch.size": 16384` (16 KB)
  * **Why it is needed**: Large batches can improve performance, but can increase latency
* **linger.ms**: The maximum time to wait before sending a batch
  * **Description**: The producer may wait a little while the buffer accumulates messages, so as to send more data at once
  * **Example**: `linger.ms: 5` (wait time of 5 ms)
  * **Why it is needed**: Allows the producer to collect more messages into a batch before sending, which can improve network efficiency
* **buffer.memory**: The amount of memory allocated for buffering messages
  * **Description**: The total amount of memory the producer can use to store messages waiting to be sent
  * **Example**: `buffer.memory: 33554432` (32 MB)
  * **Why it is needed**: If the buffer is full, the producer pauses sending messages until the buffer is freed

### Message compression

The producer can compress messages to reduce the volume of transmitted data

* **compression.type**
  * **Description**: Specifies the compression type for messages
  * **Example**: `compression.type: gzip` (options: none, gzip, snappy, lz4, zstd)
  * **Why it is needed**: Compression reduces the amount of data transmitted over the network, which can lower the load on the network and storage,
    especially with large volumes of messages. However, it may require additional resources for compression/decompression

### Distributing messages across partitions (partitioning)

* **partitioner.class**
  * **Description**: Defines the logic by which the producer chooses the partition for each message
  * **Examples**:
    * **if the setting is not specified**, `DefaultPartitioner` is used by default, which can distribute messages across partitions
      evenly or based on the message key
    * `partitioner.class: o.a.k.clients.producer.RoundRobinPartitioner` uses the round-robin method to distribute messages
    * `partitioner.class: o.a.k.clients.producer.UniformStickyPartitioner` sends messages evenly, sticking
      to a partition for a short period of time to reduce the load on the brokers

### Acknowledgments (acks)

The setting determines how many brokers must confirm receipt of a message before the producer considers it
successfully sent

* **acks**
  * **Description**: Defines the number of acknowledgments from brokers
  * **Values**:
    * `0`: The producer does not wait for acknowledgments (fastest sending, but high risk of losing messages)
    * `1`: The producer waits for an acknowledgment from the partition leader
    * `all` (or `-1`): The producer waits for acknowledgments from all replicas (highest reliability, but increased latency)
  * **Example**: `acks: all`
  * **Why it is needed**: Lets you choose a balance between sending speed and reliability.

### Other important settings

* **Number of retries (retries):**
  * **Description**: Defines how many times the producer should try to send a message after a failure
  * **Example**: `retries: 3`
  * **Why it is needed**: If a temporary failure occurs, the producer can retry sending the messages, which
    increases the chance of delivery
* **Producer idempotence (enable.idempotence):**
  * **Description**: Enables the idempotent mode, which prevents message duplication during failures
  * **Example**: `enable.idempotence: true`
  * **Why it is needed**: Guarantees that each message is delivered exactly once
* **Maximum message size (max.request.size):**
  * **Description**: Maximum size of a message that the producer can send to the broker
  * **Example**: `max.request.size: 1048576` (1 MB)
  * **Why it is needed**: Limits the size of messages that can be sent, to avoid overloading the network and brokers.
* **Acknowledgment wait timeout (request.timeout.ms):**
  * **Description**: Maximum time to wait for an acknowledgment from the broker
  * **Example**: `request.timeout.ms: 30000` (30 seconds)
  * **Why it is needed**: Helps avoid waiting forever for a response from a broker that has failed

[Back to contents](#apache-kafka)

## Kafka Producer configuration example

```java
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import java.util.Properties;

public class KafkaStringArrayProducer {
    
    public static void main(String[] args) {
        // Kafka Producer settings
        Properties props = new Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");

        // Creating the Kafka Producer
        KafkaProducer<String, String[]> producer = new KafkaProducer<>(props);

        String key = "user123";
        String[] value = {"message1", "message2", "message3"};

        // Creating a record and adding headers
        ProducerRecord<String, String> record = new ProducerRecord<>("my_topic", key, value);
        record.headers().add("traceId", "someTraceId");

        // Sending the message to Kafka
        producer.send(record, (metadata, exception) -> {
            if (exception != null) {
                System.out.println("Error while sending the message: " + exception.getMessage());
            } else {
                System.out.println("Message sent to topic " + metadata.topic() + " in partition " + metadata.partition());
            }
        });

        producer.close();
    }
}
```

```properties
acks=all
retries=3
compression.type=gzip
```

### With Spring Kafka

```java
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.config.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.producer.Producer;
import org.springframework.kafka.producer.ProducerRecord;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaProducerConfig {
    
    @Autowired
    private KafkaProperties kafkaProperties;

    @Bean
    public Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getServer());
        props.put(ProducerConfig.CLIENT_ID_CONFIG, kafkaProperties.getProducerId());
        props.put(
                ProducerConfig.INTERCEPTOR_CLASSES_CONFIG, 
                "com.example.configuration.kafka.KafkaProducerLoggingInterceptor"
        );
        
        if ("SASL_SSL".equals(kafkaProperties.getSecurityProtocol())) {
            props.put("ssl.truststore.location", kafkaProperties.getSslTrustStoreLocation());
            props.put("ssl.truststore.password", kafkaProperties.getSslTrustStorePassword());
            props.put("ssl.truststore.type", kafkaProperties.getSslTrustStoreType());
            props.put("ssl.keystore.type", kafkaProperties.getSslKeyStoreType());
          
            props.put("sasl.mechanism", kafkaProperties.getSaslMechanism());
            props.put("security.protocol", kafkaProperties.getSecurityProtocol());
            props.put("sasl.jaas.config", kafkaProperties.getJaasConfigCompiled());
        }
        
        return props;
    }
  
    @Bean
    public ProducerFactory<String, String> producerFactory() {
        var stringSerializerKey = new StringSerializer();
        stringSerializerKey.configure(Map.of("key.serializer.encoding", "UTF-8"), true);
        stringSerializerKey.configure(Map.of("serializer.encoding", "UTF-8"), true);
    
        var stringSerializerValue = new StringSerializer();
        stringSerializerValue.configure(Map.of("value.serializer.encoding", "UTF-8"), false);
        stringSerializerValue.configure(Map.of("serializer.encoding", "UTF-8"), false);
    
        return new DefaultKafkaProducerFactory<>(producerConfigs(), stringSerializerKey, stringSerializerValue);
    }
  
    @Bean
    public KafkaTemplate<String, String> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
```

```java
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {
    
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String message, String key, String topic) {
      try {
        log.info("Sending message {}", data);
        kafkaTemplate.send(topic, key, message);
        log.info("Successfully sent message {}", data);
      } catch (Exception ex) {
        log.error("Failed to send message to {} topic by key {}", key, topic);
        throw ex;
      }
    }
}
```

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/kafka")
public class KafkaController {

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @PostMapping("/send")
    public String sendMessage(@RequestParam String message, @RequestParam String key, @RequestParam String topic) {
        kafkaProducerService.sendMessage(message, key, topic);
        return "Message sent to Kafka!";
    }
}
```

### With Spring Cloud Stream

```yaml
spring:
  cloud:
    stream:
      bindings:
        output:
          destination: my_topic
      kafka:
        binder:
          brokers: localhost:9092
```

```java
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.messaging.Source;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

@Service
@EnableBinding(Source.class) // Connection to the message channel
public class KafkaStreamProducer {

    private final Source source;

    public KafkaStreamProducer(Source source) {
        this.source = source;
    }

    public void sendMessage(String message) {
        Message<String> msg = MessageBuilder.withPayload(message).build();
        source.output().send(msg); // Sending the message to Kafka
    }
}
```

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/kafka-stream")
public class KafkaStreamController {

    @Autowired
    private KafkaStreamProducer kafkaStreamProducer;

    @PostMapping("/send")
    public String sendMessage(@RequestParam String message) {
        kafkaStreamProducer.sendMessage(message);
        return "Message sent to Kafka via Spring Cloud Stream!";
    }
}
```

[Back to contents](#apache-kafka)

## Consumer architecture

Consumers use the **Kafka Consumer API** to interact with Kafka brokers. They receive messages and process them
according to their own logic. Consumers can be combined into **Consumer Groups**.

### Summary

* A "smart" consumer
* The consumer polls Kafka
* The consumer is responsible for processing guarantees
* Automatic failover within a consumer group
* Independent processing by different consumer groups

### Components

#### Consumer Group

Kafka uses the concept of Consumer Groups, which allows several consumers to work together to process data
from topics in parallel. Each consumer in a group processes only part of the data from the topic, providing scalability and load balancing.

* All messages from one Kafka topic are divided among all consumers in the group
* If there are several consumers in the group, Kafka guarantees that each topic partition is processed by only one consumer
* If one of the consumers fails, its partitions are automatically reassigned among the remaining active consumers

#### Offset

A consumer tracks the offset of each partition in order to know from which message to continue reading. An offset is
a unique identifier of each message in a partition.

Consumers can store offsets in Kafka or outside of it (for example, in a database or a file system). If a consumer
goes down, it can resume processing from the point where it stopped, by reading the stored offset.

#### Poll

Consumers use the poll() method to ask Kafka for new messages. This is an asynchronous process, and Kafka
delivers available messages to the consumer as they arrive.

* The consumer can specify a timeout, after which the poll() method returns an empty result if there are no messages.
* The consumer must process the messages and then poll Kafka again to get new data.

### Workflow

1. **Initialization**: The consumer connects to the Kafka brokers and joins a consumer group. It receives information about the partition of the topic it will read.
2. **Subscribing to a topic**: The consumer subscribes to certain topics using the `subscribe()` method.
3. **Polling**: The consumer calls the `poll()` method to get new messages. If there are messages in the queue, they are passed to the consumer for processing.
4. **Processing messages**: The consumer processes the messages, extracting useful information from each one.
5. **Acknowledging processing**: After processing a message, the consumer confirms the processing with `commit()`.
   This updates the **offset**, allowing the consumer to continue reading from where it stopped.
6. **Error handling**: In case of an error, the consumer can decide how to retry processing the message
   (for example, using a retry mechanism).
7. **Shutdown**: When the consumer finishes its work, it leaves the consumer group and can close the connection to Kafka.

[Back to contents](#apache-kafka)

## Consumer settings

* **bootstrap.servers** - list of brokers the consumer will connect to
* **group.id** - identifier of the consumer group
* **auto.offset.reset** - behavior when there is no committed offset (`earliest` to read from the beginning, or `latest` to read from the end)
* **enable.auto.commit** - specifies whether the consumer should commit offsets automatically. If `false`, the consumer must do it manually
* **auto.commit.interval.ms** - defines the time interval between automatic commits of message offsets, if automatic commit is enabled
* **max.poll.records** - maximum number of messages the consumer will receive in one `poll()` call
* **session.timeout.ms** - maximum time without communication with Kafka before the consumer is considered unavailable
* **client.rack** - used to specify the server rack or data center. This is especially important when you have
  a distributed Kafka infrastructure with several racks or data centers, where messages may be replicated
  between different physical locations (for example, several data centers).

### What is a Rack in the context of Kafka?

**Rack** is a label that identifies the physical location of Kafka brokers. In Kafka you can set a rack for each broker
using the `broker.rack` parameter, to control data replication, preferably placing replicas on different physical machines or in different data centers.

**Benefits of using client.rack**

* **Lower latency**: Kafka will prefer to serve data from the same rack where the client is located, which reduces response time
* **Higher fault tolerance**: With proper configuration of client.rack and broker.rack, fault tolerance can be improved
  by placing replicas in physically separate locations
* **Better use of resources**: Proper distribution of the load across racks helps avoid overloading one physical location

[Back to contents](#apache-kafka)

## Kafka Consumer configuration example

```java
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public class KafkaConsumerExample {

    public static void main(String[] args) {
        String bootstrapServers = "localhost:9092";
        String groupId = "my-consumer-group";
        String topic = "my-topic";

        // Consumer settings
        Map<String, Object> consumerConfigs = new HashMap<>();
        consumerConfigs.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        consumerConfigs.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        consumerConfigs.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerConfigs.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerConfigs.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        // Creating the Consumer
        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerConfigs);

        // Subscribing to the topic
        consumer.subscribe(Collections.singletonList(topic));

        try {
            // Reading messages from Kafka
            while (true) {
                var records = consumer.poll(Duration.ofSeconds(1));
                records.forEach(record -> System.out.println("Received message: " + record.value()));
            }
        } finally {
            consumer.close();
        }
    }
}
```

**At least once**

To guarantee that messages are processed at least once, you need to commit after processing.

```java
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public class KafkaConsumerAtLeastOnce {

  public static void main(String[] args) {
    try {
      // Reading messages
      while (true) {
        var records = consumer.poll(Duration.ofSeconds(1));  // Wait 1 second to receive messages
        process(records);
        consumer.commitAsync(); // Commit after processing
      }
    } finally {
      consumer.close();  // Close the consumer
    }
  }
}
```

**At most once**

To guarantee that messages are processed at most once, you need to commit before processing, or enable automatic offset commit
`enable.auto.commit=true`.

```java
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public class KafkaConsumerAtLeastOnce {

  public static void main(String[] args) {
    try {
      // Reading messages
      while (true) {
        var records = consumer.poll(Duration.ofSeconds(1));  // Wait 1 second to receive messages
        consumer.commitAsync(); // Commit before processing
        process(records);
      }
    } finally {
      consumer.close();  // Close the consumer
    }
  }
}
```

### With Spring Kafka

```java
@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Autowired
    private KafkaProperties kafkaProperties;

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        return new DefaultKafkaConsumerFactory<>(consumerConfigs());
    }

    @Bean
    public Map<String, Object> consumerConfigs() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getServer());
        configs.put(ConsumerConfig.GROUP_ID_CONFIG, kafkaProperties.getConsumerGroupId());
        configs.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configs.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        return configs;
    }

    @Bean
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, String>> kafkaListenerContainerFactory() {
        ConcurrentMessageListenerContainerFactory<String, String> factory = new ConcurrentMessageListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }
}
```

```java
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {

    @KafkaListener(topics = "my_topic", groupId = "group_id")
    public void listen(@Payload String message,
                       @Header("traceId") String traceId,
                       @Header("correlationId") String correlationId) {
        System.out.println("Received message: " + message);
        System.out.println("Trace ID: " + traceId);
        System.out.println("Correlation ID: " + correlationId);
    }
}
```

**At least once**

```yaml
spring:
  kafka:
    consumer:
      enable-auto-commit: false  # Disable auto-commit
      auto-offset-reset: earliest  # Start reading from the beginning (if there is no offset)
      group-id: my-consumer-group
      max-poll-records: 500  # Maximum number of messages to process at a time
    listener:
      ack-mode: manual  # Manual acknowledgment
```

```java
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.listener.config.DefaultMessageListenerContainer;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.listener.MessageListenerContainer;

@EnableKafka
public class AtLeastOnceConsumer {

    @KafkaListener(topics = "my-topic", groupId = "my-consumer-group")
    public void listen(String message, Acknowledgment acknowledgment) {
        System.out.println("Received message: " + message);
        // Processing the message
        // Manually acknowledge the offset after successful processing
        acknowledgment.acknowledge();
    }
}
```

**At most once**

```yaml
spring:
  kafka:
    consumer:
      enable-auto-commit: true  # Enable auto-commit
      group-id: my-consumer-group
      auto-offset-reset: earliest  # Start reading from the beginning
      max-poll-records: 100  # Maximum number of messages to process at a time
```

```java
import org.springframework.kafka.annotation.KafkaListener;

public class AtMostOnceConsumer {

    @KafkaListener(topics = "my-topic", groupId = "my-consumer-group")
    public void listen(String message) {
        System.out.println("Received message: " + message);
        // Processing the message...
        // The offset will be committed automatically after the message is received
    }
}
```

### With Spring Cloud Stream

```yaml
spring:
  cloud:
    stream:
      bindings:
        input:
          destination: my-topic
          group: my-consumer-group
          content-type: application/json
      kafka:
        binder:
          brokers: localhost:9092
          auto-create-topics: false
```

```java
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@EnableBinding(KafkaProcessor.class)  // Points to the interface this service is bound to
public class KafkaConsumerService {

    // The method will listen for messages from the specified channel
    @StreamListener("input")
    public void handle(@Payload String message) {
        System.out.println("Received message: " + message);
    }
}
```

```java
import org.springframework.cloud.stream.annotation.Input;
import org.springframework.messaging.SubscribableChannel;

public interface KafkaProcessor {

    @Input("input")  // Name of the channel that we use in application.yml
    SubscribableChannel input();
}
```

**At least once**

```yaml
spring:
  cloud:
    stream:
      bindings:
        input:
          destination: my-topic
          group: my-consumer-group
          content-type: application/json
          consumer:
            ackMode: manual  # Manual acknowledgment
            maxAttempts: 3  # Maximum number of attempts
```

```java
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@EnableBinding(Sink.class)  // Sink is an interface that provides the Binding for incoming messages
public class AtLeastOnceConsumer {

    @StreamListener(Sink.INPUT)
    public void handleMessage(Message<String> message, @Header(name = "kafka_offset") String offset) {
        // Processing the message
        System.out.println("Received message: " + message.getPayload());
        // After successful processing, we acknowledge the message
        // Spring Cloud Stream will acknowledge the message automatically after the method completes
        // thanks to ackMode=manual and the configured acknowledgment
    }
}
```

**At most once**

```yaml
spring:
  cloud:
    stream:
      bindings:
        input:
          destination: my-topic
          group: my-consumer-group
          content-type: application/json
          consumer:
            ackMode: batch  # Automatic acknowledgment after a batch of messages
```

```java
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
@EnableBinding(Sink.class)
public class AtMostOnceConsumer {

    @StreamListener(Sink.INPUT)
    public void handleMessage(Message<String> message) {
        // Processing the message
        System.out.println("Received message: " + message.getPayload());
        // The offset will be committed automatically after the message is received
    }
}
```

**Mostly Once**

This is a hybrid mode that aims to be something between At least once and At most once. It assumes that messages
will usually be delivered once, but sometimes, in case of failures, may be processed more than once. To implement
this mode in Spring Cloud Stream, additional logic is required, for example filtering of duplicate messages or
using unique message identifiers.

In Spring Cloud Stream, Mostly Once can be implemented using unique message identifiers or
state caching, to filter out messages that were processed again.

```yaml
spring:
  cloud:
    stream:
      bindings:
        input:
          destination: my-topic
          group: my-consumer-group
          content-type: application/json
          consumer:
            ackMode: manual  # Manual acknowledgment
            maxAttempts: 3  # Maximum number of attempts
```

```java
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@EnableBinding(Sink.class)
public class MostlyOnceConsumer {

    private Set<String> processedMessageIds = new HashSet<>();

    @StreamListener(Sink.INPUT)
    public void handleMessage(Message<String> message, @Header("messageId") String messageId) {
        if (processedMessageIds.contains(messageId)) {
            System.out.println("Duplicate message: " + messageId);
            return;  // Skip the duplicate message
        }
        // Processing the message
        System.out.println("Received message: " + message.getPayload());
        // Add the identifier to the processed ones
        processedMessageIds.add(messageId);
        // After successful processing, we acknowledge the message manually
        // Spring Cloud Stream will acknowledge the message after the method runs
    }
}
```

[Back to contents](#apache-kafka)

## Main Kafka APIs

* Producer API
* Consumer API
* Streams API
* Connector API

[Back to contents](#apache-kafka)

## What is the role of the Producer API?

It is used to publish a stream of messages to Kafka topics. It manages message partitioning, compression and load balancing
across several brokers. The producer is also responsible for retrying failed publish attempts and can be
configured for different delivery guarantee levels.

[Back to contents](#apache-kafka)

## What is the role of the Consumer API?

It provides a mechanism for consuming messages from topics. It allows applications and microservices to read data
arriving in Kafka and process it for further use, whether for storage, analysis or reactive processing.

[Back to contents](#apache-kafka)

## What is the role of the Connector API?

The Connector API in Apache Kafka is part of Kafka Connect, which is a framework for integrating
external systems with Kafka. The Connector API plays a key role in simplifying the process of connecting various data sources
and sink systems to Kafka, providing the ability to automatically move data between them.

[Back to contents](#apache-kafka)

## What is the role of the Streams API?

It is a component of Apache Kafka designed for building applications and microservices that process data streams
in real time. Its main role is to let developers easily process and analyze data arriving as continuous streams from topics. The Kafka Streams API provides a high-level interface for
performing operations such as filtering, aggregation, joining data and computing windowed functions.

[Back to contents](#apache-kafka)

## What is the role of the Transactions API?

The Kafka Transactions API allows atomic updates across several topics. It provides an exactly-once
guarantee for applications that read data from one topic and write to another. This is especially useful for stream processing applications
that must guarantee that each input event affects the output exactly once, even in the case of failures.

[Back to contents](#apache-kafka)

## What is the role of the Quota API?

The Quota API allows you to set per-client quotas that limit the rate of data production or consumption, so that
one client does not consume too many broker resources. This helps ensure fair distribution of resources and
prevent denial-of-service scenarios.

[Back to contents](#apache-kafka)

## What is the role of the AdminClient API?

The AdminClient API provides operations for managing topics, brokers, configuration and other Kafka objects.
It can be used to create, delete and describe topics, manage ACL lists, get information about the cluster and
programmatically perform other administrative tasks.

[Back to contents](#apache-kafka)

## Kafka Consumer

## What is the group coordinator for?

The group coordinator is responsible for managing consumer groups. It manages the membership of consumer groups, assigns
partitions to consumers within the group, and manages offset commits. When a consumer joins or leaves the group,
the group coordinator triggers a rebalance to reassign partitions among the remaining consumers.

[Back to contents](#apache-kafka)

## What is the consumer heartbeat thread for?

The Consumer Heartbeat Thread is responsible for sending periodic signals to the Kafka broker (in particular, to the group coordinator).
These signals indicate that the consumer is alive and still part of the consumer group. If the consumer does not send
these signals within the configured period, it is considered dead, and the group coordinator triggers a rebalance
to reassign its partitions to other consumers in the group.

[Back to contents](#apache-kafka)

## How does Kafka process messages?

Kafka supports two main ways of processing messages:
* **Queue**: each message is processed by one consumer in the consumer group. This is achieved by having
  several consumers in the group, each of which reads data from its own partitions.
* **Publish-Subscribe**: all messages are processed by all consumers. This is achieved by having each
  consumer in its own consumer group, which allows all consumers to read all messages.

[Back to contents](#apache-kafka)

## How does Kafka handle consumer lag?

Consumer lag in Kafka is the difference between the offset of the last created message and the offset of the last
received message. Kafka provides tools and APIs for monitoring consumer lag, such as the command-line tool
Kafka Consumer Groups and the AdminClient API. High consumer lag may indicate performance problems or insufficient consumer throughput. Kafka does not handle lag automatically,
but provides the information applications need to make decisions about scaling or performance optimization.

[Back to contents](#apache-kafka)

## What are the subscribe() and poll() methods for?

The subscribe() method is used to subscribe to one or more topics. It does not actually fetch any data.
The poll() method, on the other hand, is used to fetch data from topics. It returns the records that have been published
since the last request for topics and partitions. The poll() method is usually called in a loop to receive data continuously.

[Back to contents](#apache-kafka)

## What is the position() method for?

The position() method returns the offset of the next record to be fetched for a given partition. This is useful for
tracking the progress of data retrieval and can be used together with the committed() method to determine how far
the consumer lags behind its last committed offset. This information can be valuable for monitoring and
managing consumer metrics.

[Back to contents](#apache-kafka)

## What are the commitSync() and commitAsync() methods for?

These methods are used to commit offsets:
* **commitSync()**: synchronously commits the last offset returned by poll(). It retries until it succeeds
  or encounters an unrecoverable error.
* **commitAsync()**: commits offsets asynchronously. It does not retry on failure, which makes it faster,
  but less reliable than commitSync(). The choice between these methods depends on the balance between performance and reliability
  required by the application.

[Back to contents](#apache-kafka)

## Other questions

## What is the idempotent producer for?

The idempotent producer guarantees exactly-once delivery by preventing duplicate records in Kafka in case of
retries of message sending. This is important for maintaining data integrity and correct processing in the system,
especially in distributed systems where communication errors or failures may occur.

[Back to contents](#apache-kafka)

## What is the Partitioner interface for?

The Partitioner interface in the Producer API defines which partition of the topic a message will be sent to. The default Partitioner
uses the hash of the key (if present) to choose the partition, guaranteeing that messages with the same key are always
sent to the same partition. Custom Partitioners can be implemented to control the distribution
of messages across partitions based on specific business logic or data characteristics.

[Back to contents](#apache-kafka)

## What is the Broker log cleaner thread for?

The log cleaner thread in Kafka is responsible for performing log compaction. Log compaction is a mechanism in which Kafka
removes redundant records, keeping only the last value for each key. This is useful when only the latest update for a given key is needed,
for example for maintaining a changelog or database state. The log cleaner runs periodically to compact the corresponding partitions.

[Back to contents](#apache-kafka)

## What is Kafka Mirror Maker for?

It is a tool that allows replicating data between Kafka clusters, potentially located in different data centers.
It works by consuming data from one cluster and passing it to another. It can be used to create data backups,
to merge data from several data centers into a single storage, or to move data between clusters.

[Back to contents](#apache-kafka)

## What is Schema Registry for?

Kafka Schema Registry provides a RESTful interface for storing and retrieving Avro schemas. Schema Registry is used
together with Kafka to ensure compatibility of data schemas between producers and consumers. This is especially useful
when developing data models over time, preserving backward and forward compatibility.

[Back to contents](#apache-kafka)

## What is Streams DSL for?

Kafka Streams DSL provides a high-level API for stream processing operations. It allows developers to describe
complex processing logic, such as filtering, transformation, aggregation and joining of data streams. The DSL abstracts
many low-level details of stream processing, simplifying the creation and maintenance of stream processing applications.

[Back to contents](#apache-kafka)

## How does Kafka provide message versioning?

Kafka itself does not provide message versioning directly, but it provides mechanisms that allow implementing version management.
One common approach is to include a version field in the message schema. For more complex
version management tasks, schema registries (for example, Confluent Schema Registry) are used, which can manage schema changes and compatibility.

[Back to contents](#apache-kafka)

## How do consumers receive messages from the broker?

Kafka uses a pull model to fetch messages. Consumers request messages from brokers, rather than brokers
pushing messages to consumers. This allows consumers to control the rate at which they receive messages.
Consumers send fetch requests to the broker, specifying the topic, the partition and the starting offset for each partition.
The broker responds with messages up to the specified maximum size in bytes.

[Back to contents](#apache-kafka)

## What is the difference between Kafka Streams and Apache Flink?

Kafka Streams and Apache Flink are two powerful tools for processing data streams in real time, but
they differ in architecture, capabilities and use cases.

### Comparison of Kafka Streams and Apache Flink

| **Criterion**           | **Kafka Streams**                           | **Apache Flink**                        |
|------------------------|---------------------------------------------|-----------------------------------------|
| **Architecture**        | An embedded library running inside the application. Depends on Kafka. | An independent distributed stream processing system with the ability to integrate with various data sources and sinks. |
| **Data processing**     | Processes event streams directly from Kafka. Suitable for processing events and transactional data with minimal latency. | Supports both streaming and batch data processing. Specializes in complex event processing with flexible state management capabilities. |
| **Kafka dependency**    | Built entirely around Kafka. Requires Kafka to receive and send data. | Works with a wide range of data sources (Kafka, HDFS, databases, etc.). Kafka is just one of many sources. |
| **Installation**        | Easily integrated into an existing Java/Scala application as a library. Does not require deploying clusters. | Requires a separate cluster to run, which suits high-performance distributed systems. |
| **State management**    | Built-in state using RocksDB, also supports state replication. | Has a developed state management system, supports complex state recovery and data processing features. |
| **Delivery guarantee**  | Supports "at-least-once" and "exactly-once" semantics when Kafka is configured accordingly. | Has flexible delivery guarantees: support for "exactly-once", "at-least-once" and "at-most-once". |
| **Scalability**         | Scales automatically together with Kafka partitions. Each Kafka consumer instance processes its own partition. | Supports scaling at the task level, with a more flexible model of scaling and resource management. |
| **Event processing**    | Suitable for event processing with low latency and transactional requirements. | Specializes in complex event processing, such as windowing, aggregation and work with changing state. Supports complex analytical operations. |
| **Tools and API**       | A lightweight library with simple APIs for working with data streams. Main operations are filtering, mapping, joining streams, windowing. | An advanced system with rich APIs for complex computations, supporting streaming and batch processing, event processing and control of complex business processes. |
| **Resource requirements** | Less resource-intensive, as it does not require a separate cluster. Runs within the JVM application. | Requires more computing resources, as it runs on a separate cluster and supports a high degree of parallelism. |

### When to choose Kafka Streams
- If you already use Kafka and need a lightweight library to process data directly inside your application.
- For low-latency scenarios where data comes from Kafka and must be processed quickly with minimal overhead.
- If you need to embed stream processing into an existing Java/Scala program without deploying separate clusters.

### When to choose Apache Flink
- If you work with stream and batch processing, where sources and sinks may be not only Kafka but also other systems (for example, HDFS, databases).
- For complex event processing tasks that require state management, time windows, analytics and failure recovery.
- If your project requires high performance, flexibility, precise delivery guarantees and distributed processing in a cluster.

### Conclusion
- **Kafka Streams** is the ideal choice if your infrastructure is already based on Kafka and you need fast and lightweight stream processing.
- **Apache Flink** is a powerful tool for complex analytical tasks and real-time stream processing with support for complex processing schemes, which offers more capabilities for working with diverse data sources.

[Back to contents](#apache-kafka)

## What is the difference between Kafka Consumer and Kafka Streams?

**Kafka Consumer** is a client that reads data from a topic and performs some processing. It is usually used for
simple data retrieval scenarios. **Kafka Streams**, on the other hand, is a more advanced client that can consume,
process and put data back into Kafka. It provides a DSL for complex stream processing operations, such as
filtering, transformation, aggregation and joining of streams.

[Back to contents](#apache-kafka)

## What is the difference between Kafka and Flume?

**Apache Kafka** and **Apache Flume** are two popular tools for processing and transferring data, but they have
different goals and architectures. Here are the main differences between them:

### 1. **Purpose and use**
- **Kafka**: A distributed streaming platform that provides high throughput and low latency for processing large volumes of data. Kafka is used to build streaming applications and to process
data in real time. It can be used to transfer logs, events, metrics and other data that requires
high availability and scalability.
- **Flume**: A distributed system for collecting, aggregating and transferring logs and events. Flume is usually used to deliver logs from servers to HDFS, HBase or other storage systems. Its main purpose is to collect data
from various sources (for example, log files) and transfer it to storage or analytics systems.

### 2. **Architecture**
- **Kafka**: In Kafka, data is sent to topics and partitions, which can be read independently by several consumers.
Kafka is focused on high throughput and scalability. It solves the task of processing streaming data and
events in real time.
- **Flume**: Flume consists of **sources**, **channels** and **sinks**. A source receives
data, a channel buffers it, and a sink sends it to the final system. Flume uses an "event-based" system and is often
used for log collection.

### 3. **Data storage**
- **Kafka**: Kafka keeps messages on disk for a long time (by default up to 7 days) in topics.
Consumers can read data at any point in time, and Kafka supports the concept of **storing and replaying data**.
- **Flume**: Flume has no built-in mechanism for long-term storage. It simply passes data to the designated storage
places (for example, HDFS). Data in Flume is not kept for long, and if the storage system is unavailable, it is lost.

### 4. **Performance**
- **Kafka**: Kafka is designed to work with high volumes of data. It supports scalability both for producers
and for consumers, and can handle millions of messages per second with minimal latency.
- **Flume**: Flume may be less scalable than Kafka and is more focused on collecting logs and events
from various sources. Although Flume can also handle large volumes of data, it is not designed to work with
streams as large as Kafka's.

### 5. **Use cases**
- **Kafka**: Used for data streaming, real-time analytics, integration of various systems, big data processing and building event-driven applications.
- **Flume**: Used for collecting, aggregating and transferring logs and events to storage systems such as HDFS, HBase,
or external systems. It is an ideal choice for organizing logging and monitoring pipelines.

### 6. **Support and integration**
- **Kafka**: Kafka supports a wide range of integrations and can be used with various systems to build
distributed applications and analytics solutions.
- **Flume**: Flume is focused on integration with the Hadoop ecosystem, and its main use is integration with HDFS,
HBase and other data stores in this ecosystem.

### 7. **Consumer model**
- **Kafka**: Kafka supports many consumers that can read from the same topic independently, as well as the ability to **re-read data**.
- **Flume**: Flume has a fixed data delivery scheme and does not support the same flexibility as Kafka in terms of consumers and processing.

### 8. **Delivery guarantees**
- **Kafka**: Kafka supports **delivery guarantees** with different acknowledgment levels, and can also
provide **exactly-once delivery** of messages (exactly-once semantics).
- **Flume**: Flume provides basic delivery guarantees, but they are less strict than Kafka's and are more oriented toward
fault tolerance than guaranteed delivery.

[Back to contents](#apache-kafka)

## What is the difference between Kafka and RabbitMQ?

**RabbitMQ** and **Apache Kafka** are two popular messaging systems, each with its own features
and used for different types of applications. Here are the main differences between them:

### 1. **Architecture**
- **RabbitMQ** uses **message queues**. Messages are sent to a queue, and one consumer takes a message
from the queue for processing.
- **Apache Kafka** uses **topics and partitions**. Messages are sent to topics, which can be split into
partitions, and several consumers can read these messages in any order. Kafka is focused on large data streams and scalability.

### 2. **Message delivery model**
- **RabbitMQ**: Messages are delivered to a queue, and each consumer receives one message. Messages can be
acknowledged or rejected. RabbitMQ guarantees that the message will be delivered to at least one consumer.
- **Kafka**: Messages are stored in topics for a long time, and consumers can read them in any order. Kafka
guarantees delivery of messages to all consumers that are subscribed to the topic, and can allow repeated reading of old messages.

### 3. **Delivery guarantees**
- **RabbitMQ**: Provides delivery acknowledgments and can resend a message if the consumer has not confirmed its receipt.
Different reliability levels can be configured (for example, by using acknowledgments or transactions).
- **Kafka**: Messages are stored on disk, which allows consumers to read them at any time. Kafka guarantees
delivery of messages with a certain replication and retention configuration.

### 4. **Performance and scalability**
- **RabbitMQ**: Better suited for small and medium-sized systems where high reliability and guaranteed delivery are required.
It supports **horizontal scaling**, but requires additional effort to configure and manage.
- **Kafka**: Stands out for its high **performance** and ability to process large volumes of data. Kafka scales easily
through **partitioning** and data replication.

### 5. **Consumer model**
- **RabbitMQ**: One consumer receives one message. If a consumer cannot process a message in time, it may be resent.
- **Kafka**: Consumers can read messages independently of each other. Kafka keeps all messages in topics,
and consumers can read them at any time. Kafka also supports the concept of **consumer groups**, where each
consumer in a group processes different partitions.

### 6. **Use cases**
- **RabbitMQ**: Ideal for request/response processing, distributed applications, microservices with guaranteed delivery,
and business processes with task queues.
- **Kafka**: Used for processing data streams, big data integration, log writing, monitoring,
real-time event processing and storing large volumes of data for later analysis.

### 7. **Producers and consumers**
- **RabbitMQ**: One producer sends messages to a queue, and several consumers can process these messages.
- **Kafka**: Many producers can send messages to topics, and several consumers can read them
at the same time, supporting scalability.

### 8. **Messages and storage**
- **RabbitMQ**: Messages are removed from the queue after being processed by a consumer. Message storage is usually short-term.
- **Kafka**: Messages are kept on disk in topics until the retention period expires (per configuration).
This allows data to be re-read.

[Back to contents](#apache-kafka)
