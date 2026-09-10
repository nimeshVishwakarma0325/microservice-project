package com.example.productservice.kafka;

import com.example.productservice.event.StockReservationFailedEvent;
import com.example.productservice.event.StockReservedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class StockEventProducer {

    private static final String STOCK_RESERVED_TOPIC = "stock-reserved";

    private static final String STOCK_FAILED_TOPIC = "stock-reserveation-failed";

    private final KafkaTemplate<String, StockReservedEvent> stockReservedEventKafkaTemplate;

    private final KafkaTemplate<String, StockReservationFailedEvent> stringStockReservationFailedEventKafkaTemplate;

    public StockEventProducer(KafkaTemplate<String, StockReservedEvent> stockReservedEventKafkaTemplate, KafkaTemplate<String, StockReservationFailedEvent> stringStockReservationFailedEventKafkaTemplate) {
        this.stockReservedEventKafkaTemplate = stockReservedEventKafkaTemplate;
        this.stringStockReservationFailedEventKafkaTemplate = stringStockReservationFailedEventKafkaTemplate;
    }

    public void sendStockReservationEvent(StockReservedEvent event){
        stockReservedEventKafkaTemplate.send(
                STOCK_RESERVED_TOPIC,
                event.orderId().toString(),
                event
                );

        System.out.println(
                "StockReservedEvent sent for order: "
                        + event.orderId()
        );

    }

    public void sendStockReservationFailedEvent(StockReservationFailedEvent event ){
        stringStockReservationFailedEventKafkaTemplate.send(
                STOCK_FAILED_TOPIC,
                event.orderId().toString(),
                event
        );

        System.out.println(
                "StockReservedFilsEvent sent for order: "
                        + event.orderId()
        );
    }
}

