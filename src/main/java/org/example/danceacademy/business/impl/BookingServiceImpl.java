package org.example.danceacademy.business.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.BookingAlreadyExistsException;
import org.example.danceacademy.business.exception.NoAvailableSpotsException;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.BookingRepository;
import org.example.danceacademy.persistence.DanceClassRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final DanceClassRepository danceClassRepository;


    @Override
    public Booking create(Booking booking) {
        Long userId = booking.getUser().getId();
        Long danceClassId = booking.getDanceClass().getId();

        if (bookingRepository.existsByUserIdAndDanceClassId(userId, danceClassId)) {
            Booking existingBooking = bookingRepository.findByDanceClassId(danceClassId).stream()
                    .filter(b -> b.getUser().getId().equals(userId))
                    .findFirst().orElse(null);
            if (existingBooking.getBookingStatus().equals(BookingStatus.CONFIRMED)) {
                throw new BookingAlreadyExistsException("User has already booked this class.");
            } else {
                long confirmedBookings = bookingRepository.countByDanceClassIdAndBookingStatus(danceClassId, BookingStatus.CONFIRMED);
                int classCapacity = danceClassRepository.getCapacityById(danceClassId);
                if (confirmedBookings >= classCapacity) {
                    throw new NoAvailableSpotsException("This class is already full.");
                }

                existingBooking.setBookingStatus(BookingStatus.CONFIRMED);
                return bookingRepository.update(existingBooking.getId(), existingBooking);
            }
        }

        long confirmedBookings = bookingRepository.countByDanceClassIdAndBookingStatus(danceClassId, BookingStatus.CONFIRMED);
        int classCapacity = danceClassRepository.getCapacityById(danceClassId);
        if (confirmedBookings >= classCapacity) {
            throw new NoAvailableSpotsException("This class is already full.");
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        return bookingRepository.create(booking);
    }

    @Override
    public Booking createWaitingBooking(Booking booking) {
        Long userId = booking.getUser().getId();
        Long danceClassId = booking.getDanceClass().getId();

        if (bookingRepository.existsByUserIdAndDanceClassId(userId, danceClassId)) {
            Booking existingBooking = bookingRepository.findByDanceClassId(danceClassId).stream()
                    .filter(b -> b.getUser().getId().equals(userId))
                    .findFirst().orElse(null);
            if (existingBooking.getBookingStatus().equals(BookingStatus.CONFIRMED) || existingBooking.getBookingStatus().equals(BookingStatus.WAITING_FOR_SPOT)) {
                throw new BookingAlreadyExistsException("User has already booked this class.");
            }
            else {
                existingBooking.setBookingStatus(BookingStatus.WAITING_FOR_SPOT);
                return bookingRepository.update(existingBooking.getId(), existingBooking);
            }
        }
        booking.setBookingStatus(BookingStatus.WAITING_FOR_SPOT);
        return bookingRepository.create(booking);
    }

    @Override
    public Booking update(Booking booking) {
        return bookingRepository.update(booking.getId(), booking);
    }

    @Override
    public void cancel(Long bookingId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setBookingStatus(BookingStatus.CANCELLED);
            bookingRepository.update(booking.getId(), booking);
        } else {
            throw new IllegalArgumentException("Booking not found");
        }
    }

    @Override
    public Booking updateBookingTime(Long bookingId, LocalDateTime newBookingTime) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setBookingDate(newBookingTime);
            return bookingRepository.update(bookingId, booking);
        } else {
            throw new IllegalArgumentException("Booking not found");
        }
    }

    @Override
    public Optional<Booking> getById(Long id) {
        return bookingRepository.findById(id);
    }

    @Override
    public List<Booking> getAll() {
        return bookingRepository.findAll();
    }
    @Override
    public List<Booking> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }
    @Override
    public List<Booking> getBookingsByDanceClassId(Long danceClassId) {
        return bookingRepository.findByDanceClassId(danceClassId);
    }
    @Override
    public List<User> getWaitingBookingsByDanceClassId(Long danceClassId) {
        return bookingRepository.findUsersByDanceClassIdAndStatus(danceClassId, BookingStatus.WAITING_FOR_SPOT);
    }

}
