package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import org.example.danceacademy.business.exception.CategoryInUseException;
import org.example.danceacademy.controller.dto.category.*;
import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.business.exception.CategoryNotFoundException;
import org.example.danceacademy.business.exception.InvalidCategoryException;
import org.example.danceacademy.controller.converters.CategoryConverter;
import org.example.danceacademy.controller.dto.statistics.CategoryBookingCountDTO;
import org.example.danceacademy.controller.dto.statistics.CategoryOccupancyDTO;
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
    public ResponseEntity<?> createCategory(@RequestBody CreateCategoryRequest request) {
        try {
            Category category = CategoryConverter.fromCreateRequest(request);
            Category createdCategory = categoryService.createCategory(category);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(CategoryConverter.toCreateResponse(createdCategory));
        } catch (InvalidCategoryException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @PutMapping("/{id}")
    @RolesAllowed("ADMIN")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request) {
        try {
            Category category = CategoryConverter.fromUpdateRequest(request);
            category.setId(id);
            categoryService.updateCategory(category);
            return ResponseEntity.noContent().build();
        } catch (CategoryNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (InvalidCategoryException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @DeleteMapping("/{id}")
    @RolesAllowed("ADMIN")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.noContent().build();
        } catch (CategoryNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (CategoryInUseException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }


    @GetMapping
    public ResponseEntity<?> getAllCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            List<GetAllCategoriesResponse> response = categories.stream()
                    .map(CategoryConverter::toGetAllRequest)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }
    @GetMapping("/statistics/bookings-per-category")
    public List<CategoryBookingCountDTO> getBookingCountPerCategory() {
        return categoryService.getBookingCountPerCategory();
    }

    @GetMapping("/statistics/average-occupancy-per-category")
    public List<CategoryOccupancyDTO> getAverageOccupancyPerCategory() {
        return categoryService.getAverageOccupancyPerCategory();
    }

    @GetMapping("/{id}/used")
    @RolesAllowed("ADMIN")
    public ResponseEntity<?> isCategoryUsed(@PathVariable Long id) {
        try {
            boolean used = categoryService.isCategoryUsed(id);
            return ResponseEntity.ok().body(java.util.Map.of("used", used));
        } catch (CategoryNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

}
