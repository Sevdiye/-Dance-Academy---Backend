package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaBooking extends JpaRepository<BookingEntity, Long> {
    List<BookingEntity> findByUser_Id(Long userId);
}
