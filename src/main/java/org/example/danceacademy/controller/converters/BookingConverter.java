package org.example.danceacademy.controller.converters;

import org.example.danceacademy.controller.dto.booking.*;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class BookingConverter {

    private BookingConverter() {
    }

    public static Booking createRequestToBooking(CreateBookingRequest request) {
        return new Booking(
                null,
                new User(request.getUserId(), null, null, null, null, null, null),
                new DanceClass(request.getDanceClassId(), null, null, null, 0, null,null),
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

        List<GetAllBookingsResponse> bookingResponses = new ArrayList<>();
        for (Booking booking : bookings) {
            bookingResponses.add(GetAllBookingsResponse.builder()
                    .id(booking.getId())
                    .bookingDate(booking.getBookingDate())
                    .bookingStatus(booking.getBookingStatus().name())
                    .userId(booking.getUser().getId())
                    .danceClassId(booking.getDanceClass().getId())
                    .danceClassName(booking.getDanceClass().getName())
                    .classStartTime(booking.getDanceClass().getStartTime())
                    .classEndTime(booking.getDanceClass().getEndTime())
                    .categoryName(booking.getDanceClass().getCategory() != null ? booking.getDanceClass().getCategory().getName() : null)
                    .build());
        }
        return bookingResponses;
    }


}
