package com.example.orderservice.event;

import java.util.List;

public record OrderCreatedEvent(
        Long orderId,
        Long userId,
        Double totalAmount,
        List<OrderItemEvent> items
) {
}