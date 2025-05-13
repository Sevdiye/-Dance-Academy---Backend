package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaCategory extends JpaRepository<CategoryEntity, Long> {
    boolean existsByName(String name);
    List<CategoryEntity> findAllByNameContainingIgnoreCase(String name);
}