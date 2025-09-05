package com.example.kira.adminservice.data.db.repository;

import com.example.kira.adminservice.data.db.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, String> {

    boolean existsByCategoryName(String categoryName);

    Optional<Category> findByCategoryName(String categoryName);

    Optional<Category> findById(String id);

    Page<Category> findByCategoryNameContainingIgnoreCase(String categoryName, Pageable pageable);
}