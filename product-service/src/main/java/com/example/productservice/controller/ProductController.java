package com.example.productservice.controller;

import com.example.productservice.dto.request.CreateProductRequest;
import com.example.productservice.dto.response.ProductResponse;
import com.example.productservice.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(){
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id){
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createPost(@Valid @RequestBody CreateProductRequest request){
        return ResponseEntity.ok(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @Valid @RequestBody CreateProductRequest request){
        return ResponseEntity.ok(productService.updateProducts(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct (@PathVariable Long id){
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // Inventory Management
    // Check whether requested quantity is available
    @GetMapping("/{productId}/stock/check")
    public ResponseEntity<Boolean> checkStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        boolean available = productService.checkStock(productId, quantity);

        return ResponseEntity.ok(available);
    }


    // Reduce available stock
    @PutMapping("/{productId}/stock/reduce")
    public ResponseEntity<String> reduceStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        productService.reduceStock(productId, quantity);

        return ResponseEntity.ok("Stock reduced successfully");
    }


    // Add new stock to existing stock
    @PutMapping("/{productId}/stock/add")
    public ResponseEntity<String> addStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        productService.addStock(productId, quantity);

        return ResponseEntity.ok("Stock added successfully");
    }


    // Release previously reserved stock
    @PutMapping("/{productId}/stock/release")
    public ResponseEntity<String> releaseStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        productService.releaseStock(productId, quantity);

        return ResponseEntity.ok("Stock released successfully");
    }
}
