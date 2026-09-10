package com.example.orderservice.kafka;

import com.example.orderservice.entity.Order;
import com.example.orderservice.event.PaymentSuccessEvent;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    private final OrderRepository orderRepository;

    public PaymentEventConsumer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @KafkaListener(
            topics = "payment-success",
            groupId = "order-payment-success-group",
            containerFactory = "paymentSuccessKafkaListenerContainerFactory"
    )
    public void consumePaymentSuccessEvent(PaymentSuccessEvent paymentSuccessEvent){


        System.out.println("=================================");
        System.out.println(
                ">>> PaymentSuccessEvent received!"
        );

        System.out.println(
                "Order ID: " + paymentSuccessEvent.orderId()
        );

        System.out.println(
                "Payment ID: " + paymentSuccessEvent.paymentId()
        );

        System.out.println(
                "Amount: " + paymentSuccessEvent.amount()
        );

        Order order = orderRepository.findById(
                paymentSuccessEvent.orderId()).orElseThrow(()->
                new RuntimeException(
                    "Order not found with id "
                            + paymentSuccessEvent.orderId()
        ));

        order.setStatus("CONFIRMED");

        orderRepository.save(order);

        System.out.println(
                ">>> Order " + order.getId()
                        + " status changed to CONFIRMED"
        );

        System.out.println("=================================");


    }


}
