package com.example.orderservice.dto.response;

import java.util.List;

public record OrderResponse(

     Long id,
     Long userId,
     Double totalPrice,
     String status,
     List<OrderItemResponse> items

) {
}
