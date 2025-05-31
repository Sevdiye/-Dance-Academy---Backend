package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import org.example.danceacademy.controller.dto.category.*;
import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.controller.converters.CategoryConverter;
import org.example.danceacademy.domain.Category;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @RolesAllowed("ADMIN")
    public ResponseEntity<CreateCategoryResponse> createCategory(@RequestBody CreateCategoryRequest request) {
        Category category = CategoryConverter.fromCreateRequest(request);
        Category createdCategory = categoryService.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CategoryConverter.toCreateResponse(createdCategory));
    }

    @PutMapping("/{id}")
    @RolesAllowed("ADMIN")
    public ResponseEntity<Void> updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request) {
        Category category = CategoryConverter.fromUpdateRequest(request);
        category.setId(id);
        categoryService.updateCategory(category);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @RolesAllowed("ADMIN")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<GetAllCategoriesResponse>> getAllCategories(@RequestParam(required = false) String categoryName) {
        List<Category> categories = categoryService.getAllCategories(categoryName);
        List<GetAllCategoriesResponse> response = categories.stream()
                .map(CategoryConverter::toGetAllRequest)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
