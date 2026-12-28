package com.example.springboot.Configs;

import com.example.springboot.Utils.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
public class SecureConfig {
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity)  throws Exception {
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configure(httpSecurity))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth ->
                    auth.requestMatchers(HttpMethod.GET,
                            "/actuator/health", "/uploads/**", "/books/**", "/categories/**",
                            "/publishers/**", "/authors/**", "/payment-methods/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/admin/auth/login", "/auth/login", "/api/customer/auth/register", "/api/customer/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/admin/auth/register", "/auth/register").hasRole("ADMIN")
                        .requestMatchers("/api/admin/auth/**", "/auth/**", "/admins/**", "/customers/**").hasRole("ADMIN")
                        // Customer APIs verify the signed JWT here; the services then verify that
                        // its email belongs to a customer. This avoids rejecting a valid customer
                        // token merely because its authority claim has a different representation.
                        .requestMatchers("/api/customer/auth/**", "/orders/checkout", "/api/customer/orders/**").authenticated()
                        .requestMatchers("/orders/**", "/order-details/**", "/carts/**", "/cart-details/**").hasRole("ADMIN")
                        .requestMatchers("/books/**", "/categories/**", "/publishers/**", "/authors/**", "/payment-methods/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return httpSecurity.build();
    }
}
