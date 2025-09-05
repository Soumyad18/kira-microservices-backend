package com.example.kira.adminservice.service.impl;

import com.example.kira.adminservice.advice.exception.DataAlreadyExistException;
import com.example.kira.adminservice.advice.exception.DataNotExistException;
import com.example.kira.adminservice.data.dao.ICategoryDao;
import com.example.kira.adminservice.data.db.model.Category;
import com.example.kira.adminservice.data.dto.CategoryDto;
import com.example.kira.adminservice.service.ICategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

    @Service
    public class CategoryServiceImpl implements ICategoryService {

        @Autowired
        private ICategoryDao categoryDao;

        @Override
        @Transactional
        public CategoryDto addCategory(CategoryDto dto) {
            Category category = new Category();
            category.setCategoryName(dto.getCategoryName());
            category.setDescription(dto.getDescription());
            category.setStatus(dto.getStatus());

            if (dto.getCreatedBy() != null) {
                category.setCreatedBy(dto.getCreatedBy());
            }
            if (dto.getUpdatedBy() != null) {
                category.setUpdatedBy(dto.getUpdatedBy());
            }

            Category saved = categoryDao.save(category);

            return mapToDto(saved);
        }

        @Override
        @Transactional(readOnly = true)
        public List<CategoryDto> getAllCategories() {
            return categoryDao.findAll()
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());
        }
        @Override
        @Transactional(readOnly = true)
        public Page<CategoryDto> getCategories(int page, int size, String sortBy, String sortDir, String search) {
            Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Category> categoryPage;

            if (search != null && !search.trim().isEmpty()) {
                // Assuming you add a DAO method to search by categoryName containing text (case-insensitive)
                categoryPage = categoryDao.findByCategoryNameContainingIgnoreCase(search, pageable);
            } else {
                categoryPage = categoryDao.findAll(pageable);
            }

            return categoryPage.map(this::mapToDto);
        }


        @Override
        @Transactional(readOnly = true)
        public CategoryDto getCategoryById(String id) {
            Category category = categoryDao.getValidatedCategoryById(id);
            return mapToDto(category);
        }

        @Override
        @Transactional(readOnly = true)
        public CategoryDto getCategoryByName(String categoryName) {
            Category category = categoryDao.findByCategoryName(categoryName)
                    .orElseThrow(() -> new DataNotExistException("Category with name " + categoryName + " not found"));

            return new CategoryDto(
                    category.getId(),
                    category.getCategoryName(),
                    category.getDescription(),
                    category.getStatus(),
                    category.getCreatedBy(),
                    category.getUpdatedBy()
            );
        }

        private CategoryDto mapToDto(Category category) {
            return new CategoryDto(
                    category.getId(),
                    category.getCategoryName(),
                    category.getDescription(),
                    category.getStatus(),
                    category.getCreatedBy(),
                    category.getUpdatedBy()
            );
        }


        @Override
        @Transactional
        public CategoryDto updateCategoryById(String id, CategoryDto dto) {
            // 1. Fetch existing category by ID (throws DataNotExistException if not found)
            Category existingCategory = categoryDao.getValidatedCategoryById(id);

            // 2. Check if categoryName is changing
            boolean nameChanged = dto.getCategoryName() != null
                    && !dto.getCategoryName().equals(existingCategory.getCategoryName());

            // 3. If name changed, check uniqueness across other categories
            if (nameChanged && categoryDao.isCategoryNameUsedByOther(dto.getCategoryName(), id)) {
                throw new DataAlreadyExistException("Category name '" + dto.getCategoryName() + "' already exists");
            }

            // 4. Update only the fields that are provided (non-null)
            if (dto.getCategoryName() != null) {
                existingCategory.setCategoryName(dto.getCategoryName());
            }
            if (dto.getDescription() != null) {
                existingCategory.setDescription(dto.getDescription());
            }
            if (dto.getStatus() != null) {
                existingCategory.setStatus(dto.getStatus());
            }
            if (dto.getUpdatedBy() != null) {
                existingCategory.setUpdatedBy(dto.getUpdatedBy());
            }

            // 5. Save the updated category entity
            Category savedCategory = categoryDao.save(existingCategory);

            // 6. Map entity to DTO and return updated DTO
            return mapToDto(savedCategory);
        }

    }
