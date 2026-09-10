package com.example.productservice.mapper;

import com.example.productservice.dto.request.CreateProductRequest;
import com.example.productservice.dto.response.ProductResponse;
import com.example.productservice.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(CreateProductRequest request){
        return Product
                .builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .category(request.category())
                .availableStock(0)
                .build();
    }

    public ProductResponse toResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getAvailableStock()
        );
    }
}
