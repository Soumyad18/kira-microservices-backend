package com.example.kira.adminservice.service;

import com.example.kira.adminservice.data.dto.CategoryDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ICategoryService {

    CategoryDto addCategory(CategoryDto dto);

    List<CategoryDto> getAllCategories();

    CategoryDto getCategoryById(String id);

    CategoryDto getCategoryByName(String categoryName);

    CategoryDto updateCategoryById(String id, CategoryDto dto);

    Page<CategoryDto> getCategories(int page, int size, String sortBy, String sortDir, String search);


}
