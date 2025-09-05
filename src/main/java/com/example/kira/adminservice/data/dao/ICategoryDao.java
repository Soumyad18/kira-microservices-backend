package com.example.kira.adminservice.data.dao;

import com.example.kira.adminservice.data.db.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ICategoryDao {

    Category save(Category category);


    List<Category> findAll();


    Category getValidatedCategoryById(String id); // throws exception if not found


    Optional<Category> findByCategoryName(String categoryName);


    boolean isCategoryNameUsedByOther(String categoryName, String excludeId);


    Optional<Category> findById(String id);


    boolean existsByCategoryName(String categoryName);

    Page<Category> findByCategoryNameContainingIgnoreCase(String categoryName, Pageable pageable);

    Page<Category> findAll(Pageable pageable);
}