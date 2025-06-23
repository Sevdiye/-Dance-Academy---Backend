// src/main/java/org/example/danceacademy/persistence/jpa/converters/DanceClassEntityConverter.java
package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.persistence.jpa.entity.DanceClassEntity;
import org.example.danceacademy.persistence.jpa.entity.CategoryEntity; // Make sure this is imported
import org.example.danceacademy.domain.Category; // Make sure this is imported

public class DanceClassEntityConverter {

    private DanceClassEntityConverter() {} // Private constructor for utility class

    public static DanceClassEntity domainToEntity(DanceClass domain) {
        if (domain == null) {
            return null;
        }
        DanceClassEntity entity = new DanceClassEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setStartTime(domain.getStartTime());
        entity.setEndTime(domain.getEndTime());
        entity.setCapacity(domain.getCapacity());
        entity.setCategory(CategoryEntityConverter.domainToEntity(domain.getCategory()));
        entity.setStatus(domain.getStatus());
        return entity;
    }


    public static DanceClass entityToDomain(DanceClassEntity entity) {
        if (entity == null) {
            return null;
        }
        return new DanceClass(
                entity.getId(),
                entity.getName(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getCapacity(),
                // Use CategoryEntityConverter and handle null
                CategoryEntityConverter.entityToDomain(entity.getCategory()),
                entity.getStatus()
        );
    }
}
