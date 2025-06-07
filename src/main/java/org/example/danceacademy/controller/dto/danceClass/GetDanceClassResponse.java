package org.example.danceacademy.controller.dto.danceClass;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.danceacademy.domain.DanceClassStatus;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class GetDanceClassResponse {
    private Long id;
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int capacity;
    private Long categoryId;
    private String categoryName;
    private DanceClassStatus status;
}
