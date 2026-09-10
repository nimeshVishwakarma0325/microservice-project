package com.example.orderservice.service.impl;


import com.example.orderservice.client.UserClient;
import com.example.orderservice.dto.ProductResponse;
import com.example.orderservice.dto.UserResponse;
import com.example.orderservice.dto.request.CreateOrderRequest;
import com.example.orderservice.dto.request.OrderItemRequest;
import com.example.orderservice.dto.response.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.event.OrderCreatedEvent;
import com.example.orderservice.event.OrderItemEvent;
import com.example.orderservice.exception.InsufficientStockException;
import com.example.orderservice.exception.UserNotFoundException;
import com.example.orderservice.kafka.OrderEventProducer;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.service.OrderService;
import com.example.orderservice.service.ProductLookupService;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final UserClient userClient;
    private final ProductLookupService productLookupService;
    private final OrderEventProducer orderEventProducer;

    public OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper, UserClient userClient, ProductLookupService productLookupService, OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.userClient = userClient;
        this.productLookupService = productLookupService;
        this.orderEventProducer = orderEventProducer;
    }


    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        //validate user
        try{

            UserResponse user = userClient.getUserById(request.userId());

        }catch (FeignException.NotFound e){

            throw new UserNotFoundException(
                    "User not found with id " + request.userId()
            );
        }

        // create order
        Order order = Order.builder()
                .userId(request.userId())
                .totalPrice(0.0)
                .status("PENDING")
                .build();

        List<OrderItem> items = new ArrayList<>();

        double totalPrice = 0.0;

        // Validate Products and Check Stock
        for(OrderItemRequest itemRequest : request.items()) {

            // Get product through productLookupService (Circuit Breaker)
            ProductResponse product =
                    productLookupService.getProduct(itemRequest.productId());

            // Check stock through Product Service
            boolean stockAvailable =
                    productLookupService.checkStock(
                            itemRequest.productId(),
                            itemRequest.quantity()
                    );

            if (!stockAvailable) {
                throw new InsufficientStockException(
                        "Insufficient quantity for product: "
                                + product.getName()
                                + ". Available: "
                                + product.getAvailableStock()
                                + ", Requested: "
                                + itemRequest.quantity()
                );
            }

//            Calculate Total price
            double itemTotal = product.getPrice() * itemRequest.quantity();

            totalPrice += itemTotal;

            // Create OrderItem
            OrderItem orderItem = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemRequest.quantity())
                    .price(product.getPrice())
                    .order(order)
                    .build();

            items.add(orderItem);

        }

        // ser order information
            order.setItems(items);
            order.setTotalPrice(totalPrice);

        // save order
        Order storedOrder = orderRepository.save(order);

//        Kafka Event
        OrderCreatedEvent orderEvent = new OrderCreatedEvent(
                storedOrder.getId(),
                storedOrder.getUserId(),
                storedOrder.getTotalPrice(),
                storedOrder.getItems().stream()
                        .map(item -> new OrderItemEvent(
                                item.getProductId(),
                                item.getQuantity(),
                                item.getPrice()
                        )).toList()

        );

        // Publish Event to Kafka
        orderEventProducer.sendOrderCreatedEvent(orderEvent);

        return orderMapper.toResponse(storedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order Not Found with id "+id));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    public OrderResponse updateOrder(Long id, CreateOrderRequest request) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order Not Found with id "+id));
        order.setUserId(request.userId());
        order.getItems().clear();

        List<OrderItem> items = new ArrayList<>();

        double totalPrice = 0.0;

        for(OrderItemRequest itemRequest : request.items()){

//            ProductResponse product = productClient.getProductById(itemRequest.productId());

            // Circuit Breaker
            ProductResponse product =
                    productLookupService.getProduct(itemRequest.productId());

            double itemTotal = product.getPrice() * itemRequest.quantity();

            totalPrice += itemTotal;

            OrderItem orderItem = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemRequest.quantity())
                    .price(product.getPrice())
                    .order(order)
                    .build();

            items.add(orderItem);

        }

        order.getItems().addAll(items);
        order.setTotalPrice(totalPrice);

        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toResponse(updatedOrder);
    }

    @Override
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order Not Found with id "+id));
        orderRepository.delete(order);
    }

    @Override
    public void testFeign() {

        UserResponse user = userClient.getUserById(2L);
        System.out.println(user.getName());
        System.out.println(user.getEmail());
//        System.out.println(user.getPhone());
    }


}
