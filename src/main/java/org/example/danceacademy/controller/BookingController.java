package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.controller.converters.BookingConverter;
import org.example.danceacademy.controller.dto.booking.*;
import org.example.danceacademy.domain.Booking;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @RolesAllowed("STUDENT")
    public ResponseEntity<CreateBookingResponse> createBooking(@RequestBody CreateBookingRequest request) {
        Booking booking = BookingConverter.createRequestToBooking(request);
        Booking created = bookingService.create(booking);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BookingConverter.bookingToCreateResponse(created));
    }
    @RolesAllowed("STUDENT")
    @PutMapping("/cancel")
    public ResponseEntity<Void> cancelBooking(@RequestBody CancelBookingRequest request) {
        bookingService.cancel(request.getBookingId());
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
        List<GetAllBookingsResponse> responses = BookingConverter.bookingsToGetAllResponse(bookings);
        return ResponseEntity.ok(responses);
    }



}
