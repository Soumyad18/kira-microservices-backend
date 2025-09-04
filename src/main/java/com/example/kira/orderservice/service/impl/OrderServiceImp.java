package com.example.kira.orderservice.service.impl;

import com.example.kira.orderservice.data.db.enums.OrderStatus;
import com.example.kira.orderservice.data.db.model.Order;
import com.example.kira.orderservice.data.db.model.OrderItem;
import com.example.kira.orderservice.data.db.repository.OrderItemRepository;
import com.example.kira.orderservice.data.db.repository.OrderRepository;
import com.example.kira.orderservice.data.dto.request.ItemDto;
import com.example.kira.orderservice.data.dto.request.PlaceOrderDto;
import com.example.kira.orderservice.data.dto.request.ProductDto;
import com.example.kira.orderservice.data.dto.response.OrderItemResponseDto;
import com.example.kira.orderservice.data.dto.response.OrderResponseDto;
import com.example.kira.orderservice.feign.ProductClient;
import com.example.kira.orderservice.service.OrderService;
import com.example.kira.orderservice.utility.OrderUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImp implements OrderService{

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    OrderItemRepository orderItemRepository;

    ProductClient productClient;

    @Transactional
    public ResponseEntity<String> addOrder(PlaceOrderDto placeOrderDto) {
        Order order = Order.builder()
                .custId(placeOrderDto.getCustomerId())
                .orderStatus(OrderStatus.PENDING)
                .totalAmount(OrderUtil.giveTotalAmount(placeOrderDto.getItems()))
                .build();

        orderRepository.save(order);

        List<OrderItem> orderItems = new ArrayList<OrderItem>();

        for (ItemDto itemDto : placeOrderDto.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .productId(itemDto.getProductId())
                    .quantity(itemDto.getQuantity())
                    .unitPrice(itemDto.getUnitPrice())
                    .order(order)  // foreign key mapping
                    .build();

            orderItems.add(orderItem);
        }

        // OrderItem save karo
        orderItemRepository.saveAll(orderItems);

        return new ResponseEntity<String>("Success", HttpStatus.CREATED);

    }

    public ResponseEntity<String> getOrderById(String id) {
        return null;
    }



    public ResponseEntity<OrderResponseDto> getOrderById(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        List<OrderItemResponseDto> itemDtos = new ArrayList<>();
        for (OrderItem item : order.getOrderItems()) {
            itemDtos.add(new OrderItemResponseDto(
                    item.getOrderItemId(),
                    item.getProductId(),
                    item.getQuantity(),
                    item.getUnitPrice()
            ));
        }

        OrderResponseDto orderResponseDto = new OrderResponseDto(
                order.getOrderId(),
                order.getCustId(),
                order.getOrderStatus().toString(),
                order.getTotalAmount(),
                itemDtos
        );

        return new ResponseEntity<>(orderResponseDto, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<List<ProductDto>> getProductList(String orderId, String status) {


        List<String>productIds = orderItemRepository.findAllProductsIdByOrderId(orderId);

        List<ProductDto>productDtos = productClient.getProductList(productIds);
        return new ResponseEntity<>(productDtos,HttpStatus.OK);


    }

}
