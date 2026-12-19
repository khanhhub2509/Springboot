package com.example.springboot.Service;

import com.example.springboot.Repositories.CustomerRepository;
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

import java.util.List;

@Service
public class CustomerOrderService {
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final OrderDetailQueryService orderDetails;

    public CustomerOrderService(CustomerRepository customers, OrderRepository orders, OrderDetailQueryService orderDetails) {
        this.customers = customers;
        this.orders = orders;
        this.orderDetails = orderDetails;
    }

    @Transactional(readOnly = true)
    public List<OrderDetailResponse> getMyOrders(String email) {
        customer customer = customerFor(email);
        return orders.findDetailedByCustomerId(customer.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getMyOrder(String email, Long orderId) {
        customer customer = customerFor(email);
        order order = orders.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        if (order.getCustomer() == null || !customer.getId().equals(order.getCustomer().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng");
        }
        return orderDetails.getOrderDetail(orderId);
    }

    @Transactional
    public OrderDetailResponse cancelMyOrder(String email, Long orderId) {
        customer customer = customerFor(email);
        order order = orders.findDetailedById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        if (order.getCustomer() == null || !customer.getId().equals(order.getCustomer().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng");
        }
        if (!("Chờ xác nhận".equals(order.getStatus()) || "PENDING".equals(order.getStatus()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ có thể hủy đơn đang chờ xác nhận");
        }
        for (order_detail detail : order.getOrderDetails()) {
            book book = detail.getBook();
            if (book != null && detail.getQuantity() != null) {
                book.setQuantity((book.getQuantity() == null ? 0 : book.getQuantity()) + detail.getQuantity());
            }
        }
        order.setStatus("Đã hủy");
        orders.save(order);
        return orderDetails.getOrderDetail(orderId);
    }

    private customer customerFor(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để xem đơn hàng");
        }
        return customers.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Không tìm thấy khách hàng"));
    }

    private OrderDetailResponse toResponse(order order) {
        return orderDetails.getOrderDetail(order.getId());
    }
}
