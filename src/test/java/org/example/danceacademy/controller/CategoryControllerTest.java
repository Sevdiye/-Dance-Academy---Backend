//package org.example.danceacademy.controller;
//
//import org.example.danceacademy.business.CategoryService;
//import org.example.danceacademy.controller.converters.CategoryConverter;
//import org.example.danceacademy.controller.dto.CreateCategoryRequest;
//import org.example.danceacademy.controller.dto.CreateCategoryResponse;
//import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
//import org.example.danceacademy.controller.dto.GetAllCategoriesRequest;  // Update import
//import org.example.danceacademy.domain.Category;
//import org.junit.jupiter.api.Test;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class CategoryControllerTest {
//
//    @Test
//    void createCategoryShouldReturn201ResponseWithCategoryId() {
//        // Arrange
//        CategoryService categoryService = mock(CategoryService.class);
//        CategoryController categoryController = new CategoryController(categoryService);
//        CreateCategoryRequest request = new CreateCategoryRequest();
//        request.setName("Hip Hop");
//        Category category = new Category(1L, "Hip Hop");
//
//        when(categoryService.createCategory(any(Category.class))).thenReturn(category);
//
//        // Act
//        ResponseEntity<CreateCategoryResponse> result = categoryController.createCategory(request);
//
//        // Assert
//        assertEquals(HttpStatus.CREATED, result.getStatusCode(), "Wrong response status code.");
//        assertNotNull(result.getBody(), "Response body should not be null.");
//        assertEquals(1L, result.getBody().getCategoryId(), "Wrong category ID.");
//    }
//
//    @Test
//    void updateCategoryShouldReturn204Response() {
//        // Arrange
//        CategoryService categoryService = mock(CategoryService.class);
//        CategoryController categoryController = new CategoryController(categoryService);
//        UpdateCategoryRequest request = new UpdateCategoryRequest();
//        request.setName("Updated Hip Hop");
//
//        doNothing().when(categoryService).updateCategory(any(Category.class));
//
//        // Act
//        ResponseEntity<Void> result = categoryController.updateCategory(1L, request);
//
//        // Assert
//        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode(), "Wrong response status code.");
//    }
//
//    @Test
//    void deleteCategoryShouldReturn204Response() {
//        // Arrange
//        CategoryService categoryService = mock(CategoryService.class);
//        CategoryController categoryController = new CategoryController(categoryService);
//
//        doNothing().when(categoryService).deleteCategory(1L);
//
//        // Act
//        ResponseEntity<Void> result = categoryController.deleteCategory(1L);
//
//        // Assert
//        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode(), "Wrong response status code.");
//    }
//
//    @Test
//    void getCategoryByIdShouldReturn200ResponseWithCategoryDTO() {
//        // Arrange
//        CategoryService categoryService = mock(CategoryService.class);
//        CategoryController categoryController = new CategoryController(categoryService);
//        Category category = new Category(1L, "Hip Hop");
//        GetAllCategoriesRequest responseDto = new GetAllCategoriesRequest(category.getName());
//
//        when(categoryService.getCategoryById(1L)).thenReturn(Optional.of(category));
//
//        // Act
//        ResponseEntity<GetAllCategoriesRequest> result = categoryController.getCategoryById(1L);
//
//        // Assert
//        assertEquals(HttpStatus.OK, result.getStatusCode(), "Wrong response status code.");
//        assertNotNull(result.getBody(), "Response body should not be null.");
//        assertEquals("Hip Hop", result.getBody().getCategoryName(), "Wrong category name.");
//    }
//
//    @Test
//    void getCategoryByIdShouldReturn404ResponseWhenNotFound() {
//        // Arrange
//        CategoryService categoryService = mock(CategoryService.class);
//        CategoryController categoryController = new CategoryController(categoryService);
//
//        when(categoryService.getCategoryById(1L)).thenReturn(Optional.empty());
//
//        // Act
//        ResponseEntity<GetAllCategoriesRequest> result = categoryController.getCategoryById(1L);
//
//        // Assert
//        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode(), "Wrong response status code.");
//    }
//}
//;