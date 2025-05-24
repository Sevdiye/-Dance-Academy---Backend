package org.example.danceacademy.controller.dto.danceClass;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class CreateDanceClassRequest {
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int capacity;
    private Long categoryId;
}