package com.example.paymentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @NotNull
        Long orderId,

        @NotNull
        Long userId,

        @NotNull
        @Positive
        Double amount
) {
}
