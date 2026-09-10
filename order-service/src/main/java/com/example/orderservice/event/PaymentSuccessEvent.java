package com.example.orderservice.event;

public record PaymentSuccessEvent(
        Long orderId,
        Long paymentId,
        Double amount
) {
}