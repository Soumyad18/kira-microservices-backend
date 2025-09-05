package com.example.kira.orderservice.data.db.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.kira.orderservice.data.db.Enum.OrderStatus;
import com.example.kira.orderservice.data.db.entity.Order;
import jakarta.transaction.Transactional;

public interface OrderRepository  extends JpaRepository<Order, String>{
	@Transactional
	@Modifying
	@Query("UPDATE Order o SET o.status = :status WHERE o.orderId = :orderId")
	public Order updateByOrderId(@Param("orderId") String orderId, @Param("status") OrderStatus status);

}
