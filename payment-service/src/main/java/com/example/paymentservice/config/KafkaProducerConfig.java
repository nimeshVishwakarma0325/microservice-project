package com.example.paymentservice.config;

import com.example.paymentservice.event.PaymentFailedEvent;
import com.example.paymentservice.event.PaymentSuccessEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;   //  Kafka doesn't directly send Java objects. It needs to convert Java data into bytes. StringSerializer does.
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;   //  PaymentSuccessEvent Kafka needs to convert that object into a format that can be transmitted. We're choosing JSON.

import java.util.HashMap;
import java.util.Map;

@Configuration   // tells Spring "This class contains configuration that Spring should use to create objects/beans."
public class KafkaProducerConfig {

    public ProducerFactory<String, PaymentSuccessEvent> paymentProducerFactory(){
        // A Producer is responsible for sending messages to Kafka.
        // The ProducerFactory is responsible for creating/configuring those Kafka producers.

        Map<String, Object> config = new HashMap<>();

        config.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,   // Kafka broker address.
                "localhost:9092"           //  Kafka broker is running at localhost:9092.
        );

        config.put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,   // this define How should Kafka serialize the key?
                StringSerializer.class      //
        );

        config.put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,  //  "The actual message/value is a Java object, and I want you to serialize it as JSON."
                JacksonJsonSerializer.class
        );

        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, PaymentSuccessEvent>   //  KafkaTemplate is the object you actually use in your service to send messages.
    paymentKafkaTemplate() {

        return new KafkaTemplate<>(   // Create a KafkaTemplate and give it the ProducerFactory we configured above.
                paymentProducerFactory()
        );
    }

    @Bean
    public ProducerFactory<String, PaymentFailedEvent>
    paymentFailedProducerFactory() {

        Map<String, Object> config = new HashMap<>();

        config.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:9092"
        );

        config.put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class
        );

        config.put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JacksonJsonSerializer.class
        );

        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, PaymentFailedEvent>
    paymentFailedKafkaTemplate() {

        return new KafkaTemplate<>(
                paymentFailedProducerFactory()
        );
    }
}




// This file is created because your Payment Service needs to communicate with Kafka,
// specifically to publish PaymentSuccessEvent objects to Kafka.

// PaymentKafkaConfig tells Spring Kafka: "When I send a PaymentSuccessEvent, connect to this Kafka server,
// convert the key to a String, convert the event to JSON, and send it."

//But Spring needs to know:
//
//Where is Kafka running?
//How should the key be converted before sending?
//How should PaymentSuccessEvent be converted before sending?
//Which KafkaTemplate should be used for this event?
//
//That's what this configuration class provides.
//HashMap
//Map<String, Object> config = new HashMap<>();
//
//Here we create a map to store Kafka configuration.
//
//Think of it as:
//
//Kafka Configuration
//-----------------------------
//setting                         value
//-----------------------------
//Kafka server                    localhost:9092
//Key serializer                  StringSerializer
//Value serializer                JacksonJsonSerializer