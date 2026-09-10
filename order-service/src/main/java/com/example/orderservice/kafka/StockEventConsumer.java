package com.example.orderservice.kafka;

import com.example.orderservice.entity.Order;
import com.example.orderservice.event.StockReleaseEvent;
import com.example.orderservice.event.StockReservationFailedEvent;
import com.example.orderservice.event.StockReservedEvent;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class StockEventConsumer {

    private final OrderRepository orderRepository;
    private final StockReleaseEventProducer stockReleaseEventProducer;

    public StockEventConsumer(OrderRepository orderRepository, StockReleaseEventProducer stockReleaseEventProducer) {
        this.orderRepository = orderRepository;
        this.stockReleaseEventProducer = stockReleaseEventProducer;
    }

//    @KafkaListener(
//            topics = "stock-reserved",
//            groupId = "order-service-group"
//    )
    public void consumeStockReservedEvent(StockReservedEvent reservedEvent){

        System.out.println(
                "================================="
        );

        System.out.println(
                ">>> StockReservedEvent received!"
        );

        System.out.println(
                "Order ID: " + reservedEvent.orderId()
        );

//        ________________________This code was written for testing purpose of StockReleaseEventProducer
//        try {
//            // TEMPORARY FAILURE FOR TESTING
//            throw new RuntimeException(
//                    "TEST: Order confirmation failed"
//            );
//
//        }catch (Exception e){
//
//            System.out.println(
//                    ">>> Order confirmation failed: "
//                            + e.getMessage()
//            );
//
//            StockReleaseEvent releaseEvent =
//                    new StockReleaseEvent(
//                            reservedEvent.orderId(),
//                            reservedEvent.items()
//                    );
//
//            stockReleaseEventProducer.sendStockReleaseEvent(
//                    releaseEvent
//            );
//
//            System.out.println(
//                    ">>> StockReleaseEvent sent!"
//            );
//            System.out.println("=================================");
//
//        }
//        ________________________



        Order approvalOrder = orderRepository.findById(reservedEvent.orderId())
                .orElseThrow(()-> new RuntimeException( "Order not found with id "
                        + reservedEvent.orderId()));

        approvalOrder.setStatus("CONFIRMED");

        orderRepository.save(approvalOrder);

        System.out.println(
                ">>> Order " + approvalOrder.getId()
                        + " status changed to CONFIRMED"
        );

        System.out.println(
                "================================="
        );

    }

    // Stock Reservation Failed
        @KafkaListener(
                topics = "stock-reserveation-failed",
                groupId = "order-service-group"
        )
        public void consumeStockReservationFailedEvent(StockReservationFailedEvent failedOrderEvent){

            System.out.println(
                    "================================="
            );

            System.out.println(
                    ">>> StockReservationFailedEvent received!"
            );

            System.out.println(
                    "Order ID: " + failedOrderEvent.orderId()
            );

            System.out.println(
                    "Reason: " + failedOrderEvent.reason()
            );

            Order failedOrder = orderRepository.findById(failedOrderEvent.orderId())
                    .orElseThrow(()-> new RuntimeException( "Order not found with id "
                            + failedOrderEvent.orderId()));

                failedOrder.setStatus("CANCELLED");

                orderRepository.save(failedOrder);

            System.out.println(
                    "================================="
            );
        }

}
