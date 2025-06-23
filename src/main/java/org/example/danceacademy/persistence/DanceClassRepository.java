package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.DanceClass;

import java.util.List;
import java.util.Optional;

public interface DanceClassRepository {
    DanceClass create(DanceClass danceClass);
    Optional<DanceClass> findById(Long id);
    List<DanceClass> findAll();
    void cancel(Long id);
    int getCapacityById(Long id);
    boolean existsByCategoryId(Long categoryId);
}