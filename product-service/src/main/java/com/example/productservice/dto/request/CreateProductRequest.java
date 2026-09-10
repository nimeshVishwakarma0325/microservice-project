package com.example.productservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateProductRequest(
        @NotBlank(message = "Name is required!")
        String name,

        String description,

        @NotNull(message = "Price is required!")
        @Positive(message = "Price must be greater than 0")
        Double price,

        @NotBlank(message = "Category is required!")
        String category,

        @NotNull(message = "Available stock is required!")
        @Positive(message = "Available stock must be greater than 0")
        Integer availableStock

) {

}
