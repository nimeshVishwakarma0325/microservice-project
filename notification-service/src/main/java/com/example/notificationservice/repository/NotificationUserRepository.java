package com.example.notificationservice.repository;

import com.example.notificationservice.entity.NotificationUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationUserRepository extends JpaRepository<NotificationUser, Long> {
    Optional<NotificationUser> findByUserId(Long userId);

}
