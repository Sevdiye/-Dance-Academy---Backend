package org.example.danceacademy.business;

import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingService {
    Booking create(Booking booking);
    Booking update(Booking booking);
    void cancel(Long bookingId);
    Optional<Booking> getById(Long id);
    List<Booking> getAll();
    List<Booking> getBookingsByUserId(Long userId);
    List<Booking> getBookingsByDanceClassId(Long danceClassId);
    Booking createWaitingBooking(Booking booking);
    List<User> getWaitingBookingsByDanceClassId(Long danceClassId);

}
