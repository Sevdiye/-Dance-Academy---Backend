package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.persistence.jpa.entity.BookingEntity;
import org.example.danceacademy.persistence.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface JpaBooking extends JpaRepository<BookingEntity, Long> {
    List<BookingEntity> findByUser_Id(Long userId);
    boolean existsByUser_IdAndDanceClass_Id(Long userId, Long danceClassId);
    long countByDanceClass_IdAndBookingStatus(Long danceClassId, BookingStatus bookingStatus);
    List<BookingEntity> findByDanceClass_Id(Long danceClassId);
    @Query("SELECT b.user FROM BookingEntity b WHERE b.danceClass.id = :danceClassId AND b.bookingStatus = :status")
    List<UserEntity> findUsersByDanceClassIdAndBookingStatus(@Param("danceClassId") Long danceClassId, @Param("status") BookingStatus status);
    List<BookingEntity> findByUser_IdAndBookingStatus(Long userId, BookingStatus bookingStatus);
    long countByUser_IdAndBookingStatusAndDanceClass_StartTimeBetween(
            Long userId, BookingStatus bookingStatus, LocalDateTime startDate, LocalDateTime endDate);
}
