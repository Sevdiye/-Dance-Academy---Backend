package org.example.danceacademy.controller;

import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.controller.dto.GetCategoriesResponse;
import org.example.danceacademy.domain.Category;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody CreateCategoryRequest request) {
        Category category = categoryService.createCategory(request);
        return ResponseEntity.ok(category);
    }

    @PutMapping
    public ResponseEntity<Category> updateCategory(@RequestBody UpdateCategoryRequest request) {
        Category category = categoryService.updateCategory(request);
        return ResponseEntity.ok(category);
    }

    @GetMapping
    public ResponseEntity<GetCategoriesResponse> getCategories() {
        List<Category> categories = categoryService.getCategories();
        return ResponseEntity.ok(new GetCategoriesResponse(categories));
    }
}