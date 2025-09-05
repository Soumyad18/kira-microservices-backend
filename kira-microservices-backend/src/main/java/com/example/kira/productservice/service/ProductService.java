package com.example.kira.productservice.service;

import com.example.kira.productservice.data.dto.ProductDTO;

import java.util.List;

public interface ProductService {

    ProductDTO createProduct(ProductDTO productDTO);

    ProductDTO getProductById(String id);

    List<ProductDTO> getAllProducts(int page, int size);

    ProductDTO updateProduct(String id, ProductDTO productDTO);

    ProductDTO updateStock(String id, int stock);
}
