package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.persistence.jpa.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaBooking extends JpaRepository<BookingEntity, Long> {
    List<BookingEntity> findByUser_Id(Long userId);
    boolean existsByUser_IdAndDanceClass_Id(Long userId, Long danceClassId);
    long countByDanceClass_IdAndBookingStatus(Long danceClassId, BookingStatus bookingStatus);
    List<BookingEntity> findByDanceClass_Id(Long danceClassId);

}
