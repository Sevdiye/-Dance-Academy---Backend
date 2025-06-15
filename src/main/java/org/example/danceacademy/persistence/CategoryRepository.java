package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    boolean existsByName(String categoryName);



    long create(Category category);

    void update(Category category);

    void delete(long categoryId);

    List<Category> getAll();

    Optional<Category> get(long categoryId);

    List<Object[]> getBookingCountPerCategory();
    List<Object[]> getAverageOccupancyPerCategory();
}
