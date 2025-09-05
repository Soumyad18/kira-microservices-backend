package com.example.kira.orderservice.data.dao.Impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.example.kira.orderservice.advice.exception.DataNotFound;
import com.example.kira.orderservice.data.dao.OrderDAO;
import com.example.kira.orderservice.data.db.Enum.OrderStatus;
import com.example.kira.orderservice.data.db.entity.Order;
import com.example.kira.orderservice.data.db.repository.OrderRepository;
import com.example.kira.orderservice.util.LoggerUtil;
import org.apache.logging.log4j.Logger;

@Repository
public class OrderDAOImpl implements OrderDAO {

    private static final Logger log = LoggerUtil.getInstance().getLogger(OrderDAOImpl.class);

    @Autowired
    OrderRepository orderRepository;

    @Override
    public void createOrder(Order o) {
        orderRepository.save(o);
        log.info("Order {} saved to database", o.getOrderId());
    }

    @Override
    public Optional<Order> findById(String orderId) {
        Optional<Order> order = orderRepository.findById(orderId);
        if (order.isEmpty()) {
            log.warn("Order not found with ID: {}", orderId);
            throw new DataNotFound("No Such Order Has been created");
        }
        return order;
    }

    @Override
    public Order updateStatus(String orderId) {
        log.info("Updating order status in DB for ID: {}", orderId);
        return orderRepository.updateByOrderId(orderId, OrderStatus.CONFIRMED);
    }
}
