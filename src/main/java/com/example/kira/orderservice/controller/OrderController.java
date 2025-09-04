package com.example.kira.orderservice.controller;

import com.example.kira.orderservice.data.dto.request.PlaceOrderDto;
import com.example.kira.orderservice.data.dto.request.ProductDto;
import com.example.kira.orderservice.data.dto.response.OrderResponseDto;
import com.example.kira.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("order")
public class OrderController {

    @Autowired
    OrderService orderService;

    @PostMapping("placeOrder")
    public ResponseEntity<String> placeOrder(@RequestBody PlaceOrderDto placeOrderDto){
        return orderService.addOrder(placeOrderDto);

    }

    @GetMapping("{id}")
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable UUID id){
        return orderService.getOrderById(id);

    }

    @GetMapping("/product/{orderId}/{status}")
    ResponseEntity<List<ProductDto>> getProductDetails(@PathVariable String orderId, @PathVariable String status){
        return orderService.getProductList(orderId,status);
    }

    @PutMapping("updateStatus/{orderId}/{status}")
    public ResponseEntity<String> UpdateStatus(@RequestBody PlaceOrderDto placeOrderDto){
        return orderService.addOrder(placeOrderDto);//

    }

}
