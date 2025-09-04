package com.example.kira.orderservice.data.db.repository;

import com.example.kira.orderservice.data.db.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    @Query(value = "SELECT order_id FROM order_items WHERE order_id = :orderId", nativeQuery = true)
    List<String> findAllProductsIdByOrderId(@Param("orderId") String orderId);

}
