package com.example.orderservice.event;

import java.util.List;

public record StockReservedEvent(
        Long orderId,
        List<OrderItemEvent> items
) {
}
