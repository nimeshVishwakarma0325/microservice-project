package com.example.orderservice.event;

public record PaymentStatusEvent(
        Long orderId,
        Long paymentId,
        Long userId,
        Double amount,
        String status,
        String message
) {
}
