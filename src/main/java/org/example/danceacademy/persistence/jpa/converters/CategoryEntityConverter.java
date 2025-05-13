package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.domain.Category;
import org.example.danceacademy.persistence.jpa.entity.CategoryEntity;

public final class CategoryEntityConverter {
    private CategoryEntityConverter() {}

    public static Category entityToDomain(CategoryEntity entity) {
        return new Category(entity.getId(), entity.getName());
    }

    public static CategoryEntity domainToEntity(Category category) {
        return new CategoryEntity(category.getId(), category.getName());
    }
}
