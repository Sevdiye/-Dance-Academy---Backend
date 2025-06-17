package org.example.danceacademy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.BookingAlreadyExistsException;
import org.example.danceacademy.business.exception.NoAvailableSpotsException;
import org.example.danceacademy.business.impl.NotificationService;
import org.example.danceacademy.configuration.security.token.TokenDecoder;
import org.example.danceacademy.controller.converters.BookingConverter;
import org.example.danceacademy.controller.dto.booking.CancelBookingRequest;
import org.example.danceacademy.controller.dto.booking.CreateBookingRequest;
import org.example.danceacademy.controller.dto.booking.CreateBookingResponse;
import org.example.danceacademy.controller.dto.booking.GetAllBookingsResponse;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.User;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@Tag("integration")
class BookingControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TokenDecoder accessTokenDecoder;


    private Booking createMockBooking(Long id) {
        Booking booking = new Booking();
        booking.setId(id);
        DanceClass danceClass = new DanceClass();
        danceClass.setId(1L);
        booking.setDanceClass(danceClass);
        User user = new User();
        user.setId(1L);
        booking.setUser(user);
        return booking;
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void createBooking_WhenValidRequest_ShouldReturn201CreatedWithBookingStatus() throws Exception {
        // Arrange
        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(1L);
        request.setDanceClassId(1L);

        Booking mockBooking = new Booking();
        mockBooking.setId(100L);

        // Prepare expected response
        CreateBookingResponse expectedResponse = new CreateBookingResponse(
                100L,
                1L,
                1L,
                LocalDateTime.of(2025, 6, 17, 12, 0, 0),
                "CONFIRMED"
        );

        // Mock static methods of BookingConverter
        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.createRequestToBooking(any(CreateBookingRequest.class)))
                    .thenReturn(mockBooking);
            converter.when(() -> BookingConverter.bookingToCreateResponse(any(Booking.class)))
                    .thenReturn(expectedResponse);

            when(bookingService.create(any(Booking.class))).thenReturn(mockBooking);

            // Act & Assert
            mockMvc.perform(post("/bookings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(100L))
                    .andExpect(jsonPath("$.userId").value(1L))
                    .andExpect(jsonPath("$.danceClassId").value(1L))
                    .andExpect(jsonPath("$.bookingStatus").value("CONFIRMED"));
        }
    }
    @Test
    @WithMockUser(roles = "STUDENT")
    void cancelBooking_WhenInvalid_ShouldReturn404NotFound() throws Exception {
        CancelBookingRequest req = new CancelBookingRequest();
        req.setBookingId(999L);

        doThrow(new org.example.danceacademy.business.exception.InvalidBookingException("Not found"))
                .when(bookingService).cancel(999L);

        mockMvc.perform(put("/bookings/cancel")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }
    @Test
    @WithMockUser(roles = "STUDENT")
    void createBooking_WhenBookingAlreadyExists_ShouldReturn409Conflict() throws Exception {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(1L);
        request.setDanceClassId(1L);

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.createRequestToBooking(any(CreateBookingRequest.class)))
                    .thenReturn(new Booking());

            when(bookingService.create(any(Booking.class)))
                    .thenThrow(new BookingAlreadyExistsException("Booking already exists"));

            mockMvc.perform(post("/bookings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict());
        }
    }
    @Test
    @WithMockUser(roles = "STUDENT")
    void createBooking_WhenNoAvailableSpots_ShouldReturn403Forbidden() throws Exception {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(1L);
        request.setDanceClassId(1L);

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.createRequestToBooking(any(CreateBookingRequest.class)))
                    .thenReturn(new Booking());

            when(bookingService.create(any(Booking.class)))
                    .thenThrow(new NoAvailableSpotsException("No spots"));

            mockMvc.perform(post("/bookings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

//    @Test
//    void getBookingById_WhenExists_ShouldReturn200Ok() throws Exception {
//        Booking mockBooking = createMockBooking(100L);
//
//        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
//            when(bookingService.getById(100L)).thenReturn(Optional.of(mockBooking));
//            converter.when(() -> BookingConverter.bookingToGetByIdResponse(any(Booking.class)))
//                    .thenReturn(new Object() { public Long id = 100L; });
//
//            mockMvc.perform(get("/bookings/100"))
//                    .andExpect(status().isOk());
//        }
//    }
//
//    @Test
//    void getBookingById_WhenNotExists_ShouldReturn404NotFound() throws Exception {
//        when(bookingService.getById(999L)).thenReturn(Optional.empty());
//
//        mockMvc.perform(get("/bookings/999"))
//                .andExpect(status().isNotFound()); // Should return 404 Not Found
//    }
//
//    @Test
//    void getAllBookings_ShouldReturn200Ok() throws Exception {
//        List<Booking> bookings = List.of(createMockBooking(100L), createMockBooking(101L));
//
//        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
//            when(bookingService.getAll()).thenReturn(bookings);
//            converter.when(() -> BookingConverter.bookingsToGetAllResponse(any()))
//                    .thenReturn(List.of(new GetAllBookingsResponse(), new GetAllBookingsResponse()));
//
//            mockMvc.perform(get("/bookings"))
//                    .andExpect(status().isOk()); // Should return 200 OK
//        }
//    }
//
//    @Test
//    void getBookingsByUserId_ShouldReturn200Ok() throws Exception {
//        List<Booking> bookings = List.of(createMockBooking(100L));
//
//        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
//            when(bookingService.getBookingsByUserId(1L)).thenReturn(bookings);
//            converter.when(() -> BookingConverter.bookingsToGetAllResponse(any()))
//                    .thenReturn(List.of(new GetAllBookingsResponse()));
//
//            mockMvc.perform(get("/bookings/user/1"))
//                    .andExpect(status().isOk()); // Should return 200 OK
//        }
//    }
//
//    @Test
//    void getBookingsByUserId_WhenInvalid_ShouldReturn400BadRequest() throws Exception {
//        when(bookingService.getBookingsByUserId(999L))
//                .thenThrow(new org.example.danceacademy.business.exception.InvalidBookingException("Invalid user"));
//
//        mockMvc.perform(get("/bookings/user/999"))
//                .andExpect(status().isBadRequest()); // Should return 400 Bad Request
//    }
}
