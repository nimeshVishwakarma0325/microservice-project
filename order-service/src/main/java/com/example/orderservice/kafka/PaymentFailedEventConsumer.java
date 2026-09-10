package com.example.orderservice.kafka;

import com.example.orderservice.entity.Order;
import com.example.orderservice.event.OrderItemEvent;
import com.example.orderservice.event.PaymentFailedEvent;
import com.example.orderservice.event.StockReleaseEvent;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentFailedEventConsumer {

    private final OrderRepository orderRepository;
    private final StockReleaseEventProducer stockReleaseEventProducer;


    public PaymentFailedEventConsumer(OrderRepository orderRepository, StockReleaseEventProducer stockReleaseEventProducer) {
        this.orderRepository = orderRepository;
        this.stockReleaseEventProducer = stockReleaseEventProducer;
    }

    @KafkaListener(
            topics = "payment-failed",
            groupId = "order-payment-failed-group",
            containerFactory = "paymentFailedKafkaListenerContainerFactory"
    )
    public void consumePaymentFailedEvent(
            PaymentFailedEvent event) {

        System.out.println("=================================");
        System.out.println(">>> PaymentFailedEvent received!");

        System.out.println(
                ">>> Order ID: " + event.orderId()
        );

        System.out.println(
                ">>> Payment ID: " + event.paymentId()
        );

        System.out.println(
                ">>> Amount: " + event.amount()
        );

        System.out.println(
                ">>> Reason: " + event.reason()
        );

        // Find order
        Order order =
                orderRepository
                        .findById(event.orderId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found with ID: "
                                                + event.orderId()
                                )
                        );

        // Only cancel a pending order
        if (!"PENDING".equals(order.getStatus())) {

            System.out.println(
                    ">>> Order is not PENDING. Current status: "
                            + order.getStatus()
            );
        }

        // Cancel order
        order.setStatus("CANCELLED");

        orderRepository.save(order);

        System.out.println(
                ">>> Order status changed: PENDING → CANCELLED"
        );

        // Create stock release event
        StockReleaseEvent releaseEvent =
                new StockReleaseEvent(
                        order.getId(),
                        order.getItems()
                                .stream()
                                .map(item ->
                                        new OrderItemEvent(
                                                item.getProductId(),
                                                item.getQuantity(),
                                                item.getPrice()
                                        )
                                )
                                .toList()
                );

        // Send stock release event
        stockReleaseEventProducer
                .sendStockReleaseEvent(releaseEvent);

        System.out.println(
                ">>> StockReleaseEvent sent!"
        );

        System.out.println("=================================");
    }
}