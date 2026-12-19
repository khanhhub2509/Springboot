package com.example.springboot.dto;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public record OrderDetailResponse(
        Long id,
        Date orderDate,
        String status,
        String paymentStatus,
        String paymentMethod,
        String shippingAddress,
        String shippingPhone,
        CustomerInfo customer,
        List<OrderItemInfo> items,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal discount,
        BigDecimal totalAmount
) {
    public record CustomerInfo(Long id, String fullName, String phone, String email, String address) { }

    public record OrderItemInfo(
            Long id,
            Long bookId,
            String bookName,
            String image,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal lineTotal
    ) { }
}
