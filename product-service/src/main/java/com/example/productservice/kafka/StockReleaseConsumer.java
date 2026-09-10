package com.example.productservice.kafka;

import com.example.productservice.entity.Product;
import com.example.productservice.event.OrderItemEvent;
import com.example.productservice.event.StockReleaseEvent;
import com.example.productservice.event.StockReservedEvent;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.service.ProductService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class StockReleaseConsumer {

    private final ProductRepository productRepository;

    public StockReleaseConsumer( ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @KafkaListener(
            topics = "stock-release",
            groupId = "product-stock-release-group",
            containerFactory = "stockReleaseKafkaListenerContainerFactory"

    )
    public void consumeStockReleaseEvent(
            StockReleaseEvent releaseEvent) {

        System.out.println("=================================");
        System.out.println(">>> StockReleaseEvent received!");

        System.out.println(
                "Order ID: " + releaseEvent.orderId()
        );

        System.out.println(
                "Items: " + releaseEvent.items()
        );

        // Loop through all items
        for (OrderItemEvent item : releaseEvent.items()) {

            System.out.println(
                    "Product ID: " + item.productId()
            );

            System.out.println(
                    "Quantity to release: " + item.quantity()
            );

            // Find product
            Product product = productRepository
                    .findById(item.productId())
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Product not found with id "
                                            + item.productId()
                            )
                    );

            // Increase available stock
            product.setAvailableStock(
                    product.getAvailableStock()
                            + item.quantity()
            );

            productRepository.save(product);

            System.out.println(
                    ">>> Stock released for Product ID: "
                            + item.productId()
            );

            System.out.println(
                    ">>> New available stock: "
                            + product.getAvailableStock()
            );
        }

        System.out.println(
                ">>> StockReleaseEvent processed successfully!"
        );

        System.out.println("=================================");

    }
}
