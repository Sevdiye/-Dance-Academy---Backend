package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.DanceClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JpaDanceClass extends JpaRepository<DanceClassEntity, Long> {

    boolean existsByCategoryId(Long categoryId);
}
