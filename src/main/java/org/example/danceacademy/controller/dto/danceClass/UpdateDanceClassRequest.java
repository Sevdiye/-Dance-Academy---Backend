package org.example.danceacademy.controller.dto.danceClass;

import lombok.Data;
import org.example.danceacademy.domain.DanceClassStatus;

import java.time.LocalDateTime;

@Data
public class UpdateDanceClassRequest {
    private Long id;
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int capacity;
    private Long categoryId;
    private DanceClassStatus status;
}