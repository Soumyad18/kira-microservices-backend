package com.example.kira.orderservice.data.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


public class OrderDTO {

	private String customerID;
	
	private List<OrderItemDTO> orderItem;

	public String getCustomerID() {
		return customerID;
	}

	public void setCustomerID(String customerID) {
		this.customerID = customerID;
	}

	public List<OrderItemDTO> getOrderItem() {
		return orderItem;
	}

	public void setOrderItem(List<OrderItemDTO> orderItem) {
		this.orderItem = orderItem;
	}
	
	
	
}
