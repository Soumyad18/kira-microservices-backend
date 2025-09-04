package com.example.kira.orderservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orderController")
public class PingController {
	
	@GetMapping
	public String ping() {
		return "Sucessful";
	}

}
