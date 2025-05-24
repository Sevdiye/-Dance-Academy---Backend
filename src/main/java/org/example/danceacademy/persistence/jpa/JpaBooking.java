package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaBooking extends JpaRepository<BookingEntity, Long> {
}
