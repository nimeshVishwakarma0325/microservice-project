package com.example.notificationservice.service.impl;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.entity.NotificationUser;
import com.example.notificationservice.event.PaymentStatusEvent;
import com.example.notificationservice.event.UserCreatedEvent;
import com.example.notificationservice.repository.NotificationRepository;
import com.example.notificationservice.repository.NotificationUserRepository;
import com.example.notificationservice.service.EmailService;
import com.example.notificationservice.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final EmailService emailService;
    private final NotificationUserRepository
            notificationUserRepository;

    private final NotificationRepository
            notificationRepository;


    public NotificationServiceImpl(EmailService emailService, NotificationUserRepository notificationUserRepository, NotificationRepository notificationRepository) {
        this.emailService = emailService;
        this.notificationUserRepository = notificationUserRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void saveUser(UserCreatedEvent userCreatedEvent) {
        NotificationUser user =
            notificationUserRepository
                    .findByUserId(userCreatedEvent.userId())
                    .orElse(
                            new NotificationUser()
                    );

        user.setUserId(userCreatedEvent.userId());
        user.setEmail(userCreatedEvent.email());
        user.setName(userCreatedEvent.name());
        user.setMobileNumber(userCreatedEvent.mobileNumber());

        notificationUserRepository.save(user);
    }

    @Override
    public void sendPaymentNotification(
            PaymentStatusEvent paymentStatusEvent) {

        NotificationUser user =
                notificationUserRepository
                        .findByUserId(paymentStatusEvent.userId())
                        .orElse(null);

        if (user == null) {
            System.out.println(
                    "User not found: "
                            + paymentStatusEvent.userId()
            );

            return;
        }

        String email = user.getEmail();

        String type;

        String subject;

        String message;

        if ("SUCCESS".equalsIgnoreCase(paymentStatusEvent.status())) {

            type = "PAYMENT_SUCCESS";

            subject =
                    "Payment Successful - Order #"
                            + paymentStatusEvent.orderId();

            message =
                    "Hello "
                            + user.getName()
                            + ",\n\n"
                            + "Your payment was successful.\n\n"
                            + "Order ID: "
                            + paymentStatusEvent.orderId()
                            + "\n"
                            + "Payment ID: "
                            + paymentStatusEvent.paymentId()
                            + "\n"
                            + "Amount: ₹"
                            + paymentStatusEvent.amount()
                            + "\n\n"
                            + "Thank you for your purchase.";

        } else if ("FAILED".equalsIgnoreCase(paymentStatusEvent.status())) {

            type = "PAYMENT_FAILED";

            subject =
                    "Payment Failed - Order #"
                            + paymentStatusEvent.orderId();

            message =
                    "Hello "
                            + user.getName()
                            + ",\n\n"
                            + "Unfortunately, your payment failed.\n\n"
                            + "Order ID: "
                            + paymentStatusEvent.orderId()
                            + "\n"
                            + "Payment ID: "
                            + paymentStatusEvent.paymentId()
                            + "\n"
                            + "Amount: ₹"
                            + paymentStatusEvent.amount()
                            + "\n\n"
                            + "Please try again.";

        } else {

            return;
        }

        String channel = "EMAIL";

        boolean alreadySent =
                notificationRepository
                        .findByUserIdAndPaymentIdAndTypeAndChannel(
                                paymentStatusEvent.userId(),
                                paymentStatusEvent.paymentId(),
                                type,
                                channel
                        )
                        .isPresent();

        if (alreadySent) {

            System.out.println(
                    "Notification already sent for Payment ID: "
                            + paymentStatusEvent.paymentId()
            );

            return;
        }

        Notification notification =
                new Notification(
                        paymentStatusEvent.userId(),
                        paymentStatusEvent.orderId(),
                        paymentStatusEvent.paymentId(),
                        type,
                        channel,
                        "PENDING",
                        subject,
                        message
                );

        notification =
                notificationRepository.save(
                        notification
                );

        try {

            emailService.sendEmail(
                    email,
                    subject,
                    message
            );

            notification.setStatus("SENT");

            notification.setSentAt(
                    LocalDateTime.now()
            );

            notificationRepository.save(
                    notification
            );

        } catch (Exception e) {

            notification.setStatus("FAILED");

            notificationRepository.save(
                    notification
            );

            System.out.println(
                    "Email sending failed: "
                            + e.getMessage()
            );
        }

    }
}
