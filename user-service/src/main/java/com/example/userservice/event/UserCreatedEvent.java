package com.example.userservice.event;

public record UserCreatedEvent(
        Long userId,
        String email,
        String name,
        String mobileNumber
) {
}