package org.example.danceacademy.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    private Long id;
    private User user;
    private DanceClass danceClass;
    private LocalDateTime bookingDate;
    private BookingStatus bookingStatus;
}
