package org.example.danceacademy.business;

import org.example.danceacademy.controller.dto.statistics.CategoryBookingCountDTO;
import org.example.danceacademy.controller.dto.statistics.CategoryOccupancyDTO;
import org.example.danceacademy.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {

    List<Category> getAllCategories();

    Optional<Category> getCategoryById(Long categoryId);

    Category createCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Long categoryId);
    boolean isCategoryUsed(Long categoryId);
    //stats
    List<CategoryBookingCountDTO> getBookingCountPerCategory();
    List<CategoryOccupancyDTO> getAverageOccupancyPerCategory();
}
