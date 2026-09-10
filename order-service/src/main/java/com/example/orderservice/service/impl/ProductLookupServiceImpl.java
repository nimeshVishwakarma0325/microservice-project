package com.example.orderservice.service.impl;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.ProductResponse;
import com.example.orderservice.exception.InsufficientStockException;
import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.exception.ProductServiceException;
import com.example.orderservice.service.ProductLookupService;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

@Service
public class ProductLookupServiceImpl implements ProductLookupService {

    private final ProductClient productClient;

    public ProductLookupServiceImpl(ProductClient productClient) {
        this.productClient = productClient;
    }

    @Override
    @CircuitBreaker(
            name = "productService",
            fallbackMethod = "productServiceFallback"
    )

    public ProductResponse getProduct(Long productId) {

        try{

            return productClient.getProductById(productId);   // | if Product service return 404

        }catch (FeignException.NotFound e){      // | feign will make it Feign Exception
            throw new ProductNotFoundException(   //  | we will convert it from feignException into ProductNotFoundException
                    // If the actual problem is that the product is missing, let the same exception propagate further.
                    "Product not found with ID " + productId
            );
        }
    }
    public ProductResponse productServiceFallback(
            Long productId,
            Throwable throwable
    ) {
        if (throwable instanceof ProductNotFoundException) {
            throw (ProductNotFoundException) throwable;
        }

        throw new ProductServiceException(
                "Product service is currently unavailable, Please try again later.",
                throwable
        );
    }

    //      Check Stock to product Service
    @Override
    @CircuitBreaker(
            name="productService",
            fallbackMethod = "checkStockFallback"
    )
    public Boolean checkStock(Long productId, Integer quantity) {
        try {

            return productClient.checkStock(productId, quantity);

        } catch (FeignException.NotFound e) {

            throw new ProductNotFoundException(
                    "Product not found with ID " + productId
            );
        }
    }

    public boolean checkStockFallback(
            Long productId,
            Integer quantity,
            Throwable throwable
    ) {

        if (throwable instanceof ProductNotFoundException) {
            throw (ProductNotFoundException) throwable;
        }

        throw new ProductServiceException(
                "Product service is currently unavailable, Please try again later.",
                throwable
        );
    }

    //   Reduce Stock
    @Override
    @CircuitBreaker(
            name="productService",
            fallbackMethod = "reduceStockFallback"
    )
    public void reduceStock(Long productId, Integer quantity) {
        try{
            productClient.reduceStock(productId, quantity);


        }catch(FeignException.NotFound e){
            throw new ProductNotFoundException(
                    "Product not found with ID " + productId
            );
        }
        catch (FeignException.Conflict e){

            throw new InsufficientStockException(
                    "Insufficient stock for product ID " + productId
            );
        }
    }

    public void reduceStockFallback(
            Long productId,
            Integer quantity,
            Throwable throwable
    ){
        if (throwable instanceof ProductNotFoundException) {
            throw (ProductNotFoundException) throwable;
        }

        if (throwable instanceof InsufficientStockException) {
            throw (InsufficientStockException) throwable;
        }

        throw new ProductServiceException(
                "Product service is currently unavailable, Please try again later.",
                throwable
        );
    }



}