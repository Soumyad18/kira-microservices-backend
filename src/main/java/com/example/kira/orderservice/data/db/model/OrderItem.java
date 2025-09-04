package com.example.kira.orderservice.data.db.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue
    private UUID orderItemId;

    private UUID productId;

    private Integer quantity;

    private Double unitPrice;

    // Many OrderItems -> One Order
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)  // Foreign key
    private Order order;
}
