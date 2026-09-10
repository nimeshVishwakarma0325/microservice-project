package com.example.paymentservice.kafka;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.event.PaymentFailedEvent;
import com.example.paymentservice.event.PaymentSuccessEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    private final KafkaTemplate<String, PaymentSuccessEvent> kafkaTemplate;
    private final KafkaTemplate<String, PaymentFailedEvent> failedKafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, PaymentSuccessEvent> kafkaTemplate, KafkaTemplate<String, PaymentFailedEvent> failedKafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.failedKafkaTemplate = failedKafkaTemplate;
    }

    public void sendPaymentSuccessEvent(PaymentSuccessEvent paymentSuccessEvent){

        kafkaTemplate.send(
                "payment-success",
                paymentSuccessEvent.orderId().toString(),
                paymentSuccessEvent

        );

        System.out.println(
                ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>" +
                        " PaymentSuccessEvent sent for Order ID: "
                        + paymentSuccessEvent.orderId() +
                        ">>> Order ID: " + paymentSuccessEvent.orderId()
        );
    }

    public void sendPaymentFailedEvent(PaymentFailedEvent paymentFailedEvent) {

        failedKafkaTemplate.send(
                "payment-failed",
                paymentFailedEvent.orderId().toString(),
                paymentFailedEvent
        );

        System.out.println(
                ">>> PaymentFailedEvent sent!"
        );

        System.out.println(
                ">>> Order ID: " + paymentFailedEvent.orderId()
        );

        System.out.println(
                ">>> Reason: " + paymentFailedEvent.reason()
        );

    }


}
