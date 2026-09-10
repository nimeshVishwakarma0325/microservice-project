package com.example.productservice.event;

public record OrderItemEvent(

        Long productId,
        Integer quantity,
        Double price

) {
}


//
//      Why are we creating the same event classes?
//
//      Because:
//
//      Order Service
//         OrderCreatedEvent
//          ↓
//        Kafka
//          ↓
//       Product Service
//     OrderCreatedEvent
//
//    Both services need to know the structure of the message.