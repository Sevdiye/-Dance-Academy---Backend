package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.DanceClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaDanceClass extends JpaRepository<DanceClassEntity, Long> {
}
