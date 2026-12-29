package com.example.springboot.Controllers;

import com.example.springboot.Repositories.CustomerRepository;
import com.example.springboot.Utils.JwtUtil;
import com.example.springboot.entities.customer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping({"/api/customer/auth", "/customer"})
@CrossOrigin(origins = "*")
public class CustomerAuthController {
    private final CustomerRepository customerRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public CustomerAuthController(CustomerRepository customerRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String fullName = request.get("fullName");
        if (email == null || email.isBlank() || password == null || password.length() < 6 || fullName == null || fullName.isBlank())
            return ResponseEntity.badRequest().body(Map.of("message", "Họ tên, email và mật khẩu tối thiểu 6 ký tự là bắt buộc"));
        email = email.trim().toLowerCase();
        if (customerRepository.findByEmail(email).isPresent())
            return ResponseEntity.badRequest().body(Map.of("message", "Email đã được sử dụng"));
        customer account = new customer();
        account.setFullName(fullName.trim());
        account.setEmail(email);
        account.setPassword(passwordEncoder.encode(password));
        account.setPhone(request.get("phone"));
        account.setAddress(request.get("address"));
        return ResponseEntity.status(HttpStatus.CREATED).body(customerResponse(customerRepository.save(account)));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        if (email == null || password == null)
            return ResponseEntity.badRequest().body(Map.of("message", "Email và mật khẩu là bắt buộc"));
        Optional<customer> optionalCustomer = customerRepository.findByEmail(email.trim().toLowerCase());
        if (optionalCustomer.isEmpty())
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Email hoặc mật khẩu không đúng"));
        customer account = optionalCustomer.get();
        if (!passwordEncoder.matches(password, account.getPassword())) {
            if (!password.equals(account.getPassword()))
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Email hoặc mật khẩu không đúng"));
            account.setPassword(passwordEncoder.encode(password));
            customerRepository.save(account);
        }
        return ResponseEntity.ok(Map.of("token", jwtUtil.generateToken(account.getEmail(), "USER", "CUSTOMER"), "user", customerResponse(account), "role", "USER"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(org.springframework.security.core.Authentication authentication) {
        return customerRepository.findByEmail(authentication.getName()).<ResponseEntity<?>>map(account -> ResponseEntity.ok(customerResponse(account))).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy tài khoản khách hàng")));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(org.springframework.security.core.Authentication authentication, @RequestBody Map<String, String> request) {
        return customerRepository.findByEmail(authentication.getName()).<ResponseEntity<?>>map(account -> {
            String fullName = request.get("fullName");
            if (fullName != null && !fullName.isBlank()) account.setFullName(fullName.trim());
            if (request.containsKey("phone")) account.setPhone(request.get("phone"));
            if (request.containsKey("address")) account.setAddress(request.get("address"));
            return ResponseEntity.ok(customerResponse(customerRepository.save(account)));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy tài khoản khách hàng")));
    }

    private Map<String, Object> customerResponse(customer account) {
        return Map.of("id", account.getId(), "fullName", account.getFullName(), "email", account.getEmail(), "phone", account.getPhone() == null ? "" : account.getPhone(), "address", account.getAddress() == null ? "" : account.getAddress(), "role", "USER");
    }
}
