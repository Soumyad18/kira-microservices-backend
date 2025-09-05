package com.example.kira.adminservice.controller;

import com.example.kira.adminservice.data.dto.CategoryDto;
import com.example.kira.adminservice.service.ICategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class CategoryController {

    @Autowired
    private ICategoryService categoryService;

    @PostMapping("/addCategory")
    public ResponseEntity<CategoryDto> addCategory(@RequestBody CategoryDto categoryDto) {
        CategoryDto created = categoryService.addCategory(categoryDto);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/getAllCategories")
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        List<CategoryDto> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/pagination/sorting/searching")
    public ResponseEntity<Page<CategoryDto>> getCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "categoryName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search) {

        Page<CategoryDto> categoryPage = categoryService.getCategories(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(categoryPage);
    }


    @GetMapping("/getCategory/{id}")
    public ResponseEntity<CategoryDto> getCategoryById(@PathVariable String id) {
        CategoryDto categoryDto = categoryService.getCategoryById(id);
        return ResponseEntity.ok(categoryDto);
    }


    @GetMapping("/getCategoryByName")
    public ResponseEntity<CategoryDto> getCategoryByName(@RequestParam String categoryName) {
        CategoryDto categoryDto = categoryService.getCategoryByName(categoryName);
        return ResponseEntity.ok(categoryDto);
    }

    @PutMapping("/updateCategory/{id}")
    public ResponseEntity<CategoryDto> updateCategoryById(
            @PathVariable String id,
            @RequestBody CategoryDto categoryDto) {

        CategoryDto updated = categoryService.updateCategoryById(id, categoryDto);
        return ResponseEntity.ok(updated);
    }

}