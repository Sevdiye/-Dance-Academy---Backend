package org.example.danceacademy.persistence.fake.rep;

import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.CategoryRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class FakeCategoryRepositoryImpl implements CategoryRepository {
    private static long nextId = 1;
    private final List<Category> savedCategories = new ArrayList<>();

    @Override
    public Optional<Category> get(Long id) {
        return savedCategories.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public Category create(Category category) {
        category.setId(nextId++);
        savedCategories.add(category);
        return category;
    }

    @Override
    public Category update(Category category) {
        for (int i = 0; i < savedCategories.size(); i++) {
            if (savedCategories.get(i).getId().equals(category.getId())) {
                savedCategories.set(i, category);
                return category;
            }
        }
        throw new RuntimeException("Category not found");
    }

    @Override
    public List<Category> getAll() {
        return Collections.unmodifiableList(savedCategories);
    }
}