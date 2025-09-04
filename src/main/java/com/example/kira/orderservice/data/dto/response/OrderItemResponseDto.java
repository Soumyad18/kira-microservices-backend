package com.example.kira.orderservice.data.dto.response;



import java.util.UUID;

public class OrderItemResponseDto {
    private UUID orderItemId;
    private UUID productId;
    private int quantity;
    private double unitPrice;

    public OrderItemResponseDto() {}

    public OrderItemResponseDto(UUID orderItemId, UUID productId, int quantity, double unitPrice) {
        this.orderItemId = orderItemId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public UUID getOrderItemId() { return orderItemId; }
    public UUID getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
}

