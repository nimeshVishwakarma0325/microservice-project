package com.example.orderservice.dto.request;

public record StockRequest(
        Long productId,
        Integer quantity,
        String orderNumber
) {
}