package com.example.paymentservice.event;

public record PaymentFailedEvent(
        Long orderId,
        Long paymentId,
        Double amount,
        String reason

        ) {
}
