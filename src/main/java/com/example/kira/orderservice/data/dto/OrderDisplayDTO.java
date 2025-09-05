package com.example.kira.orderservice.data.dto;

import com.example.kira.orderservice.data.db.Enum.OrderStatus;

public class OrderDisplayDTO {

	private String orderId;
    
    private String customerId;
    
    private OrderStatus status;
                
    private double totalAmount;

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}
    
    


}
