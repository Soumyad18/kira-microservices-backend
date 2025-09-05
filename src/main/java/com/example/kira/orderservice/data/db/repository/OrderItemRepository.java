package com.example.kira.orderservice.data.db.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.kira.orderservice.data.db.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, String> {

}
