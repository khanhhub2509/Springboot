package com.example.springboot.Service;

import com.example.springboot.Repositories.OrderRepository;
import com.example.springboot.dto.OrderDetailResponse;
import com.example.springboot.entities.book;
import com.example.springboot.entities.customer;
import com.example.springboot.entities.order;
import com.example.springboot.entities.order_detail;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderDetailQueryService {
    private final OrderRepository orderRepository;

    public OrderDetailQueryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(Long id) {
        order order = orderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng " + id));

        List<OrderDetailResponse.OrderItemInfo> items = order.getOrderDetails().stream()
                .map(this::toItem)
                .toList();
        BigDecimal subtotal = items.stream()
                .map(OrderDetailResponse.OrderItemInfo::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        customer customer = order.getCustomer();

        return new OrderDetailResponse(
                order.getId(), order.getOrderDate(), order.getStatus(), null,
                order.getPaymentMethod() == null ? null : order.getPaymentMethod().getName(),
                order.getShippingAddress(), order.getPhone(),
                customer == null ? null : new OrderDetailResponse.CustomerInfo(
                        customer.getId(), customer.getFullName(), customer.getPhone(), customer.getEmail(), customer.getAddress()),
                items, subtotal, BigDecimal.ZERO, BigDecimal.ZERO,
                order.getTotalAmount() == null ? subtotal : BigDecimal.valueOf(order.getTotalAmount())
        );
    }

    private OrderDetailResponse.OrderItemInfo toItem(order_detail detail) {
        book book = detail.getBook();
        BigDecimal unitPrice = BigDecimal.valueOf(detail.getPrice());
        int quantity = detail.getQuantity() == null ? 0 : detail.getQuantity();
        return new OrderDetailResponse.OrderItemInfo(
                detail.getId(), book == null ? null : book.getId(), book == null ? null : book.getBookName(),
                book == null ? null : book.getImage(), unitPrice, quantity,
                unitPrice.multiply(BigDecimal.valueOf(quantity))
        );
    }
}
