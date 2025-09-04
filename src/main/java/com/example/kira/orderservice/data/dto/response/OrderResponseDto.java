package com.example.kira.orderservice.data.dto.response;



import java.util.List;
import java.util.UUID;

public class OrderResponseDto {
    private UUID orderId;
    private UUID custId;
    private String orderStatus;
    private Double totalAmount;
    private List<OrderItemResponseDto> orderItems;

    public OrderResponseDto() {}

    public OrderResponseDto(UUID orderId, UUID custId, String orderStatus, Double totalAmount, List<OrderItemResponseDto> orderItems) {
        this.orderId = orderId;
        this.custId = custId;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
        this.orderItems = orderItems;
    }

    public UUID getOrderId() { return orderId; }
    public UUID getCustId() { return custId; }
    public String getOrderStatus() { return orderStatus; }
    public Double getTotalAmount() { return totalAmount; }
    public List<OrderItemResponseDto> getOrderItems() { return orderItems; }
}
