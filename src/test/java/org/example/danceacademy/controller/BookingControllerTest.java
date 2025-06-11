package org.example.danceacademy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.impl.NotificationService;
import org.example.danceacademy.controller.dto.booking.CancelBookingRequest;
import org.example.danceacademy.controller.dto.booking.CreateBookingRequest;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("integration")
class BookingControllerIntegrationTest {

//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private BookingService bookingService;
//
//    @MockBean
//    private NotificationService notificationService;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    private User user;
//    private DanceClass danceClass;
//    private Booking booking;
//
//    @BeforeEach
//    void setUp() {
//        user = User.builder().id(1L).firstName("Anna").build();
//        danceClass = DanceClass.builder().id(2L).name("Salsa").build();
//        booking = Booking.builder()
//                .id(10L)
//                .user(user)
//                .danceClass(danceClass)
//                .bookingStatus(BookingStatus.CONFIRMED)
//                .bookingDate(LocalDateTime.now())
//                .build();
//    }
//
//    @Test
//    void createBooking_shouldReturnCreated_whenBookingIsSuccessful() throws Exception {
//        CreateBookingRequest request = CreateBookingRequest.builder()
//                .userId(user.getId())
//                .danceClassId(danceClass.getId())
//                .build();
//
//        when(bookingService.create(any(Booking.class))).thenReturn(booking);
//
//        mockMvc.perform(post("/bookings")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.id", is(10)));
//    }
//
//    @Test
//    void createBooking_shouldReturnBadRequest_whenAlreadyBooked() throws Exception {
//        CreateBookingRequest request = CreateBookingRequest.builder()
//                .userId(user.getId())
//                .danceClassId(danceClass.getId())
//                .build();
//
//        when(bookingService.create(any(Booking.class)))
//                .thenThrow(new org.example.danceacademy.business.exception.BookingAlreadyExistsException("Already booked"));
//
//        mockMvc.perform(post("/bookings")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void getBookingById_shouldReturnBooking_whenExists() throws Exception {
//        when(bookingService.getById(10L)).thenReturn(Optional.of(booking));
//
//        mockMvc.perform(get("/bookings/10"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.id", is(10)))
//                .andExpect(jsonPath("$.userId", is(1)))
//                .andExpect(jsonPath("$.danceClassId", is(2)));
//    }
//
//    @Test
//    void getAllBookings_shouldReturnList() throws Exception {
//        when(bookingService.getAll()).thenReturn(List.of(booking));
//
//        mockMvc.perform(get("/bookings"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$", hasSize(1)))
//                .andExpect(jsonPath("$[0].id", is(10)));
//    }
//
//    @Test
//    void cancelBooking_shouldReturnNoContent() throws Exception {
//        CancelBookingRequest request = CancelBookingRequest.builder().bookingId(10L).build();
//        doNothing().when(bookingService).cancel(10L);
//        when(bookingService.getById(10L)).thenReturn(Optional.of(booking));
//        when(bookingService.getWaitingBookingsByDanceClassId(anyLong())).thenReturn(List.of());
//
//        mockMvc.perform(put("/bookings/cancel")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isNoContent());
//    }
}
