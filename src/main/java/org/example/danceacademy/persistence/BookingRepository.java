package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Booking create(Booking booking);
    Booking update(Long id, Booking booking);
    Optional<Booking> findById(Long id);
    List<Booking> findAll();
    List<Booking> findByUserId(Long userId);
    boolean existsByUserIdAndDanceClassId(Long userId, Long danceClassId);
    long countByDanceClassIdAndBookingStatus(Long danceClassId, BookingStatus bookingStatus);
    List<Booking> findByDanceClassId(Long danceClassId);
    List<User> findUsersByDanceClassIdAndStatus(Long danceClassId, BookingStatus status);
    List<Booking> findByUserIdAndBookingStatus(Long userId, BookingStatus bookingStatus);
    long countConfirmedBookingsForUserInWeek(Long userId, LocalDateTime startOfWeek, LocalDateTime endOfWeek);
    void cancelBooking(Long bookingId);

}
