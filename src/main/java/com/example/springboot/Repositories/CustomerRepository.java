package com.example.springboot.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.springboot.entities.customer;

public interface CustomerRepository extends JpaRepository<customer, Long> {
    java.util.Optional<customer> findByEmail(String email);
}
