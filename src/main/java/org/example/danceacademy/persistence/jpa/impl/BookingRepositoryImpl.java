package org.example.danceacademy.persistence.jpa.impl;

import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.BookingRepository;
import org.example.danceacademy.persistence.jpa.JpaBooking;
import org.example.danceacademy.persistence.jpa.converters.BookingEntityConverter;
import org.example.danceacademy.persistence.jpa.converters.UserEntityConverter;
import org.example.danceacademy.persistence.jpa.entity.BookingEntity;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class BookingRepositoryImpl implements BookingRepository {

    private final JpaBooking jpaBooking;

    public BookingRepositoryImpl(JpaBooking jpaBooking) {
        this.jpaBooking = jpaBooking;
    }

    @Override
    public Booking create(Booking booking) {
        BookingEntity entity = BookingEntityConverter.domainToEntity(booking);
        BookingEntity saved = jpaBooking.save(entity);
        return BookingEntityConverter.entityToDomain(saved);
    }

    @Override
    public Booking update(Long id, Booking booking) {
        BookingEntity entity = BookingEntityConverter.domainToEntity(booking);
        entity.setId(id);
        BookingEntity updated = jpaBooking.save(entity);
        return BookingEntityConverter.entityToDomain(updated);
    }
    @Override
    public void cancelBooking(Long bookingId) {
        jpaBooking.findById(bookingId).ifPresent(entity -> {
            entity.setBookingStatus(BookingStatus.CANCELLED);
            jpaBooking.save(entity);
        });
    }

    @Override
    public Optional<Booking> findById(Long id) {
        return jpaBooking.findById(id)
                .map(BookingEntityConverter::entityToDomain);
    }

    @Override
    public List<Booking> findAll() {
        return jpaBooking.findAll()
                .stream()
                .map(BookingEntityConverter::entityToDomain)
                .collect(Collectors.toList());
    }
    @Override
    public List<Booking> findByUserId(Long userId) {
        return jpaBooking.findByUser_Id(userId)
                .stream()
                .map(BookingEntityConverter::entityToDomain)
                .collect(Collectors.toList());
    }
    @Override
    public boolean existsByUserIdAndDanceClassId(Long userId, Long danceClassId) {
        return jpaBooking.existsByUser_IdAndDanceClass_Id(userId, danceClassId);
    }

    @Override
    public long countByDanceClassIdAndBookingStatus(Long danceClassId, BookingStatus bookingStatus) {
        return jpaBooking.countByDanceClass_IdAndBookingStatus(danceClassId, bookingStatus);
    }
    @Override
    public List<Booking> findByDanceClassId(Long danceClassId) {
        return jpaBooking.findByDanceClass_Id(danceClassId)
                .stream()
                .map(BookingEntityConverter::entityToDomain)
                .collect(Collectors.toList());
    }
    @Override
    public List<User> findUsersByDanceClassIdAndStatus(Long danceClassId, BookingStatus status) {
        return jpaBooking.findUsersByDanceClassIdAndBookingStatus(danceClassId, status)
                .stream()
                .map(UserEntityConverter::entityToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Booking> findByUserIdAndBookingStatus(Long userId, BookingStatus bookingStatus) {
        return jpaBooking.findByUser_IdAndBookingStatus(userId, bookingStatus)
                .stream()
                .map(BookingEntityConverter::entityToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countConfirmedBookingsForUserInWeek(Long userId, LocalDateTime startOfWeek, LocalDateTime endOfWeek) {
        return jpaBooking.countByUser_IdAndBookingStatusAndDanceClass_StartTimeBetween(
                userId, BookingStatus.CONFIRMED, startOfWeek, endOfWeek
        );
    }

}
