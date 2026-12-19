package com.example.springboot.Repositories;

import com.example.springboot.entities.book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<book, Long> {
    // MariaDB supports `FOR UPDATE`, but not Hibernate's generated `FOR UPDATE OF alias` form.
    @Query(value = "SELECT b.* FROM book b WHERE b.id = :id FOR UPDATE", nativeQuery = true)
    Optional<book> findByIdForCheckout(@Param("id") Long id);
}
