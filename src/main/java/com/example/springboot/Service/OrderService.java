package com.example.springboot.Service;

import com.example.springboot.Repositories.AdminRepository;
import com.example.springboot.Repositories.CustomerRepository;
import com.example.springboot.Repositories.OrderRepository;
import com.example.springboot.Repositories.PaymentMethodRepository;
import com.example.springboot.Repositories.BookRepository;
import com.example.springboot.entities.order;
import com.example.springboot.entities.order_detail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class OrderService {
    @Autowired
    public OrderRepository orderRepository;

    @Autowired
    public CustomerRepository customerRepository;

    @Autowired
    public AdminRepository adminRepository;

    @Autowired
    public PaymentMethodRepository paymentMethodRepository;

    @Autowired
    public BookRepository bookRepository;

    //Lấy toàn bộ order
    public List<order> getAllOrder() {
        return orderRepository.findAll();
    }

    //Lấy order theo id
    public order getOrderById(long id) {
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy"));
    }

    //Tạo order
    @Transactional
    public order createOrder(order order) {
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dữ liệu đơn hàng là bắt buộc");
        }
        if (order.getCustomer() == null || order.getCustomer().getId() == null
                || order.getAdmin() == null || order.getAdmin().getId() == null
                || order.getPaymentMethod() == null || order.getPaymentMethod().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu khách hàng, quản trị viên hoặc phương thức thanh toán");
        }
        if (order.getShippingAddress() == null || order.getShippingAddress().isBlank()
                || order.getPhone() == null || order.getPhone().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Địa chỉ nhận hàng và số điện thoại là bắt buộc");
        }
        if (order.getOrderDetails() == null || order.getOrderDetails().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn hàng phải có ít nhất một sản phẩm");
        }

        // Order dates follow Vietnam's calendar day, independent of server timezone.
        order.setOrderDate(Date.valueOf(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))));

        Long customerId = order.getCustomer().getId();
        Long adminId = order.getAdmin().getId();
        Long paymentId = order.getPaymentMethod().getId();
        order.setCustomer(customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Khong ton tai khach hang")));
        order.setAdmin(adminRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Khong ton tai admin")));
        order.setPaymentMethod(paymentMethodRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Khong ton tai phuong thuc thanh toan")));

        for (order_detail detail : order.getOrderDetails()) {
            if (detail.getBook() == null || detail.getBook().getId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chi tiết đơn hàng thiếu sách");
            }
            if (detail.getQuantity() == null || detail.getQuantity() <= 0 || detail.getPrice() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số lượng và giá của chi tiết đơn hàng phải lớn hơn 0");
            }
            detail.setBook(bookRepository.findById(detail.getBook().getId())
                    .orElseThrow(() -> new RuntimeException("Khong ton tai sach")));
            detail.setOrder(order);
        }
        return orderRepository.save(order);
    }

    //Update
    public order updateOrder(order order, Long id) {
        order existingOrder = getOrderById(id);
        Long customerId = order.getCustomer().getId();
        Long adminId = order.getAdmin().getId();
        Long paymentId = order.getPaymentMethod().getId();
        if (!customerRepository.existsById(customerId)) {
            throw new RuntimeException("Khong ton tai khach hang");
        }
        if (!adminRepository.existsById(adminId)) {
            throw new RuntimeException("Khong ton tai admin");
        }
        if (!paymentMethodRepository.existsById(paymentId)) {
            throw new RuntimeException("Khong ton tai phuong thuc thanh toan");
        }
        if (order.getOrderDate() != null) {
            existingOrder.setOrderDate(order.getOrderDate());
        }
        existingOrder.setTotalAmount(order.getTotalAmount());
        existingOrder.setStatus(order.getStatus());
        existingOrder.setAdmin(order.getAdmin());
        existingOrder.setCustomer(order.getCustomer());
        existingOrder.setPaymentMethod(order.getPaymentMethod());
        return orderRepository.save(existingOrder);
    }

    //delete
    public void deleteOrder(Long id){
        order existingOrder = getOrderById(id);
        orderRepository.delete(existingOrder);
        return;
    }
}
