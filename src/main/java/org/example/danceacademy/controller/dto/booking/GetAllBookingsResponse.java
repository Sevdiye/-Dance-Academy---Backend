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
    private LocalDateTime bookingDate;
    private String bookingStatus;
    private Long userId;
    private Long danceClassId;
}