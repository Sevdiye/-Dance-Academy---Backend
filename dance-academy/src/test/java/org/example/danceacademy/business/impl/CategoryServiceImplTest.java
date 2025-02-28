package org.example.danceacademy.business.impl;

import org.example.danceacademy.controller.converters.CategoryConverter;
import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        sampleCategory = new Category(1L, "Hip Hop");
    }

    @Test
    void createCategory_ShouldReturnCreatedCategory() {
        // Arrange
        CreateCategoryRequest request = new CreateCategoryRequest();
        request.setName("Hip Hop");

        when(categoryRepository.create(any(Category.class))).thenReturn(sampleCategory);

        // Act
        Category result = categoryService.createCategory(request);

        // Assert
        assertNotNull(result);
        assertEquals("Hip Hop", result.getName());
        verify(categoryRepository).create(any(Category.class));
    }

    @Test
    void updateCategory_WhenCategoryExists_ShouldReturnUpdatedCategory() {
        // Arrange
        UpdateCategoryRequest request = new UpdateCategoryRequest();
        request.setId(1L);
        request.setName("Ballet");

        when(categoryRepository.get(1L)).thenReturn(Optional.of(sampleCategory));
        when(categoryRepository.update(any(Category.class))).thenReturn(new Category(1L, "Ballet"));

        // Act
        Category result = categoryService.updateCategory(request);

        // Assert
        assertNotNull(result);
        assertEquals("Ballet", result.getName());
        verify(categoryRepository).get(1L);
        verify(categoryRepository).update(any(Category.class));
    }

    @Test
    void updateCategory_WhenCategoryDoesNotExist_ShouldThrowException() {
        // Arrange
        UpdateCategoryRequest request = new UpdateCategoryRequest();
        request.setId(2L);
        request.setName("Salsa");

        when(categoryRepository.get(2L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> categoryService.updateCategory(request));
        verify(categoryRepository).get(2L);
        verify(categoryRepository, never()).update(any(Category.class));
    }

    @Test
    void getCategories_ShouldReturnAllCategories() {
        // Arrange
        List<Category> categories = List.of(new Category(1L, "Hip Hop"), new Category(2L, "Ballet"));
        when(categoryRepository.getAll()).thenReturn(categories);

        // Act
        List<Category> result = categoryService.getCategories();

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsAll(categories));
        verify(categoryRepository).getAll();
    }
}