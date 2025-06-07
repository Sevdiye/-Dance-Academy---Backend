package org.example.danceacademy.controller.converters;

import org.example.danceacademy.controller.dto.booking.*;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public final class BookingConverter {

    private BookingConverter() {
    }

    public static Booking createRequestToBooking(CreateBookingRequest request) {
        return new Booking(
                null,
                new User(request.getUserId(), null, null, null, null, null, null), // only ID is needed here
                new DanceClass(request.getDanceClassId(), null, null, null, 0, null,null), // only ID needed
                LocalDateTime.now(),
                BookingStatus.CONFIRMED
        );
    }

    public static CreateBookingResponse bookingToCreateResponse(Booking booking) {
        return new CreateBookingResponse(
                booking.getId(),
                booking.getUser().getId(),
                booking.getDanceClass().getId(),
                booking.getBookingDate(),
                booking.getBookingStatus().name()
        );
    }
    public static GetBookingByIdResponse bookingToGetByIdResponse(Booking booking) {
        return new GetBookingByIdResponse(
                booking.getId(),
                booking.getBookingDate(),
                booking.getBookingStatus().name(),
                booking.getUser().getId(),
                booking.getDanceClass().getId()
        );

    }

    public static List<GetAllBookingsResponse> bookingsToGetAllResponse(List<Booking> bookings) {
        return bookings.stream()
                .map(b -> new GetAllBookingsResponse(
                        b.getId(),
                        b.getBookingDate(),
                        b.getBookingStatus().name(),
                        b.getUser().getId(),
                        b.getDanceClass().getId()))
                .collect(Collectors.toList());
    }

}
