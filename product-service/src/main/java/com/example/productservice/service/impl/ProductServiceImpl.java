package com.example.productservice.service.impl;

import com.example.productservice.dto.request.CreateProductRequest;
import com.example.productservice.dto.response.ProductResponse;
import com.example.productservice.entity.Product;
import com.example.productservice.exception.InsufficientStockException;
import com.example.productservice.exception.InvalidQuantityException;
import com.example.productservice.exception.ProductNotFoundException;
import com.example.productservice.mapper.ProductMapper;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository
                .findAll()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository
                .findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product Not Found with id "+id
                        )
                );
        return productMapper.toResponse(product);
    }

    @Override
    public ProductResponse updateProducts(Long id, CreateProductRequest request) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product Not Found with id "+id));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(request.category());
        product.setAvailableStock(request.availableStock());
        Product UpdatedP = productRepository.save(product);
        return productMapper.toResponse(UpdatedP);
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product Not Found with id "+id));
        productRepository.delete(product);
    }


    // Inventory related methods
    @Override
    public boolean checkStock(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than 0"
            );
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + productId
                ));

        return product.getAvailableStock() >= quantity;
    }

    @Override
    @Transactional
    public void reduceStock(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than 0"
            );
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + productId
                ));

        if (product.getAvailableStock() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock for product id: " + productId
            );
        }

        product.setAvailableStock(
                product.getAvailableStock() - quantity
        );

        productRepository.save(product);
    }

    @Override
    @Transactional
    public void addStock(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than 0"
            );
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + productId
                ));

        product.setAvailableStock(
                product.getAvailableStock() + quantity
        );

        productRepository.save(product);
    }

    @Override
    @Transactional
    public void releaseStock(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than 0"
            );
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + productId
                ));

        product.setAvailableStock(
                product.getAvailableStock() + quantity
        );

        productRepository.save(product);
    }
}
