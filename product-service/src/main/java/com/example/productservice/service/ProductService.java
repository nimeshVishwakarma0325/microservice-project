package com.example.productservice.service;

import com.example.productservice.dto.request.CreateProductRequest;
import com.example.productservice.dto.response.ProductResponse;

import java.util.List;

public interface ProductService  {

    ProductResponse createProduct(CreateProductRequest request);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    ProductResponse updateProducts(Long id, CreateProductRequest request);

    void deleteProduct(Long id);

    boolean checkStock(Long productId, Integer quantity);

    void reduceStock(Long productId, Integer quantity);

    void addStock(Long productId, Integer quantity);

    void releaseStock(Long productId, Integer quantity);

}
