package com.example.productservice.event;

import java.util.List;

public record StockReleaseEvent(
        Long orderId,
        List<OrderItemEvent> items
) {}