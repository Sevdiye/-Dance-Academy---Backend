package org.example.danceacademy.controller;

import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.controller.dto.CreateCategoryResponse;
import org.example.danceacademy.controller.dto.GetAllCategoriesRequest;
import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.domain.Category;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Create a new category
    @PostMapping
    public ResponseEntity<CreateCategoryResponse> createCategory(@RequestBody CreateCategoryRequest request) {
        Category category = categoryService.createCategory(request);
        CreateCategoryResponse response = new CreateCategoryResponse(category.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update an existing category
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request) {
        request.setId(id);
        categoryService.updateCategory(request);
        return ResponseEntity.noContent().build();
    }

    // Delete a category
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    // Get all categories (optional filtering by category name)
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories(GetAllCategoriesRequest request) {
        List<Category> categories = categoryService.getAllCategories(request.getCategoryName());
        return ResponseEntity.ok(categories);
    }

    // Get category by ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Optional<Category> category = categoryService.getCategoryById(id);
        return category.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
