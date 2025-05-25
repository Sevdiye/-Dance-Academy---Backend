package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Booking create(Booking booking);
    Booking update(Long id, Booking booking);
    Optional<Booking> findById(Long id);
    List<Booking> findAll();
    List<Booking> findByUserId(Long userId);

}