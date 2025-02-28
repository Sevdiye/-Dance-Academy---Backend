package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    boolean existsByName(String categoryName); // Check if a category exists by name

    List<Category> getAll(String categoryName); // Get categories, optionally filtered by name

    long create(Category category); // Create a category

    void update(Category category); // Update a category

    void delete(long categoryId); // Delete a category

    List<Category> getAll(); // Get all categories

    Optional<Category> get(long categoryId); // Get a category by ID
}
