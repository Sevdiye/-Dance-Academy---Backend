package org.example.danceacademy.controller.converters;


import org.example.danceacademy.domain.Category;
import org.example.danceacademy.controller.dto.category.*;

public final class CategoryConverter {
    private CategoryConverter() {}

    public static Category fromCreateRequest(CreateCategoryRequest request) {

        return new Category(null, request.getName());
    }

    public static CreateCategoryResponse toCreateResponse(Category category) {
        return new CreateCategoryResponse(category.getId());
    }

    public static Category fromUpdateRequest(UpdateCategoryRequest request) {
        return new Category(request.getId(), request.getName());
    }

    public static GetAllCategoriesResponse toGetAllRequest(Category category) {
        return new GetAllCategoriesResponse(category.getId(), category.getName());
    }
}
