package com.example.springboot.Repositories;


import com.example.springboot.entities.order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<order, Long> {
    @EntityGraph(attributePaths = {"customer", "paymentMethod", "orderDetails", "orderDetails.book"})
    @Query("select o from OrderEntity o where o.id = :id")
    Optional<order> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer", "paymentMethod", "orderDetails", "orderDetails.book"})
    @Query("select o from OrderEntity o where o.customer.id = :customerId order by o.orderDate desc, o.id desc")
    java.util.List<order> findDetailedByCustomerId(@Param("customerId") Long customerId);
}
