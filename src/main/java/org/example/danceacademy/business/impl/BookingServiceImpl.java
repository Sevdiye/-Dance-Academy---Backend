package org.example.danceacademy.business.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.*;
import org.example.danceacademy.configuration.security.token.AccessToken;
import org.example.danceacademy.domain.*;
import org.example.danceacademy.persistence.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final DanceClassRepository danceClassRepository;
    private final UserRepository userRepository;
    private final AccessToken requestAccessToken;

    @Override
    public Booking create(Booking booking) {
        try {
            if (booking == null || booking.getUser() == null || booking.getDanceClass() == null) {
                throw new InvalidBookingException("Booking, user, or dance class must not be null.");
            }
            Long userId = booking.getUser().getId();
            Long danceClassId = booking.getDanceClass().getId();

            userRepository.get(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found."));

            DanceClass danceClass = danceClassRepository.findById(danceClassId)
                    .orElseThrow(() -> new DanceClassNotFoundException("Dance class not found."));
            if (danceClass.getStatus() == DanceClassStatus.CANCELLED) {
                throw new InvalidBookingException("User has already booked this class.");
            }



            if (bookingRepository.existsByUserIdAndDanceClassId(userId, danceClassId)) {
                Booking existingBooking = bookingRepository.findByDanceClassId(danceClassId).stream()
                        .filter(b -> b.getUser().getId().equals(userId))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("Inconsistent booking state."));

                if (existingBooking.getBookingStatus() == BookingStatus.CONFIRMED) {
                    throw new BookingAlreadyExistsException("User has already booked this class.");
                } else {
                    checkClassCapacity(danceClassId);
                    existingBooking.setBookingStatus(BookingStatus.CONFIRMED);
                    return bookingRepository.update(existingBooking.getId(), existingBooking);
                }
            }

            checkClassCapacity(danceClassId);
            booking.setBookingStatus(BookingStatus.CONFIRMED);
            return bookingRepository.create(booking);

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during booking creation.", e);
        }
    }

    @Override
    public Booking createWaitingBooking(Booking booking) {
        try {
            if (booking == null || booking.getUser() == null || booking.getDanceClass() == null) {
                throw new InvalidBookingException("Booking, user, or dance class must not be null.");
            }
            Long userId = booking.getUser().getId();
            Long danceClassId = booking.getDanceClass().getId();

            userRepository.get(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found."));
            danceClassRepository.findById(danceClassId)
                    .orElseThrow(() -> new DanceClassNotFoundException("Dance class not found."));

            if (bookingRepository.existsByUserIdAndDanceClassId(userId, danceClassId)) {
                Booking existingBooking = bookingRepository.findByDanceClassId(danceClassId).stream()
                        .filter(b -> b.getUser().getId().equals(userId))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("Inconsistent booking state."));

                if (existingBooking.getBookingStatus() == BookingStatus.CONFIRMED ||
                        existingBooking.getBookingStatus() == BookingStatus.WAITING_FOR_SPOT) {
                    throw new BookingAlreadyExistsException("User has already booked this class.");
                } else {
                    existingBooking.setBookingStatus(BookingStatus.WAITING_FOR_SPOT);
                    return bookingRepository.update(existingBooking.getId(), existingBooking);
                }
            }
            booking.setBookingStatus(BookingStatus.WAITING_FOR_SPOT);
            return bookingRepository.create(booking);

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during waiting booking creation.", e);
        }
    }

    @Override
    public Booking update(Booking booking) {
        try {
            if (booking == null || booking.getId() == null) {
                throw new InvalidBookingException("Booking or booking ID must not be null.");
            }
            return bookingRepository.update(booking.getId(), booking);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during booking update.", e);
        }
    }

    @Override
    public void cancel(Long bookingId) {
        try {
            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new InvalidBookingException("Booking not found."));
            if (!Objects.equals(requestAccessToken.getUserId(), booking.getUser().getId())) {
                throw new UnauthorizedDataAccessException();
            }
            booking.setBookingStatus(BookingStatus.CANCELLED);
            bookingRepository.update(booking.getId(), booking);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during booking cancellation.", e);
        }
    }

    @Override
    public Optional<Booking> getById(Long id) {
        if (id == null) throw new InvalidBookingException("Booking ID must not be null.");
        return bookingRepository.findById(id);
    }

    @Override
    public List<Booking> getAll() {
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getBookingsByUserId(Long userId) {
        if (userId == null) throw new InvalidBookingException("User ID must not be null.");
        return bookingRepository.findByUserId(userId);
    }

    @Override
    public List<Booking> getBookingsByDanceClassId(Long danceClassId) {
        if (danceClassId == null) throw new InvalidBookingException("Dance class ID must not be null.");
        return bookingRepository.findByDanceClassId(danceClassId);
    }

    @Override
    public List<User> getWaitingBookingsByDanceClassId(Long danceClassId) {
        if (danceClassId == null) throw new InvalidBookingException("Dance class ID must not be null.");
        return bookingRepository.findUsersByDanceClassIdAndStatus(danceClassId, BookingStatus.WAITING_FOR_SPOT);
    }

    private void checkClassCapacity(Long danceClassId) {
        long confirmedBookings = bookingRepository.countByDanceClassIdAndBookingStatus(danceClassId, BookingStatus.CONFIRMED);
        int classCapacity = danceClassRepository.getCapacityById(danceClassId);
        if (confirmedBookings >= classCapacity) {
            throw new NoAvailableSpotsException("This class is already full.");
        }
    }
}
