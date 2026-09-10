package com.example.paymentservice.event;

import java.util.List;

public record StockReservedEvent(
        Long orderId,
        Long userId,
        Double totalAmount,
        List<OrderItemEvent> items
) {
}
