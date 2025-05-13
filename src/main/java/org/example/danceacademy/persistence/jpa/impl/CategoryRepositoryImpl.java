package org.example.danceacademy.persistence.jpa.impl;

import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.CategoryRepository;
import org.example.danceacademy.persistence.jpa.JpaCategory;
import org.example.danceacademy.persistence.jpa.converters.CategoryEntityConverter;
import org.example.danceacademy.persistence.jpa.entity.CategoryEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryRepositoryImpl implements CategoryRepository {

    private final JpaCategory jpaCategory;

    @Autowired
    public CategoryRepositoryImpl(JpaCategory jpaCategory) {
        this.jpaCategory = jpaCategory;
    }

    @Override
    public boolean existsByName(String categoryName) {
        return jpaCategory.existsByName(categoryName);
    }

    @Override
    public List<Category> getAll(String categoryName) {
        List<CategoryEntity> categoryEntities = jpaCategory.findAllByNameContainingIgnoreCase(categoryName);
        List<Category> categories = new ArrayList<>();
        for (CategoryEntity entity : categoryEntities) {
            categories.add(CategoryEntityConverter.entityToDomain(entity));
        }
        return categories;
    }

    @Override
    public long create(Category category) {
        CategoryEntity entity = CategoryEntityConverter.domainToEntity(category);
        CategoryEntity saved = jpaCategory.saveAndFlush(entity);
        return saved.getId();
    }

    @Override
    public void update(Category category) {
        CategoryEntity entity = CategoryEntityConverter.domainToEntity(category);
        jpaCategory.save(entity);
    }

    @Override
    public void delete(long categoryId) {
        jpaCategory.deleteById(categoryId);
    }

    @Override
    public List<Category> getAll() {
        List<CategoryEntity> categoryEntities = jpaCategory.findAll();
        List<Category> categories = new ArrayList<>();
        for (CategoryEntity entity : categoryEntities) {
            categories.add(CategoryEntityConverter.entityToDomain(entity));
        }
        return categories;
    }

    @Override
    public Optional<Category> get(long categoryId) {
        Optional<CategoryEntity> optional = jpaCategory.findById(categoryId);
        return optional.map(CategoryEntityConverter::entityToDomain);
    }
}
