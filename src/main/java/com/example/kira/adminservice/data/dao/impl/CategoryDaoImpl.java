
package com.example.kira.adminservice.data.dao.impl;

import com.example.kira.adminservice.advice.exception.DataAlreadyExistException;
import com.example.kira.adminservice.advice.exception.DataNotExistException;
import com.example.kira.adminservice.data.dao.ICategoryDao;
import com.example.kira.adminservice.data.db.model.Category;
import com.example.kira.adminservice.data.db.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CategoryDaoImpl implements ICategoryDao {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public Category save(Category category) {
        // Do not check for duplicate name here to enable update flexibility
        return categoryRepository.save(category);
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Category getValidatedCategoryById(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new DataNotExistException("Category with id " + id + " not found"));
    }


    @Override
    public Page<Category> findByCategoryNameContainingIgnoreCase(String categoryName, Pageable pageable) {
        return categoryRepository.findByCategoryNameContainingIgnoreCase(categoryName, pageable);
    }

    @Override
    public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Override
    public Optional<Category> findByCategoryName(String categoryName) {
        return categoryRepository.findByCategoryName(categoryName);
    }

    @Override
    public boolean isCategoryNameUsedByOther(String categoryName, String excludeId) {
        Optional<Category> categoryOpt = categoryRepository.findByCategoryName(categoryName);
        return categoryOpt.isPresent() && !categoryOpt.get().getId().equals(excludeId);
    }

    @Override
    public Optional<Category> findById(String id) {
        return categoryRepository.findById(id);
    }

    @Override
    public boolean existsByCategoryName(String categoryName) {
        return categoryRepository.existsByCategoryName(categoryName);
    }
}
