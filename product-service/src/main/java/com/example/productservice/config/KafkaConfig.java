package com.example.productservice.config;

import com.example.productservice.event.StockReleaseEvent;
import com.example.productservice.event.StockReservationFailedEvent;
import com.example.productservice.event.StockReservedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Bean
    public ProducerFactory<String, StockReservedEvent> stockReservedEventProducerFactory(){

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
    KafkaTemplate<String, StockReservedEvent> stockReservedEventKafkaTemplate(ProducerFactory<String, StockReservedEvent> stockReservedEventProducerFactory){

        return new KafkaTemplate<>(stockReservedEventProducerFactory);
    }

    @Bean
    public ProducerFactory<String, StockReservationFailedEvent> stockFailedProducerFactory() {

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
    public KafkaTemplate<String, StockReservationFailedEvent>
    stockFailedKafkaTemplate(
            ProducerFactory<String, StockReservationFailedEvent>
                    stockFailedProducerFactory) {

        return new KafkaTemplate<>(stockFailedProducerFactory);
    }

    @Configuration
    public class StockReleaseKafkaConsumerConfig {

        @Bean
        public ConsumerFactory<String, StockReleaseEvent>
        stockReleaseConsumerFactory() {

            Map<String, Object> config = new HashMap<>();

            config.put(
                    ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                    "localhost:9092"
            );

            config.put(
                    ConsumerConfig.GROUP_ID_CONFIG,
                    "product-stock-release-group"
            );

            config.put(
                    ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                    StringDeserializer.class
            );

            config.put(
                    ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                    JacksonJsonDeserializer.class
            );

            config.put(
                    "spring.json.value.default.type",
                    "com.example.productservice.event.StockReleaseEvent"
            );

            config.put(
                    "spring.json.trusted.packages",
                    "com.example.productservice.event"
            );

            config.put(
                    "spring.json.use.type.headers",
                    false
            );

            return new DefaultKafkaConsumerFactory<>(config);
        }

        @Bean
        public ConcurrentKafkaListenerContainerFactory<String, StockReleaseEvent>
        stockReleaseKafkaListenerContainerFactory() {

            ConcurrentKafkaListenerContainerFactory<String, StockReleaseEvent>
                    factory =
                    new ConcurrentKafkaListenerContainerFactory<>();

            factory.setConsumerFactory(
                    stockReleaseConsumerFactory()
            );

            return factory;
        }
    }
}
