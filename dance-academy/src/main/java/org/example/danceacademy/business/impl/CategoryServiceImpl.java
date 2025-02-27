package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.controller.converters.CategoryConverter;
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
    public Category createCategory(CreateCategoryRequest request) {
        Category category = CategoryConverter.toCategory(request);
        return categoryRepository.create(category);
    }

    @Override
    public Category updateCategory(UpdateCategoryRequest request) {
        Optional<Category> categoryOpt = categoryRepository.get(request.getId());
        if (categoryOpt.isPresent()) {
            Category category = CategoryConverter.toCategory(request);
            return categoryRepository.update(category);
        }
        throw new RuntimeException("Category not found");
    }

    @Override
    public List<Category> getCategories() {
        return categoryRepository.getAll();
    }
}
























































