package org.example.danceacademy.controller.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor


public class CategoryOccupancyDTO {
    private String category;
    private double avgOccupancy;
}
