package com.example.kira.paymentservice.feign;

import com.example.kira.paymentservice.data.dto.CustomerDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = "customer-service", url = "http://localhost:8081")
public interface ICustomerFeignInterface {
    @GetMapping("/view")
    ResponseEntity<CustomerDto> viewProfile(@RequestHeader("Authorization") String token);

    @GetMapping("/customerInfo")
    CustomerDto customerInfo(@RequestParam String customerId);
}
