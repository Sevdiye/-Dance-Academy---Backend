package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.*;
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
    public ResponseEntity<?> createBooking(@RequestBody CreateBookingRequest request) {
        try {
            Booking booking = BookingConverter.createRequestToBooking(request);
            Booking created = bookingService.create(booking);
            // If we reach here, the booking was successfully created/updated
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BookingConverter.bookingToCreateResponse(created));
        } catch (BookingAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (NoAvailableSpotsException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (InvalidBookingException | UserNotFoundException | DanceClassNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (MembershipException e) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(e.getMessage());
        } catch (BookingLimitExceededException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
        // This generic catch block should only catch truly unexpected errors
        catch (Exception e) {
            log.error("Unexpected error in createBooking: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @PostMapping("/waiting")
    @RolesAllowed("STUDENT")
    public ResponseEntity<?> createWaitingBooking(@RequestBody CreateBookingRequest request) {
        try {
            Booking booking = BookingConverter.createRequestToBooking(request);
            Booking created = bookingService.createWaitingBooking(booking);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(BookingConverter.bookingToCreateResponse(created));
        } catch (BookingAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (InvalidBookingException | UserNotFoundException | DanceClassNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in createWaitingBooking: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @PutMapping("/cancel")
    @RolesAllowed("STUDENT")
    public ResponseEntity<?> cancelBooking(@RequestBody CancelBookingRequest request) {
        try {
            bookingService.cancel(request.getBookingId());
            CompletableFuture.runAsync(() -> {
                try {
                    Optional<Booking> canceledBooking = bookingService.getById(request.getBookingId());
                    if (canceledBooking.isPresent()) {
                        DanceClass danceClass = canceledBooking.get().getDanceClass();
                        List<User> users = bookingService.getWaitingBookingsByDanceClassId(danceClass.getId());
                        log.info("Users on waiting list for dance class {}: {}", danceClass.getId(),
                                users.stream()
                                        .map(user -> String.format("[id=%d, name=%s]", user.getId(), user.getFirstName()))
                                        .collect(Collectors.joining(", "))
                        );
                        for (User currUser : users) {
                            notificationService.createNotification(currUser, danceClass);
                            notificationService.sendNotification(currUser.getId(), 1);
                        }
                    }
                } catch (Exception e) {
                    log.error("Unexpected error in async cancellation notification: {}", e.getMessage(), e);
                }
            });
            return ResponseEntity.noContent().build();
        } catch (InvalidBookingException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in cancelBooking: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        try {
            Booking booking = bookingService.getById(id)
                    .orElseThrow(() -> new InvalidBookingException("Booking not found"));
            return ResponseEntity.ok(BookingConverter.bookingToGetByIdResponse(booking));
        } catch (InvalidBookingException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in getBookingById: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllBookings() {
        try {
            List<Booking> bookings = bookingService.getAll();
            return ResponseEntity.ok(BookingConverter.bookingsToGetAllResponse(bookings));
        } catch (Exception e) {
            log.error("Unexpected error in getAllBookings: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBookingsByUserId(@PathVariable Long userId) {
        try {
            List<Booking> bookings = bookingService.getBookingsByUserId(userId);
            log.info("Fetched bookings for user {}: {}", userId, bookings);
            List<GetAllBookingsResponse> responses = BookingConverter.bookingsToGetAllResponse(bookings);
            log.info("Converted bookings to response DTOs: {}", responses);
            return ResponseEntity.ok(responses);
        } catch (InvalidBookingException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in getBookingsByUserId: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

}
