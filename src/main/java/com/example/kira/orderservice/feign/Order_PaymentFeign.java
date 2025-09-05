 package com.example.kira.orderservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name="Payment-service",url="")
public interface Order_PaymentFeign {

	@GetMapping("/getStatus")
	public String paymentFromCustomer(String orderId);
	
	
	
}
