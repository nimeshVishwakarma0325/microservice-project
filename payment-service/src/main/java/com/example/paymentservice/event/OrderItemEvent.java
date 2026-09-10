package com.example.paymentservice.event;

public record OrderItemEvent(

        Long productId,
        Integer quantity,
        Double price

) {
}