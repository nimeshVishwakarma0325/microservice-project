package com.example.orderservice.event;

public record OrderItemEvent(
        Long productId,
        Integer quantity,
        Double price
) {
}