package com.example.paymentservice.event;

public record PaymentRequestEvent(
        Long orderId,
        Long userId,
        Double amount
) {
}
