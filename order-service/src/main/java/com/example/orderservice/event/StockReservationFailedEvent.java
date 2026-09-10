package com.example.orderservice.event;

public record StockReservationFailedEvent(
        Long orderId,
        String reason
) {
}