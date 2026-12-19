package com.example.springboot.Controllers;

import com.example.springboot.Service.CustomerOrderService;
import com.example.springboot.Service.CustomerCheckoutService;
import com.example.springboot.dto.CheckoutRequest;
import com.example.springboot.dto.CheckoutResponse;
import com.example.springboot.dto.OrderDetailResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/customer/orders")
public class CustomerOrderController {
    private final CustomerOrderService customerOrders;
    private final CustomerCheckoutService customerCheckout;

    public CustomerOrderController(CustomerOrderService customerOrders, CustomerCheckoutService customerCheckout) {
        this.customerOrders = customerOrders;
        this.customerCheckout = customerCheckout;
    }

    @PostMapping("/checkout")
    public CheckoutResponse checkout(Authentication authentication, @RequestBody CheckoutRequest request) {
        return customerCheckout.checkout(authentication, request);
    }

    @GetMapping
    public List<OrderDetailResponse> getMyOrders(Authentication authentication) {
        return customerOrders.getMyOrders(authentication == null ? null : authentication.getName());
    }

    @GetMapping("/{id}")
    public OrderDetailResponse getMyOrder(Authentication authentication, @PathVariable Long id) {
        return customerOrders.getMyOrder(authentication == null ? null : authentication.getName(), id);
    }

    @PutMapping("/{id}/cancel")
    public OrderDetailResponse cancelMyOrder(Authentication authentication, @PathVariable Long id) {
        return customerOrders.cancelMyOrder(authentication == null ? null : authentication.getName(), id);
    }
}
