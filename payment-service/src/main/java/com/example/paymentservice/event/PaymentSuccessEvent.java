package com.example.paymentservice.event;

public record PaymentSuccessEvent(
        Long orderId,
        Long paymentId,
        Double amount
) {
}
