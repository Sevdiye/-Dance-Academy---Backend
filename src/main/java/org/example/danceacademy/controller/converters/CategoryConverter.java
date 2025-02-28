package org.example.danceacademy.controller.converters;

import org.example.danceacademy.domain.Category;
import org.example.danceacademy.controller.dto.CreateCategoryRequest;
import org.example.danceacademy.controller.dto.UpdateCategoryRequest;
import org.example.danceacademy.controller.dto.DeleteCategoryRequest;
import org.example.danceacademy.controller.dto.GetAllCategoriesRequest;

public final class CategoryConverter {
    private CategoryConverter() {
    }

    // Convert CreateCategoryRequest to Category
    public static Category createCategoryRequestToCategory(CreateCategoryRequest request) {
        return new Category(null, request.getName());  // Assuming null for the id (auto-generated)
    }

    // Convert UpdateCategoryRequest to Category
    public static Category updateCategoryRequestToCategory(UpdateCategoryRequest request) {
        return new Category(request.getId(), request.getName());
    }

    // Convert DeleteCategoryRequest to Category
    public static Category deleteCategoryRequestToCategory(DeleteCategoryRequest request) {
        return new Category(request.getId(), null);  // Deleting by id, name is irrelevant
    }

    // Optionally, you can also add a method for GetAllCategoriesRequest if needed (but typically it's a search query).
    public static GetAllCategoriesRequest categoryNameToGetAllCategoriesRequest(String categoryName) {
        return new GetAllCategoriesRequest(categoryName);
    }
}
