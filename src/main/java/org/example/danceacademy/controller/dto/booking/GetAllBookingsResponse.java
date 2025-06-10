package org.example.danceacademy.controller.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetAllBookingsResponse {
    private Long id;

    // Booking-related
    private LocalDateTime bookingDate;
    private String bookingStatus;

    // User-related
    private Long userId;

    // Class-related
    private Long danceClassId;
    private String danceClassName;
    private String categoryName;
    private LocalDateTime classStartTime;
    private LocalDateTime classEndTime;
}
