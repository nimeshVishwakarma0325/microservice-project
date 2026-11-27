package com.example.notificationservice.repository;

import com.example.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByUserIdAndPaymentIdAndTypeAndChannel(
            Long userId,
            Long paymentId,
            String type,
            String channel
    );

}
