package org.example.danceacademy.business.impl;

import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.CategoryRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@Tag("unit")
class CategoryServiceImplTest {

    private final CategoryRepository categoryRepository = mock(CategoryRepository.class);
    private final CategoryServiceImpl categoryService = new CategoryServiceImpl(categoryRepository);

    @Test
    void getAllCategoriesShouldReturnAllCategories() {
        // arrange
        Category category1 = new Category(1L, "Hip Hop");
        Category category2 = new Category(2L, "Salsa");

        when(categoryRepository.getAll(null)).thenReturn(List.of(category1, category2));

        // act
        List<Category> result = categoryService.getAllCategories(null);

        // assert
        assertEquals(2, result.size(), "Number of categories should be 2.");
        assertTrue(result.contains(category1), "Category 1 should be in the result.");
        assertTrue(result.contains(category2), "Category 2 should be in the result.");

        verify(categoryRepository).getAll(null);
    }

    @Test
    void getCategoryByIdShouldReturnCategory() {
        // arrange
        Category category = new Category(1L, "Hip Hop");
        when(categoryRepository.get(1L)).thenReturn(Optional.of(category));

        // act
        Optional<Category> result = categoryService.getCategoryById(1L);

        // assert
        assertTrue(result.isPresent(), "Category should be found.");
        assertEquals(category.getId(), result.get().getId(), "Category ID does not match.");
        assertEquals(category.getName(), result.get().getName(), "Category name does not match.");

        verify(categoryRepository).get(1L);
    }

    @Test
    void createCategoryShouldCreateCategory() {
        // arrange
        CreateCategoryRequest request = new CreateCategoryRequest("Ballet");
        Category categoryToCreate = new Category(null, "Ballet");
        Category createdCategory = new Category(1L, "Ballet");

        when(categoryRepository.create(categoryToCreate)).thenReturn(1L);

        // act
        Category result = categoryService.createCategory(categoryToCreate);

        // assert
        assertNotNull(result, "Created category should not be null.");
        assertEquals(1L, result.getId(), "Category ID does not match.");
        assertEquals("Ballet", result.getName(), "Category name does not match.");

        verify(categoryRepository).create(categoryToCreate);
    }

    @Test
    void updateCategoryShouldUpdateCategory() {
        // arrange
        UpdateCategoryRequest request = new UpdateCategoryRequest(1L, "Updated Hip Hop");
        Category categoryToUpdate = new Category(1L, "Updated Hip Hop");

        doNothing().when(categoryRepository).update(categoryToUpdate);

        // act
        categoryService.updateCategory(categoryToUpdate);

        // assert
        verify(categoryRepository).update(categoryToUpdate);
    }

    @Test
    void deleteCategoryShouldDeleteCategory() {
        // arrange
        doNothing().when(categoryRepository).delete(1L);

        // act
        categoryService.deleteCategory(1L);

        // assert
        verify(categoryRepository).delete(1L);
    }
    @Test
    void getCategoryByIdShouldReturnEmptyWhenNotFound() {
        // arrange
        when(categoryRepository.get(99L)).thenReturn(Optional.empty());

        // act
        Optional<Category> result = categoryService.getCategoryById(99L);

        // assert
        assertTrue(result.isEmpty(), "Expected empty result when category not found.");
        verify(categoryRepository).get(99L);
    }

    @Test
    void createCategoryShouldThrowWhenNameIsNull() {

        assertThrows(NullPointerException.class, () -> {
            categoryService.createCategory(new Category(null, null));
        });
    }

}
