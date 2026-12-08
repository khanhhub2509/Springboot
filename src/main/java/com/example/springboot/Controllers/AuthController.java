package com.example.springboot.Controllers;


import com.example.springboot.Repositories.AdminRepository;
import com.example.springboot.Utils.JwtUtil;
import com.example.springboot.entities.admin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping({"/api/admin/auth", "/auth"})
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> accountRegister){
        String email = accountRegister.get("email");
        String password = accountRegister.get("password");

        if (adminRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body("Email đã tồn tại");
        }

        admin newAdmin = new admin();
        newAdmin.setEmail(email);
        newAdmin.setPassword(passwordEncoder.encode(password));
        adminRepository.save(newAdmin);
        return ResponseEntity.ok("Đăng ký thành công");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> account){
        String email = account.get("email");
        String password = account.get("password");

        Optional<admin> optionalAdmin = adminRepository.findByEmail(email);
        //Kiểm tra tồn tài không
        if(optionalAdmin.isPresent() && isValidPassword(password, optionalAdmin.get())){
            String token = jwtUtil.generateToken(email, "ADMIN", "ADMIN");

            return ResponseEntity.ok(Map.of("message", "Đăng nhập thành công", "token", token,
                    "role", "ADMIN", "admin", adminResponse(optionalAdmin.get())));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Tài khoản sai");
    }


    private boolean isValidPassword(String password, admin existingAdmin) {
        String storedPassword = existingAdmin.getPassword();

        if (passwordEncoder.matches(password, storedPassword)) {
            return true;
        }

        // Chuyển các tài khoản được tạo trước khi dùng BCrypt sang mật khẩu mã hóa.
        if (password.equals(storedPassword)) {
            existingAdmin.setPassword(passwordEncoder.encode(password));
            adminRepository.save(existingAdmin);
            return true;
        }

        return false;
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() { return ResponseEntity.noContent().build(); }

    @GetMapping({"/me", "/personal"})
    public ResponseEntity<?> getCurrentAdmin(org.springframework.security.core.Authentication authentication) {
        return adminRepository.findByEmail(authentication.getName())
                .<ResponseEntity<?>>map(admin -> ResponseEntity.ok(adminResponse(admin)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy tài khoản quản trị")));
    }

    private Map<String, Object> adminResponse(admin account) {
        return Map.of("id", account.getId(), "email", account.getEmail(),
                "fullName", account.getFullName() == null ? "" : account.getFullName(), "role", "ADMIN");
    }
}
