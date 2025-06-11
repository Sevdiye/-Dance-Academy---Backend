package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.BookingAlreadyExistsException;
import org.example.danceacademy.business.exception.NoAvailableSpotsException;
import org.example.danceacademy.business.exception.UnauthorizedDataAccessException;
import org.example.danceacademy.business.impl.NotificationService;
import org.example.danceacademy.controller.converters.BookingConverter;
import org.example.danceacademy.controller.dto.booking.*;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final NotificationService notificationService;
    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    @PostMapping
    @RolesAllowed("STUDENT")
    public ResponseEntity<CreateBookingResponse> createBooking(@RequestBody CreateBookingRequest request) {
        try {
            Booking booking = BookingConverter.createRequestToBooking(request);
            Booking created = bookingService.create(booking);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BookingConverter.bookingToCreateResponse(created));
        }
        catch(BookingAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
        catch (NoAvailableSpotsException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

    }
    @PostMapping("/waiting")
    @RolesAllowed("STUDENT")
    public ResponseEntity<CreateBookingResponse> createWaitingBooking(@RequestBody CreateBookingRequest request) {
        try {
            Booking booking = BookingConverter.createRequestToBooking(request);
            Booking created = bookingService.createWaitingBooking(booking);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BookingConverter.bookingToCreateResponse(created));
        } catch(BookingAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @RolesAllowed("STUDENT")
    @PutMapping("/cancel")
    public ResponseEntity<Void> cancelBooking(@RequestBody CancelBookingRequest request) {
        bookingService.cancel(request.getBookingId());
        CompletableFuture.runAsync(() -> {
            try {
                Optional<Booking> canceledBooking = bookingService.getById(request.getBookingId());
                DanceClass danceClass = canceledBooking.get().getDanceClass();
                List<User> users = bookingService.getWaitingBookingsByDanceClassId(canceledBooking.get().getDanceClass().getId());
                log.info("Users on waiting list for dance class {}: {}", danceClass.getId(),
                        users.stream()
                                .map(user -> String.format("[id=%d, name=%s]", user.getId(), user.getFirstName()))
                                .collect(Collectors.joining(", "))
                );
                for (User currUser : users) {
                    notificationService.createNotification(currUser, danceClass);
                    notificationService.sendNotification(currUser.getId(), 1);
                }
            } catch (Exception e) {
                log.error("Unexpected error: {}", e.getMessage(), e);
            }
        });
        return ResponseEntity.noContent().build();
    }
    @RolesAllowed("STUDENT")
    @PutMapping("/update-time")
    public ResponseEntity<Void> updateBookingTime(@RequestBody UpdateBookingTimeRequest request) {
        bookingService.updateBookingTime(request.getBookingId(), request.getNewBookingDate());
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}")
    public ResponseEntity<GetBookingByIdResponse> getBookingById(@PathVariable Long id) {
        Booking booking = bookingService.getById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        return ResponseEntity.ok(BookingConverter.bookingToGetByIdResponse(booking));
    }

    @GetMapping
    public ResponseEntity<List<GetAllBookingsResponse>> getAllBookings() {
        List<Booking> bookings = bookingService.getAll();
        return ResponseEntity.ok(BookingConverter.bookingsToGetAllResponse(bookings));
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GetAllBookingsResponse>> getBookingsByUserId(@PathVariable Long userId) {
        List<Booking> bookings = bookingService.getBookingsByUserId(userId);
        log.info("Fetched bookings for user {}: {}", userId, bookings);
        List<GetAllBookingsResponse> responses = BookingConverter.bookingsToGetAllResponse(bookings);
        log.info("Converted bookings to response DTOs: {}", responses);
        return ResponseEntity.ok(responses);
    }



}
