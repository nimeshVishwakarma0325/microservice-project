package com.example.orderservice.kafka;

import com.example.orderservice.event.StockReleaseEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;


@Service
public class StockReleaseEventProducer {

    private final KafkaTemplate<String, StockReleaseEvent> kafkaTemplate;

    public StockReleaseEventProducer(
            KafkaTemplate<String, StockReleaseEvent> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendStockReleaseEvent(
            StockReleaseEvent event) {

        kafkaTemplate.send(
                "stock-release",
                String.valueOf(event.orderId()),
                event
        );

        System.out.println(
                ">>> StockReleaseEvent sent to Kafka"
        );
    }
}