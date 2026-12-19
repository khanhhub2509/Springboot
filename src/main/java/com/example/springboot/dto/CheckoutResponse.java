package com.example.springboot.dto;

import java.util.List;

public record CheckoutResponse(Long orderId, String orderDate, double totalAmount, String status,
                               String shippingAddress, String phone, List<CheckoutItemResponse> items) {}
