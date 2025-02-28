package org.example.danceacademy.controller;

import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.CreateCategoryResponse;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.domain.Category;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryControllerTest {

    @Test
    void createCategoryShouldReturn201ResponseWithCategoryId() {
        // arrange
        CategoryService categoryService = mock(CategoryService.class);
        CategoryController categoryController = new CategoryController(categoryService);
        CreateCategoryRequest request = new CreateCategoryRequest();
        request.setName("Hip Hop");
        Category category = new Category(1L, "Hip Hop");

        when(categoryService.createCategory(request)).thenReturn(category);

        // act
        ResponseEntity<CreateCategoryResponse> result = categoryController.createCategory(request);

        // assert
        assertEquals(HttpStatus.CREATED, result.getStatusCode(), "Wrong response status code.");
        assertNotNull(result.getBody(), "Response body should not be null.");
        assertEquals(1L, result.getBody().getCategoryId(), "Wrong category ID.");
    }

    @Test
    void updateCategoryShouldReturn204Response() {
        // arrange
        CategoryService categoryService = mock(CategoryService.class);
        CategoryController categoryController = new CategoryController(categoryService);
        UpdateCategoryRequest request = new UpdateCategoryRequest();
        request.setName("Updated Hip Hop");

        doNothing().when(categoryService).updateCategory(any(UpdateCategoryRequest.class));

        // act
        ResponseEntity<Void> result = categoryController.updateCategory(1L, request);

        // assert
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode(), "Wrong response status code.");
    }

    @Test
    void deleteCategoryShouldReturn204Response() {
        // arrange
        CategoryService categoryService = mock(CategoryService.class);
        CategoryController categoryController = new CategoryController(categoryService);

        doNothing().when(categoryService).deleteCategory(1L);

        // act
        ResponseEntity<Void> result = categoryController.deleteCategory(1L);

        // assert
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode(), "Wrong response status code.");
    }
    
    @Test
    void getCategoryByIdShouldReturn200ResponseWithCategory() {
        // arrange
        CategoryService categoryService = mock(CategoryService.class);
        CategoryController categoryController = new CategoryController(categoryService);
        Category category = new Category(1L, "Hip Hop");

        when(categoryService.getCategoryById(1L)).thenReturn(Optional.of(category));

        // act
        ResponseEntity<Category> result = categoryController.getCategoryById(1L);

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode(), "Wrong response status code.");
        assertNotNull(result.getBody(), "Response body should not be null.");
        assertEquals("Hip Hop", result.getBody().getName(), "Wrong category name.");
    }

    @Test
    void getCategoryByIdShouldReturn404ResponseWhenNotFound() {
        // arrange
        CategoryService categoryService = mock(CategoryService.class);
        CategoryController categoryController = new CategoryController(categoryService);

        when(categoryService.getCategoryById(1L)).thenReturn(Optional.empty());

        // act
        ResponseEntity<Category> result = categoryController.getCategoryById(1L);

        // assert
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode(), "Wrong response status code.");
    }
}
