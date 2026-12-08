package com.example.springboot.Utils;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //Lấy header authorization
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String email = null;

        //Kiểm tra header có chưa token chuẩn không
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                email = jwtUtil.extractEmail(token);
            } catch (Exception e) {
                System.out.println("Lỗi token");
            }
        }

        //Kiểm tra có email chưa Spring Secure chưa ghi nhận đăng nhập
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.validateToken(token)) {
                String role;
                String audience;
                try {
                    role = jwtUtil.extractRole(token);
                    audience = jwtUtil.extractAudience(token);
                } catch (Exception exception) {
                    role = null;
                    audience = null;
                }
                boolean isAdminToken = "ADMIN".equals(role) && "ADMIN".equals(audience);
                boolean isCustomerToken = "USER".equals(role) && "CUSTOMER".equals(audience);
                List<SimpleGrantedAuthority> authorities = isAdminToken ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                        : isCustomerToken ? List.of(new SimpleGrantedAuthority("ROLE_USER")) : List.of();
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(email, null, authorities);
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                //đăng ký cho admin vào hệ thống
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }
        //Cho phép đi tiếp vào trong hệ thống
        filterChain.doFilter(request, response);
    }
}
