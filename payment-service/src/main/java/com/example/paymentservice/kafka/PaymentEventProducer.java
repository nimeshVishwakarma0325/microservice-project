package com.example.paymentservice.kafka;

import com.example.paymentservice.event.PaymentStatusEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    private final KafkaTemplate<String, PaymentStatusEvent> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, PaymentStatusEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPaymentStatusEvent(PaymentStatusEvent paymentStatusEvent) {

        kafkaTemplate.send(
                "payment-status",
                paymentStatusEvent.orderId().toString(),
                paymentStatusEvent

        );

        System.out.println(
                ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>" +
                        ">>> PaymentStatusEvent sent"
                        + paymentStatusEvent.orderId() +
                        ">>> Order ID: " + paymentStatusEvent.orderId()
        );

    }

}
