package com.example.springboot.dto;

import java.util.List;

public record CheckoutRequest(String shippingAddress, String phone, Long paymentMethodId, List<CheckoutItemRequest> items) {}
