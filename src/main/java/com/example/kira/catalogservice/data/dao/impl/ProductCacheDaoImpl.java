package com.example.kira.catalogservice.data.dao.impl;

import com.example.kira.catalogservice.data.dao.IProductCacheDao;
import com.example.kira.catalogservice.data.dto.response.product.ProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Repository
@RequiredArgsConstructor
public class ProductCacheDaoImpl implements IProductCacheDao {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${cache.redis.products.key:product_cache}")
    private String productCacheKey;

    @Value("${cache.redis.products.ttl.minutes:15}")
    private long cacheTtlMinutes;

    @Override
    public void saveProductsToCache(List<ProductDto> products) {
        redisTemplate.opsForValue().set(productCacheKey, products, cacheTtlMinutes, TimeUnit.MINUTES);
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<ProductDto> getProductsFromCache() {
        Object cached = redisTemplate.opsForValue().get(productCacheKey);
        if (cached != null) {
            return (List<ProductDto>) cached;
        }
        return null;
    }

    @Override
    public void clearProductCache() {
        redisTemplate.delete(productCacheKey);
    }
}
