package com.example.orderservice.event;

public record PaymentFailedEvent(
        Long orderId,
        Long paymentId,
        Double amount,
        String reason
) {
}
