package com.example.kira.catalogservice.service.impl;

import com.example.kira.catalogservice.advice.exception.NotFoundException;
import com.example.kira.catalogservice.data.dao.IProductCacheDao;
import com.example.kira.catalogservice.data.dto.response.CatalogDto;
import com.example.kira.catalogservice.data.dto.response.product.ProductDto;
import com.example.kira.catalogservice.service.ICatalogService;
import com.example.kira.catalogservice.feign.ProductClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@CacheConfig(cacheNames = {"catalogCache"})
@RequiredArgsConstructor
@EnableScheduling
public class CatalogServiceImpl implements ICatalogService {

    private final ProductClient productClient;
    private final IProductCacheDao productCacheDao;

    private static final String CACHE_KEY_ALL = "catalog_all";
    private static final String CATALOG_ID_ALL = "00000000-0000-0000-0000-000000000000";

    /**
     * Returns all catalogs - cached.
     * Catalog IDs are stable based on categoryId.
     */
    @Override
    @Cacheable(key = "'" + CACHE_KEY_ALL + "'")
    public List<CatalogDto> getAllCatalog() {
        List<ProductDto> products = productCacheDao.getProductsFromCache();

        if (products == null) {
            log.info("Cache miss, fetching products from Product Service");
            products = productClient.getAllProducts(null, null, null, null, null, Pageable.unpaged()).getContent();
            productCacheDao.saveProductsToCache(products);
        } else {
            log.info("Loaded products from cache");
        }

        // Group products by categoryId (fall back to "misc" for null)
        Map<String, List<ProductDto>> grouped = products.stream()
                .collect(Collectors.groupingBy(p -> Optional.ofNullable(p.getCategoryId()).orElse("misc")));

        List<CatalogDto> catalogs = new ArrayList<>();

        grouped.forEach((catId, catProducts) -> {
            String catalogId = generateDeterministicUUID(catId);
            String name = "Category - " + (catId.equals("misc") ? "Miscellaneous" : catId);

            catalogs.add(CatalogDto.builder()
                    .id(catalogId)
                    .name(name)
                    .categoryId(catId.equals("misc") ? null : catId)
                    .products(catProducts)
                    .build());
        });

        // Add common 'All Products' catalog with fixed constant id
        catalogs.add(CatalogDto.builder()
                .id(CATALOG_ID_ALL)
                .name("All Products")
                .categoryId(null)
                .products(products)
                .build());

        return catalogs;
    }

    /**
     * Find catalog by id - using cached catalogs.
     */
    @Override
    @Cacheable(key = "#id")
    public CatalogDto findCatalogById(String id) {
        return getAllCatalog().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Catalog not found for id: " + id));
    }

    /**
     * Search catalogs by name, with paging.
     */
    @Override
    public Page<CatalogDto> searchCatalogs(String search, Pageable pageable) {
        List<CatalogDto> catalogs = getAllCatalog();

        String lowerSearch = Optional.ofNullable(search).orElse("").toLowerCase(Locale.ROOT);

        List<CatalogDto> filtered = catalogs.stream()
                .filter(c -> c.getName().toLowerCase(Locale.ROOT).contains(lowerSearch))
                .collect(Collectors.toList());

        int total = filtered.size();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);

        List<CatalogDto> pageContent = start > end ? Collections.emptyList() : filtered.subList(start, end);

        return new PageImpl<>(pageContent, pageable, total);
    }

    /**
     * Evicts entire catalog cache (list + individual entries).
     * Call upon product changes.
     */
    @CacheEvict(value = {"catalogCache"}, allEntries = true)
    public void evictCatalogCache() {
        log.info("Evicted entire catalog cache");
    }

    /**
     * Evicts a single catalog by id from cache.
     */
    @CacheEvict(key = "#catalogId")
    public void evictCatalogById(String catalogId) {
        log.info("Evicted catalog cache for id {}", catalogId);
    }

    /**
     * Scheduled refresh: evict and recompute catalog cache every 10 minutes.
     */
    @Scheduled(fixedRate = 600_000)  // 600_000 ms = 10 minutes
    public void scheduledCacheRefresh() {
        log.info("Scheduled cache refresh: evicting and refreshing catalog cache");
        evictCatalogCache();
        getAllCatalog();
    }

    /**
     * Generate stable UUID for a given string input (category id).
     */
    private String generateDeterministicUUID(String input) {
        return UUID.nameUUIDFromBytes(input.getBytes(StandardCharsets.UTF_8)).toString();
    }
}
