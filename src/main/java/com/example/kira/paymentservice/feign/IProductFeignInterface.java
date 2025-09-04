package com.example.kira.paymentservice.feign;

import com.example.kira.paymentservice.data.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "product-service", url = "http://localhost:8082")
public interface IProductFeignInterface {

    @GetMapping("/product/{orderId}/{status}")
    ResponseEntity<List<ProductDto>> getProductDetails(@PathVariable String orderId, @PathVariable String status);
}
