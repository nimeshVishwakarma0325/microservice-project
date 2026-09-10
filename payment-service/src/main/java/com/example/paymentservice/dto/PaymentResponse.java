package com.example.paymentservice.dto;


public record PaymentResponse(
        Long id,
        Long orderId,
        Long userId,
        Double amount,
        String status

) {
}
