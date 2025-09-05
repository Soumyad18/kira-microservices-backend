package com.example.kira.productservice.service.impl;

import com.example.kira.productservice.advice.exception.ResourceNotFoundException;
import com.example.kira.productservice.data.dto.ProductDTO;
import com.example.kira.productservice.data.db.model.Product;
import com.example.kira.productservice.data.db.repository.ProductRepository;
import com.example.kira.productservice.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO, product);
        Product savedProduct = productRepository.save(product);

        ProductDTO response = new ProductDTO();
        BeanUtils.copyProperties(savedProduct, response);
        return response;
    }

    @Override
    public ProductDTO getProductById(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        ProductDTO response = new ProductDTO();
        BeanUtils.copyProperties(product, response);
        return response;
    }

    @Override
    public List<ProductDTO> getAllProducts(int page, int size) {
        return productRepository.findAll()
                .stream()
                .skip((long) page * size)   // Skip items from previous pages
                .limit(size)                // Take only `size` number of items
                .map(product -> {
                    ProductDTO dto = new ProductDTO();
                    BeanUtils.copyProperties(product, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public ProductDTO updateProduct(String id, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        // Copy properties but ignore productId
        BeanUtils.copyProperties(productDTO, existingProduct, "productId");

        Product updatedProduct = productRepository.save(existingProduct);

        ProductDTO response = new ProductDTO();
        BeanUtils.copyProperties(updatedProduct, response);
        return response;
    }

    @Override
    public ProductDTO updateStock(String id, int stock) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        product.setStock(stock);
        Product updatedProduct = productRepository.save(product);

        ProductDTO response = new ProductDTO();
        BeanUtils.copyProperties(updatedProduct, response);
        return response;
    }
}
