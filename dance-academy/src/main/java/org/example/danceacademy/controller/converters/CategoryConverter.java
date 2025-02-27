package org.example.danceacademy.controller.converters;

import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.domain.Category;

public final class CategoryConverter {

    private CategoryConverter() {}

    public static Category toCategory(CreateCategoryRequest request) {
        return new Category(null, request.getName());
    }

    public static Category toCategory(UpdateCategoryRequest request) {
        return new Category(request.getId(), request.getName());
    }
}
