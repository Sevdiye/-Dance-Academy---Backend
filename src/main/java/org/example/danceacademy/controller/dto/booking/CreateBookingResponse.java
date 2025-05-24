package org.example.danceacademy.controller.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingResponse {
    private Long id;
    private Long userId;
    private Long danceClassId;
    private LocalDateTime bookingDate;
    private String bookingStatus;
}