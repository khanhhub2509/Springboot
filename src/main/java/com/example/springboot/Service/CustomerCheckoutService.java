package com.example.springboot.Service;

import com.example.springboot.Repositories.BookRepository;
import com.example.springboot.Repositories.CustomerRepository;
import com.example.springboot.Repositories.OrderRepository;
import com.example.springboot.Repositories.PaymentMethodRepository;
import com.example.springboot.dto.CheckoutItemRequest;
import com.example.springboot.dto.CheckoutItemResponse;
import com.example.springboot.dto.CheckoutRequest;
import com.example.springboot.dto.CheckoutResponse;
import com.example.springboot.entities.book;
import com.example.springboot.entities.customer;
import com.example.springboot.entities.order;
import com.example.springboot.entities.order_detail;
import com.example.springboot.entities.payment_method;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CustomerCheckoutService {
    private final CustomerRepository customers;
    private final BookRepository books;
    private final PaymentMethodRepository paymentMethods;
    private final OrderRepository orders;

    public CustomerCheckoutService(CustomerRepository customers, BookRepository books, PaymentMethodRepository paymentMethods,
                                   OrderRepository orders) {
        this.customers = customers;
        this.books = books;
        this.paymentMethods = paymentMethods;
        this.orders = orders;
    }

    @Transactional
    public CheckoutResponse checkout(Authentication authentication, CheckoutRequest request) {
        if (authentication == null || authentication.getName() == null)
            throw new IllegalStateException("Bạn cần đăng nhập để đặt hàng");
        if (request == null || blank(request.shippingAddress()) || blank(request.phone()) || request.paymentMethodId() == null)
            throw new IllegalArgumentException("Địa chỉ, số điện thoại và phương thức thanh toán là bắt buộc");
        if (request.items() == null || request.items().isEmpty())
            throw new IllegalArgumentException("Giỏ hàng đang trống");
        Set<Long> productIds = new HashSet<>();
        for (CheckoutItemRequest item : request.items()) {
            if (item == null || item.productId() == null || item.quantity() == null || item.quantity() < 1)
                throw new IllegalArgumentException("Sản phẩm và số lượng phải hợp lệ");
            if (!productIds.add(item.productId()))
                throw new IllegalArgumentException("Mỗi sách chỉ được gửi một lần khi đặt hàng");
        }
        customer customer = customers.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Chỉ tài khoản khách hàng mới có thể đặt hàng"));
        payment_method payment = paymentMethods.findById(request.paymentMethodId()).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phương thức thanh toán"));
        String shippingAddress = request.shippingAddress().trim();
        String phone = request.phone().trim();
        // Keep the customer's contact details current while storing an immutable copy on this order.
        customer.setAddress(shippingAddress);
        customer.setPhone(phone);
        customers.save(customer);
        order order = new order();
        order.setCustomer(customer);
        order.setPaymentMethod(payment);
        order.setOrderDate(Date.valueOf(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))));
        order.setStatus("Chờ xác nhận");
        order.setShippingAddress(shippingAddress);
        order.setPhone(phone);
        List<CheckoutItemResponse> responseItems = new ArrayList<>();
        double total = 0;
        for (CheckoutItemRequest requested : request.items()) {
            book book = books.findByIdForCheckout(requested.productId()).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sách trong giỏ hàng"));
            if (book.getQuantity() == null || book.getQuantity() < requested.quantity())
                throw new IllegalArgumentException("Số lượng sách trong kho không đủ: " + book.getBookName());
            double price = book.getPrice();
            order_detail detail = new order_detail();
            detail.setOrder(order);
            detail.setBook(book);
            detail.setQuantity(requested.quantity());
            detail.setPrice(price);
            order.getOrderDetails().add(detail);
            book.setQuantity(book.getQuantity() - requested.quantity());
            double lineTotal = price * requested.quantity();
            total += lineTotal;
            responseItems.add(new CheckoutItemResponse(book.getId(), book.getBookName(), requested.quantity(), price, lineTotal));
        }
        order.setTotalAmount(total);
        order saved = orders.saveAndFlush(order);
        return new CheckoutResponse(saved.getId(), saved.getOrderDate().toString(), total, saved.getStatus(), saved.getShippingAddress(), saved.getPhone(), responseItems);
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
