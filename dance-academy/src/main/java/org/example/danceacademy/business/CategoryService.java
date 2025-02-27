package org.example.danceacademy.business;

import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.domain.Category;

import java.util.List;

public interface CategoryService {
    Category createCategory(CreateCategoryRequest request);
    Category updateCategory(UpdateCategoryRequest request);
    List<Category> getCategories();
}
