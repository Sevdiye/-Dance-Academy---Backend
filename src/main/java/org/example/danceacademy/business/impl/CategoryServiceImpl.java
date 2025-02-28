package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> getAllCategories(String categoryName) {
        return categoryRepository.getAll(categoryName);
    }

    @Override
    public Optional<Category> getCategoryById(Long categoryId) {
        return categoryRepository.get(categoryId);
    }

    @Override
    public Category createCategory(CreateCategoryRequest request) {
        // Create category from request
        Category category = new Category(null, request.getName());
        // Save and return created category
        long id = categoryRepository.create(category);
        category.setId(id); // Assign the generated ID to the category
        return category;
    }

    @Override
    public void updateCategory(UpdateCategoryRequest request) {
        // Update category based on the request
        Category category = new Category(request.getId(), request.getName());
        categoryRepository.update(category);
    }

    @Override
    public void deleteCategory(Long categoryId) {
        categoryRepository.delete(categoryId);
    }
}
