package com.example.springboot.Controllers;

import com.example.springboot.Service.OrderService;
import com.example.springboot.Service.OrderDetailQueryService;
import com.example.springboot.Service.OrderStatusService;
import com.example.springboot.dto.OrderDetailResponse;
import com.example.springboot.entities.order;
import com.example.springboot.Service.CustomerCheckoutService;
import com.example.springboot.dto.CheckoutRequest;
import com.example.springboot.dto.CheckoutResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/orders")
public class OrderController {
    @Autowired
    public OrderService orderService;

    @Autowired
    public OrderDetailQueryService orderDetailQueryService;

    @Autowired
    public OrderStatusService orderStatusService;

    @Autowired
    public CustomerCheckoutService customerCheckoutService;

    @PostMapping("/checkout")
    public CheckoutResponse checkout(org.springframework.security.core.Authentication authentication, @RequestBody CheckoutRequest request) {
        return customerCheckoutService.checkout(authentication, request);
    }

    @GetMapping
    public List<order> getAllOrder(){
        return orderService.getAllOrder();
    }

    @GetMapping("/{id}")
    public OrderDetailResponse getOrderById(@PathVariable Long id) {
        return orderDetailQueryService.getOrderDetail(id);
    }

    @PutMapping("/{id}/status/next")
    public OrderDetailResponse advanceOrderStatus(@PathVariable Long id) {
        return orderStatusService.advanceStatus(id);
    }

    @PutMapping("/{id}/cancel")
    public OrderDetailResponse cancelOrder(@PathVariable Long id) {
        return orderStatusService.cancelOrder(id);
    }

    @PostMapping("/create")
    public order createOrder(@RequestBody order order) {
        return orderService.createOrder(order);
    }

    @PutMapping("/{id}")
    public order updateOrder(@PathVariable Long id, @RequestBody order order) {
        return orderService.updateOrder(order, id);
    }

    @DeleteMapping("/{id}")
    public void deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return;
    }
}
