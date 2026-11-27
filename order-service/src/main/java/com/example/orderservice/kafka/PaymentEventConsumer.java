package com.example.orderservice.kafka;

import com.example.orderservice.entity.Order;
import com.example.orderservice.event.OrderItemEvent;
import com.example.orderservice.event.PaymentStatusEvent;
import com.example.orderservice.event.StockReleaseEvent;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    private final OrderRepository orderRepository;
    private final StockReleaseEventProducer stockReleaseEventProducer;

    public PaymentEventConsumer(OrderRepository orderRepository, StockReleaseEventProducer stockReleaseEventProducer) {
        this.orderRepository = orderRepository;
        this.stockReleaseEventProducer = stockReleaseEventProducer;
    }

    @KafkaListener(
            topics = "payment-status",
            groupId = "order-payment-success-group",
            containerFactory = "paymentStatusKafkaListenerContainerFactory"
    )
    public void consumePaymentSuccessEvent(PaymentStatusEvent paymentStatusEvent){


        System.out.println("=================================");
        System.out.println(
                ">>> Payment status received: "
        );

        System.out.println(
                "Order ID: " + paymentStatusEvent.orderId()
        );

        System.out.println(
                "Payment ID: " + paymentStatusEvent.paymentId()
        );

        System.out.println(
                "Amount: " + paymentStatusEvent.amount()
        );

        Order order = orderRepository.findById(
                paymentStatusEvent.orderId()).orElseThrow(()->
                new RuntimeException(
                    "Order not found with id "
                            + paymentStatusEvent.orderId()
        ));

        if ("SUCCESS".equalsIgnoreCase(paymentStatusEvent.status())) {

            order.setStatus("CONFIRMED");

            System.out.println(
                    ">>> Payment SUCCESS - Order "
                            + order.getId()
                            + " status changed to CONFIRMED"
            );

        } else if ("FAILED".equalsIgnoreCase(paymentStatusEvent.status())) {

            order.setStatus("CANCELLED");

            System.out.println(
                    ">>> Payment FAILED"
            );

            StockReleaseEvent stockReleaseEvent = new StockReleaseEvent(
                    order.getId(),
                    order.getItems().stream().map(item -> new OrderItemEvent(
                            item.getProductId(),
                            item.getQuantity(),
                            item.getPrice()
                    )).toList()
            );

            stockReleaseEventProducer.sendStockReleaseEvent(stockReleaseEvent);
        }

        orderRepository.save(order);



        System.out.println(
                ">>> Order " + order.getId()
                        + " status changed to "
                        + order.getStatus()
        );

        System.out.println("=================================");


    }


}
