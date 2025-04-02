package org.example.danceacademy.business;

import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {

    List<Category> getAllCategories(String categoryName);

    Optional<Category> getCategoryById(Long categoryId);

    Category createCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Long categoryId);
}
