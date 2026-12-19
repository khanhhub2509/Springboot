package com.example.springboot.Service;

import com.example.springboot.Repositories.OrderRepository;
import com.example.springboot.dto.OrderDetailResponse;
import com.example.springboot.entities.order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderStatusService {
    private final OrderRepository orderRepository;
    private final OrderDetailQueryService orderDetailQueryService;

    public OrderStatusService(OrderRepository orderRepository, OrderDetailQueryService orderDetailQueryService) {
        this.orderRepository = orderRepository;
        this.orderDetailQueryService = orderDetailQueryService;
    }

    @Transactional
    public OrderDetailResponse advanceStatus(Long id) {
        order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng " + id));
        String currentStatus = order.getStatus();
        if (currentStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trạng thái đơn hàng không hợp lệ");
        }
        String nextStatus = switch (currentStatus) {
            case "Chờ xác nhận" -> "Đã xác nhận";
            case "Đã xác nhận" -> "Đang giao";
            case "Đang giao" -> "Hoàn thành";
            case "Hoàn thành", "Đã hủy" -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Đơn hàng ở trạng thái hiện tại không thể cập nhật tiếp");
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trạng thái đơn hàng không hợp lệ");
        };
        order.setStatus(nextStatus);
        orderRepository.save(order);
        return orderDetailQueryService.getOrderDetail(id);
    }

    @Transactional
    public OrderDetailResponse cancelOrder(Long id) {
        order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng " + id));
        if ("Hoàn thành".equals(order.getStatus()) || "Đã hủy".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn hàng ở trạng thái hiện tại không thể hủy");
        }
        order.setStatus("Đã hủy");
        orderRepository.save(order);
        return orderDetailQueryService.getOrderDetail(id);
    }
}
