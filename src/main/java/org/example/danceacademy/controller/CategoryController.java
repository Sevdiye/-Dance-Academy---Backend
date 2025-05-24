package org.example.danceacademy.controller;

import org.example.danceacademy.controller.dto.category.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.category.UpdateCategoryRequest;
import org.example.danceacademy.controller.dto.category.CreateCategoryResponse;
import org.example.danceacademy.controller.dto.category.GetAllCategoriesRequest;
import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.controller.converters.CategoryConverter;
import org.example.danceacademy.domain.Category;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<CreateCategoryResponse> createCategory(@RequestBody CreateCategoryRequest request) {
        Category category = CategoryConverter.createCategoryRequestToCategory(request);
        Category createdCategory = categoryService.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateCategoryResponse(createdCategory.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request) {
        Category category = CategoryConverter.updateCategoryRequestToCategory(request);
        category.setId(id);
        categoryService.updateCategory(category);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<GetAllCategoriesRequest>> getAllCategories(@RequestParam(required = false) String categoryName) {
        List<Category> categories = categoryService.getAllCategories(categoryName);
        List<GetAllCategoriesRequest> response = categories.stream()
                .map(category -> new GetAllCategoriesRequest(category.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetAllCategoriesRequest> getCategoryById(@PathVariable Long id) {
        Optional<Category> category = categoryService.getCategoryById(id);
        return category
                .map(c -> ResponseEntity.ok(new GetAllCategoriesRequest(c.getName())))
                .orElseGet(() -> ResponseEntity.notFound().<GetAllCategoriesRequest>build());
    }
}
