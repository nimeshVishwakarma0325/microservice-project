package com.example.orderservice.event;

import java.util.List;

public record StockReleaseEvent(
        Long orderId,
        List<OrderItemEvent> items
) {}