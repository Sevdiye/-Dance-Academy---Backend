package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    Optional<Category> get(Long id);
    Category create(Category category);
    Category update(Category category);
    List<Category> getAll();
}