package com.example.innowisefourthprojectonspring.repository;

import com.example.innowisefourthprojectonspring.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
            SELECT o
            FROM Order o
            JOIN FETCH o.item
            JOIN FETCH o.user
            WHERE o.user.login = :login
            ORDER BY o.createdAt DESC
            """)
    List<Order> findByUserLoginOrderByCreatedAtDesc(@Param("login") String login);

    @Query("""
            SELECT o
            FROM Order o
            JOIN FETCH o.item
            JOIN FETCH o.user
            ORDER BY o.createdAt DESC
            """)
    List<Order> findAllOrdersOrderByCreatedAtDesc();
}