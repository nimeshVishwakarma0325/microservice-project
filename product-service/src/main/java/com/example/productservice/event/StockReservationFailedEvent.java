package com.example.productservice.event;

public record StockReservationFailedEvent(
        Long orderId,
        String reason
) {
}
