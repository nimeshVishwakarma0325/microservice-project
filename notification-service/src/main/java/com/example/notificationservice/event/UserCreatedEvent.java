package com.example.notificationservice.event;

public record UserCreatedEvent(
        Long userId,
        String email,
        String name,
        String mobileNumber
) {
}