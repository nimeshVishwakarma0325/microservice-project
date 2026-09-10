package com.example.orderservice.client;

import com.example.orderservice.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "product-service"
//        url = "http://localhost:8082"   // here we are removing hardcoded service url due to implementation of Eureka server
)
public interface ProductClient {

    // Inventory Related
    @GetMapping("/products/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);

    @GetMapping("/products/{productId}/stock/check")
    boolean checkStock(
            @PathVariable("productId") Long productId,
            @RequestParam("quantity") Integer quantity
    );

    @PutMapping("/products/{productId}/stock/reduce")
    void reduceStock(
            @PathVariable("productId") Long productId,
            @RequestParam("quantity") Integer quantity
    );

}
