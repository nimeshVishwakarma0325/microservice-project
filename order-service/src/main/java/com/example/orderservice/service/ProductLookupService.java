package com.example.orderservice.service;

import com.example.orderservice.dto.ProductResponse;

public interface ProductLookupService {

    ProductResponse getProduct(Long productId);

    Boolean checkStock(Long productId, Integer quantity);

    void reduceStock(Long productId, Integer quantity);


}