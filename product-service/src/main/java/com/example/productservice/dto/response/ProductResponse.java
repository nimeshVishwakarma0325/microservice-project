package com.example.productservice.dto.response;

public record ProductResponse(
        Long id,
        String name,
        String description,
        Double price,
        String category,
        Integer availableStock

) {
}
