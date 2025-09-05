package com.example.kira.orderservice.data.dao;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.kira.orderservice.data.db.entity.Order;


public interface OrderDAO {

	public void createOrder(Order o);

	public Optional<Order> findById(String orderId);

	public Order updateStatus(String orderId);

}
