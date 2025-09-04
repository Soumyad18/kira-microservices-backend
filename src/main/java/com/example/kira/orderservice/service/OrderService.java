package com.example.kira.orderservice.service;

import com.example.kira.orderservice.data.dto.request.PlaceOrderDto;
import com.example.kira.orderservice.data.dto.request.ProductDto;
import com.example.kira.orderservice.data.dto.response.OrderResponseDto;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;


public interface OrderService {

    ResponseEntity<String> addOrder(PlaceOrderDto placeOrderDto);

//    ResponseEntity<Order> getOrderById(UUID id);
    ResponseEntity<OrderResponseDto> getOrderById(UUID id);

    ResponseEntity<List<ProductDto>> getProductList(String orderId, String status);
}
