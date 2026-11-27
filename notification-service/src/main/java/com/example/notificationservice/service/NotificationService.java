package com.example.notificationservice.service;

import com.example.notificationservice.event.PaymentStatusEvent;
import com.example.notificationservice.event.UserCreatedEvent;


public interface NotificationService {

    void saveUser(UserCreatedEvent event);

    void sendPaymentNotification(PaymentStatusEvent paymentStatusEvent);

}

