package com.example.orderservice.service;

import com.example.orderservice.dto.request.CreateOrderRequest;
import com.example.orderservice.dto.response.OrderResponse;

import java.util.List;


public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrderById(Long id);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrder(
            Long id,
            CreateOrderRequest request
    );

    void deleteOrder(Long id);

    // OpenFeign Testing
    void testFeign();


}
