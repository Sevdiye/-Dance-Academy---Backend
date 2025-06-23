package org.example.danceacademy.business.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.CategoryService;
import org.example.danceacademy.business.exception.CategoryInUseException;
import org.example.danceacademy.business.exception.CategoryNotFoundException;
import org.example.danceacademy.business.exception.InvalidCategoryException;
import org.example.danceacademy.controller.dto.statistics.CategoryBookingCountDTO;
import org.example.danceacademy.controller.dto.statistics.CategoryOccupancyDTO;
import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.CategoryRepository;
import org.example.danceacademy.persistence.DanceClassRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    private final DanceClassRepository danceClassRepository;


    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.getAll();
    }

    @Override
    public Optional<Category> getCategoryById(Long categoryId) {
        return categoryRepository.get(categoryId);
    }

    @Override
    public Category createCategory(Category category) {
        if (category == null || category.getName() == null || category.getName().trim().isEmpty()) {
            throw new InvalidCategoryException("Category name must not be empty.");
        }
        long id = categoryRepository.create(category);
        category.setId(id);
        return category;
    }

    @Override
    public void updateCategory(Category category) {
        if (category == null || category.getId() == null) {
            throw new InvalidCategoryException("Category ID must not be null.");
        }
        if (!categoryRepository.get(category.getId()).isPresent()) {
            throw new CategoryNotFoundException("Category not found.");
        }
        categoryRepository.update(category);
    }

    @Override
    public void deleteCategory(Long categoryId) {
        if (!categoryRepository.get(categoryId).isPresent()) {
            throw new CategoryNotFoundException("Category not found.");
        }
        if (isCategoryUsed(categoryId)) {
            throw new CategoryInUseException("Cannot delete: Category is used by a dance class.");
        }
        categoryRepository.delete(categoryId);
    }


    @Override
    public List<CategoryBookingCountDTO> getBookingCountPerCategory() {
        List<Object[]> rows = categoryRepository.getBookingCountPerCategory();
        List<CategoryBookingCountDTO> stats = new ArrayList<>();
        for (Object[] row : rows) {
            stats.add(new CategoryBookingCountDTO((String) row[0], ((Number) row[1]).longValue()));
        }
        return stats;
    }

    @Override
    public List<CategoryOccupancyDTO> getAverageOccupancyPerCategory() {
        List<Object[]> rows = categoryRepository.getAverageOccupancyPerCategory();
        List<CategoryOccupancyDTO> stats = new ArrayList<>();
        for (Object[] row : rows) {
            stats.add(new CategoryOccupancyDTO((String) row[0], row[1] != null ? ((Number) row[1]).doubleValue() : 0.0));
        }
        return stats;
    }
    @Override
    public boolean isCategoryUsed(Long categoryId) {
        return danceClassRepository.existsByCategoryId(categoryId);
    }
}
