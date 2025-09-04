package com.example.kira.orderservice.feign;

import com.example.kira.orderservice.data.dto.request.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "product-service", url = "http://localhost:8082")
public interface ProductClient {

    @GetMapping("/products")
    List<ProductDto> getProductList(@RequestParam List<String> productIds);

}
