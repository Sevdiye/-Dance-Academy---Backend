package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.persistence.jpa.entity.DanceClassEntity;
import org.example.danceacademy.persistence.jpa.entity.CategoryEntity;
import org.example.danceacademy.domain.Category;

public class DanceClassEntityConverter {

    public static DanceClassEntity domainToEntity(DanceClass domain, CategoryEntity categoryEntity) {
        return new DanceClassEntity(
                domain.getId(),
                domain.getName(),
                domain.getStartTime(),
                domain.getEndTime(),
                domain.getCapacity(),
                categoryEntity,
                domain.getStatus()
        );
    }

    public static DanceClass entityToDomain(DanceClassEntity entity) {
        return new DanceClass(
                entity.getId(),
                entity.getName(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getCapacity(),
                new Category(
                        entity.getCategory().getId(),
                        entity.getCategory().getName()
                ),
                entity.getStatus()
        );
    }
}
