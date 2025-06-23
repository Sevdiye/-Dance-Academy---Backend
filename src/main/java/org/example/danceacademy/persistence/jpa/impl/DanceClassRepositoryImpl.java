package org.example.danceacademy.persistence.jpa.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.DanceClassStatus;
import org.example.danceacademy.persistence.DanceClassRepository;
import org.example.danceacademy.persistence.jpa.JpaDanceClass;
import org.example.danceacademy.persistence.jpa.JpaCategory;
import org.example.danceacademy.persistence.jpa.converters.DanceClassEntityConverter;
import org.example.danceacademy.persistence.jpa.entity.CategoryEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static org.example.danceacademy.persistence.jpa.converters.DanceClassEntityConverter.*;

@Repository
@RequiredArgsConstructor
public class DanceClassRepositoryImpl implements DanceClassRepository {

    private final JpaDanceClass jpaDanceClass;
    private final JpaCategory jpaCategory;

    @Override
    public DanceClass create(DanceClass danceClass) {
        CategoryEntity categoryEntity = jpaCategory.findById(danceClass.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return entityToDomain(jpaDanceClass.save(domainToEntity(danceClass)));
    }

    @Override
    public Optional<DanceClass> findById(Long id) {
        return jpaDanceClass.findById(id).map(DanceClassEntityConverter::entityToDomain);
    }

    @Override
    public List<DanceClass> findAll() {
        return jpaDanceClass.findAll().stream()
                .map(DanceClassEntityConverter::entityToDomain)
                .toList();
    }

    @Override
    public void cancel(Long id) {
        var optionalEntity = jpaDanceClass.findById(id);
        if (optionalEntity.isEmpty()) {
            throw new RuntimeException("Dance class not found with id: " + id);
        }

        var entity = optionalEntity.get();
        entity.setStatus(DanceClassStatus.CANCELLED);
        jpaDanceClass.save(entity);
    }

    @Override
    public int getCapacityById(Long id) {
        return jpaDanceClass.findById(id)
                .map(entity -> entity.getCapacity())
                .orElseThrow(() -> new RuntimeException("Dance class not found with id: " + id));
    }
    @Override
    public boolean existsByCategoryId(Long categoryId) {
        return jpaDanceClass.existsByCategoryId(categoryId);
    }

}
