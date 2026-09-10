package com.example.productservice.kafka;

import com.example.productservice.event.OrderCreatedEvent;
import com.example.productservice.event.OrderItemEvent;
import com.example.productservice.event.StockReservationFailedEvent;
import com.example.productservice.event.StockReservedEvent;
import com.example.productservice.service.ProductService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {

    private final ProductService productService;
    private final StockEventProducer stockEventProducer;

    public OrderEventConsumer(ProductService productService, StockEventProducer stockEventProducer) {
        this.productService = productService;
        this.stockEventProducer = stockEventProducer;
    }


    @KafkaListener(
            topics = "order-created",
            groupId = "product-service-group"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEvent orderCreatedEvent) {

        System.out.print(
                "================================="
        );

        try{

            for(OrderItemEvent item : orderCreatedEvent.items()){

                boolean stockAvailable = productService.checkStock(item.productId(), item.quantity());

                if(!stockAvailable){
                    throw new RuntimeException(
                            "Insufficient stock for product: "
                                    + item.productId()
                    );
                }
            }

            for (OrderItemEvent item : orderCreatedEvent.items()){

                productService.reduceStock(item.productId(), item.quantity());
            }

            StockReservedEvent reservedEvent = new StockReservedEvent(
                    orderCreatedEvent.orderId(),
                    orderCreatedEvent.userId(),
                    orderCreatedEvent.totalAmount(),
                    orderCreatedEvent.items()
            );

            stockEventProducer.sendStockReservationEvent(reservedEvent);

            System.out.println(
                    ">>> Stock successfully reserved"
            );

        }catch (Exception e){

            System.out.print(
                    ">>> Stock reservation failed: "
                            + e.getMessage()
            );

            StockReservationFailedEvent stockReservationFailedEvent = new StockReservationFailedEvent(orderCreatedEvent.orderId(), e.getMessage());

            stockEventProducer.sendStockReservationFailedEvent(stockReservationFailedEvent);

            System.out.println(
                    "================================="
            );
        }



//   //   Print OrderCreatedEvent Details
//        System.out.println(">>> OrderCreatedEvent received!");
//        System.out.println("Order ID: " + event.orderId());
//        System.out.println("User ID: " + event.userId());
//
//        event.items().forEach(item ->
//                System.out.println(
//                        "Product ID: " + item.productId()
//                                + ", Quantity: " + item.quantity()
//                )
//        );
    }
}