
package org.example.danceacademy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.BookingAlreadyExistsException;
import org.example.danceacademy.business.exception.InvalidBookingException;
import org.example.danceacademy.business.exception.NoAvailableSpotsException;
import org.example.danceacademy.business.impl.NotificationService;
import org.example.danceacademy.configuration.security.token.TokenDecoder;
import org.example.danceacademy.controller.converters.BookingConverter;
import org.example.danceacademy.controller.dto.booking.CancelBookingRequest;
import org.example.danceacademy.controller.dto.booking.CreateBookingRequest;
import org.example.danceacademy.controller.dto.booking.CreateBookingResponse;
import org.example.danceacademy.controller.dto.booking.GetAllBookingsResponse;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.BookingStatus;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.core.StringContains.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@Tag("integration")
class BookingControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TokenDecoder accessTokenDecoder;

    private static final LocalDateTime MOCK_BOOKING_DATE = LocalDateTime.of(2025, 6, 25, 10, 0, 0);


    private Booking createMockBooking(Long id, Long userId, Long danceClassId, BookingStatus status) {
        Booking booking = new Booking();
        booking.setId(id);

        User user = new User();
        user.setId(userId);
        booking.setUser(user);

        DanceClass danceClass = new DanceClass();
        danceClass.setId(danceClassId);
        // Set capacity and start time for the dance class if needed for specific tests
        danceClass.setCapacity(10);
        danceClass.setStartTime(LocalDateTime.now().plusDays(1));
        booking.setDanceClass(danceClass);

        booking.setBookingDate(MOCK_BOOKING_DATE); // Use the fixed mock date
        booking.setBookingStatus(status); // Set the booking status

        return booking;
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void cancelBooking_WhenInvalid_ShouldReturn404NotFound() throws Exception {
        // Arrange
        CancelBookingRequest req = new CancelBookingRequest();
        req.setBookingId(999L);

        doThrow(new InvalidBookingException("Booking not found"))
                .when(bookingService).cancel(999L);

        // Act & Assert
        mockMvc.perform(put("/bookings/cancel")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Booking not found"));
    }


    @Test
    @WithMockUser(roles = "STUDENT")
    void createBooking_WhenBookingAlreadyExists_ShouldReturn409Conflict() throws Exception {
        // Arrange
        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(1L);
        request.setDanceClassId(1L);

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.createRequestToBooking(any(CreateBookingRequest.class)))
                    .thenReturn(new Booking());

            when(bookingService.create(any(Booking.class)))
                    .thenThrow(new BookingAlreadyExistsException("Booking already exists"));

            // Act & Assert
            mockMvc.perform(post("/bookings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(content().string(containsString("Booking already exists")));
        }
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void createBooking_WhenNoAvailableSpots_ShouldReturn403Forbidden() throws Exception {
        // Arrange
        CreateBookingRequest request = new CreateBookingRequest();
        request.setUserId(01L);
        request.setDanceClassId(1L);

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.createRequestToBooking(any(CreateBookingRequest.class)))
                    .thenReturn(new Booking());

            when(bookingService.create(any(Booking.class)))
                    .thenThrow(new NoAvailableSpotsException("No spots"));

            // Act & Assert
            mockMvc.perform(post("/bookings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden())
                    .andExpect(content().string(containsString("No spots")));
        }
    }

    @Test
    @WithMockUser(roles = {"STUDENT", "ADMIN"})
    void getBookingById_WhenBookingDoesNotExist_ShouldReturn404NotFound() throws Exception {
        // Arrange
        Long nonExistentBookingId = 999L;
        when(bookingService.getById(nonExistentBookingId)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/bookings/{id}", nonExistentBookingId))
                .andExpect(status().isNotFound()) // Expect HTTP 404 Not Found
                .andExpect(content().string("Booking not found"));
    }

    @Test
    @WithMockUser(roles = {"STUDENT", "ADMIN"})
    void getAllBookings_WhenBookingsExist_ShouldReturn200OkWithListOfBookings() throws Exception {
        // Arrange
        List<Booking> mockBookings = List.of(
                createMockBooking(1L, 10L, 100L, BookingStatus.CONFIRMED),
                createMockBooking(2L, 11L, 101L, BookingStatus.WAITING_FOR_SPOT)
        );

        List<GetAllBookingsResponse> expectedResponses = List.of(
                new GetAllBookingsResponse(1L, MOCK_BOOKING_DATE, "CONFIRMED", 10L, 100L,
                        "Mock Dance Class 1", "Ballet", LocalDateTime.of(2025, 7, 1, 18, 0), LocalDateTime.of(2025, 7, 1, 19, 0)),
                new GetAllBookingsResponse(2L, MOCK_BOOKING_DATE, "WAITING_FOR_SPOT", 11L, 101L,
                        "Mock Dance Class 2", "Hip Hop", LocalDateTime.of(2025, 7, 2, 19, 0), LocalDateTime.of(2025, 7, 2, 20, 0))
        );

        when(bookingService.getAll()).thenReturn(mockBookings);

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.bookingsToGetAllResponse(anyList()))
                    .thenReturn(expectedResponses);

            // Act & Assert
            mockMvc.perform(get("/bookings"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1L))
                    .andExpect(jsonPath("$[0].userId").value(10L))
                    .andExpect(jsonPath("$[0].danceClassId").value(100L))
                    .andExpect(jsonPath("$[0].bookingStatus").value("CONFIRMED"))
                    .andExpect(jsonPath("$[0].danceClassName").value("Mock Dance Class 1"))
                    .andExpect(jsonPath("$[0].categoryName").value("Ballet"))
                    .andExpect(jsonPath("$[0].classStartTime").value("2025-07-01T18:00:00"))
                    .andExpect(jsonPath("$[0].classEndTime").value("2025-07-01T19:00:00"))
                    .andExpect(jsonPath("$[1].id").value(2L))
                    .andExpect(jsonPath("$[1].userId").value(11L))
                    .andExpect(jsonPath("$[1].danceClassId").value(101L))
                    .andExpect(jsonPath("$[1].bookingStatus").value("WAITING_FOR_SPOT"))
                    .andExpect(jsonPath("$[1].danceClassName").value("Mock Dance Class 2"))
                    .andExpect(jsonPath("$[1].categoryName").value("Hip Hop"))
                    .andExpect(jsonPath("$[1].classStartTime").value("2025-07-02T19:00:00"))
                    .andExpect(jsonPath("$[1].classEndTime").value("2025-07-02T20:00:00"));
        }
    }

    @Test
    @WithMockUser(roles = {"STUDENT", "ADMIN"})
    void getAllBookings_WhenNoBookingsExist_ShouldReturn200OkWithEmptyList() throws Exception {
        // Arrange
        when(bookingService.getAll()).thenReturn(List.of());

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.bookingsToGetAllResponse(anyList()))
                    .thenReturn(List.of());

            // Act & Assert
            mockMvc.perform(get("/bookings"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    @Test
    @WithMockUser(roles = {"STUDENT", "ADMIN"})
    void getBookingsByUserId_WhenBookingsExist_ShouldReturn200OkWithUserBookings() throws Exception {
        // Arrange
        Long userId = 1L;
        List<Booking> mockBookings = List.of(
                createMockBooking(1L, userId, 100L, BookingStatus.CONFIRMED),
                createMockBooking(2L, userId, 101L, BookingStatus.CANCELLED)
        );

        List<GetAllBookingsResponse> expectedResponses = List.of(
                new GetAllBookingsResponse(1L, MOCK_BOOKING_DATE, "CONFIRMED", userId, 100L,
                        "User Dance Class 1", "Jazz", LocalDateTime.of(2025, 7, 3, 17, 0), LocalDateTime.of(2025, 7, 3, 18, 0)),
                new GetAllBookingsResponse(2L, MOCK_BOOKING_DATE, "CANCELLED", userId, 101L,
                        "User Dance Class 2", "Ballet", LocalDateTime.of(2025, 7, 4, 16, 0), LocalDateTime.of(2025, 7, 4, 17, 0))
        );

        when(bookingService.getBookingsByUserId(userId)).thenReturn(mockBookings);

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.bookingsToGetAllResponse(anyList()))
                    .thenReturn(expectedResponses);

            // Act & Assert
            mockMvc.perform(get("/bookings/user/{userId}", userId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].userId").value(userId))
                    .andExpect(jsonPath("$[0].danceClassName").value("User Dance Class 1"))
                    .andExpect(jsonPath("$[1].userId").value(userId))
                    .andExpect(jsonPath("$[1].danceClassName").value("User Dance Class 2"));
        }
    }

    @Test
    @WithMockUser(roles = {"STUDENT", "ADMIN"})
    void getBookingsByUserId_WhenNoBookingsExistForUser_ShouldReturn200OkWithEmptyList() throws Exception {
        // Arrange
        Long userId = 999L;
        when(bookingService.getBookingsByUserId(userId)).thenReturn(List.of());

        try (MockedStatic<BookingConverter> converter = mockStatic(BookingConverter.class)) {
            converter.when(() -> BookingConverter.bookingsToGetAllResponse(anyList()))
                    .thenReturn(List.of());

            // Act & Assert
            mockMvc.perform(get("/bookings/user/{userId}", userId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }
}