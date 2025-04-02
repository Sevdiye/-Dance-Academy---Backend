package org.example.danceacademy.controller.converters;

import org.example.danceacademy.domain.Category;
import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.controller.dto.GetAllCategoriesRequest;

public final class CategoryConverter {
    private CategoryConverter() {
    }

    public static Category createCategoryRequestToCategory(CreateCategoryRequest request) {
        return new Category(null, request.getName());
    }

    public static Category updateCategoryRequestToCategory(UpdateCategoryRequest request) {
        return new Category(request.getId(), request.getName());
    }

    public static GetAllCategoriesRequest categoryToGetAllCategoriesRequest(Category category) {
        return new GetAllCategoriesRequest(category.getName());
    }
}
