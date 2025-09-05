package com.example.kira.orderservice.service;

import com.example.kira.orderservice.data.dto.OrderDTO;
import com.example.kira.orderservice.data.dto.OrderDisplayDTO;

public interface OrderService {

     public OrderDisplayDTO createOrder(OrderDTO dto);

	 public OrderDisplayDTO getByOrderId(String orderId);

	 public OrderDisplayDTO updateStatus(String orderId);

	

}
