package com.example.kira.orderservice.feign;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.kira.orderservice.data.dto.ProductDTO;
import com.example.kira.orderservice.data.dto.ProductDTOPayment;
import com.example.kira.orderservice.data.dto.UpdateFieldDTO;

@FeignClient(name="Product-service",url="")
public interface Order_ProductFeign {
	
	@GetMapping("/getProduct")
	public ProductDTO productDetail(String productID);
		
	@PostMapping("/updateStock")
	public void productUpdate(List<UpdateFieldDTO> field);

	@GetMapping("/getProductById")
	public List<ProductDTOPayment> fetchProductDetail(List<ProductDTO> id);
}
