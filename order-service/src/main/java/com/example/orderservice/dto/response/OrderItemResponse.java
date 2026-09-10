package com.example.orderservice.dto.response;

public record OrderItemResponse(

        Long id,
        Long productId,
        String productName,
        Integer quantity,
        Double price

) {
}
