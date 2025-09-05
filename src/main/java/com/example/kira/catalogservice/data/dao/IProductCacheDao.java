package com.example.kira.catalogservice.data.dao;

import com.example.kira.catalogservice.data.dto.response.product.ProductDto;

import java.util.List;

/**
 * DAO contract interface abstracting product cache data access logic.
 */

public interface IProductCacheDao {
    void saveProductsToCache(List<ProductDto> products);
    List<ProductDto> getProductsFromCache();
    void clearProductCache();
}
