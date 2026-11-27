package com.example.notificationservice.kafka;

import com.example.notificationservice.event.PaymentStatusEvent;
import com.example.notificationservice.event.UserCreatedEvent;
import com.example.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationKafkaListener {

    private final NotificationService notificationService;

    public NotificationKafkaListener(NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = "user-created",
            groupId = "notification-user-group",
            containerFactory = "userCreatedKafkaListenerContainerFactory"
    )
    public void consumeUserCreated(UserCreatedEvent userCreatedEvent) {


        System.out.println("UserCreatedEvent received");
        System.out.println("User ID: " + userCreatedEvent.userId());
        System.out.println("Name: " + userCreatedEvent.name());
        System.out.println("Email: " + userCreatedEvent.email());
        System.out.println("Phone: " + userCreatedEvent.mobileNumber());

        notificationService.saveUser(userCreatedEvent);
    }

    @KafkaListener(
            topics = "payment-status",
            groupId = "notification-payment-group",
            containerFactory = "paymentStatusKafkaListenerContainerFactory"
    )
    public void consumePaymentStatusEvent(
            PaymentStatusEvent paymentStatusEvent) {

        System.out.println("==============================");
        System.out.println("Payment event received");
        System.out.println("Order ID: " + paymentStatusEvent.orderId());
        System.out.println("Payment ID: " + paymentStatusEvent.paymentId());
        System.out.println("Amount: " + paymentStatusEvent.amount());
        System.out.println("Status: " + paymentStatusEvent.status());
        System.out.println("==============================");

        notificationService.sendPaymentNotification(paymentStatusEvent);

    }

}
