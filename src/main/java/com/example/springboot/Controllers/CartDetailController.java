package com.example.springboot.Controllers;

import com.example.springboot.Service.CartDetailService;
import com.example.springboot.entities.cart_detail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/cart-details")
public class CartDetailController {
    @Autowired
    public CartDetailService cartDetailService;

    @GetMapping
    public List<cart_detail> getAllCartDetail() {
        return cartDetailService.getAllCartDetail();
    }

    @GetMapping("/{id}")
    public cart_detail getCartDetailById(@PathVariable Long id) {
        return cartDetailService.getCartDetailById(id);
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createCartDetail(@RequestBody cart_detail cartDetail) {
        cart_detail createdCartDetail = cartDetailService.createCartDetail(cartDetail);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Thêm sản phẩm vào giỏ hàng thành công",
                "cartDetail", createdCartDetail
        ));
    }

    @PutMapping("/{id}")
    public cart_detail updateCartDetail(@PathVariable Long id, @RequestBody cart_detail cartDetail) {
        return cartDetailService.updateCartDetail(cartDetail, id);
    }

    @DeleteMapping("/{id}")
    public void deleteCartDetail(@PathVariable Long id) {
        cartDetailService.deleteCartDetail(id);
        return;
    }
}
