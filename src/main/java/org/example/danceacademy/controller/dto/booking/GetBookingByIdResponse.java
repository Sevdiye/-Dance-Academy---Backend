package org.example.danceacademy.controller.dto.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class GetBookingByIdResponse {
    private Long id;
    private LocalDateTime bookingDate;
    private String bookingStatus;
    private Long userId;
    private Long danceClassId;
}