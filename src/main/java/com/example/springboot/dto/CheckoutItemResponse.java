package com.example.springboot.dto;

public record CheckoutItemResponse(Long productId, String name, int quantity, double unitPrice, double lineTotal) {}
