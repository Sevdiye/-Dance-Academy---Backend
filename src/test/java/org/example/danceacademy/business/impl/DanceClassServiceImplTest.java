package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.DanceClassNotFoundException;
import org.example.danceacademy.domain.*;
import org.example.danceacademy.persistence.BookingRepository;
import org.example.danceacademy.persistence.DanceClassRepository;
import org.example.danceacademy.persistence.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class DanceClassServiceImplTest {

    @Mock
    private DanceClassRepository danceClassRepository;

    @Mock
    private BookingService bookingService;
    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private DanceClassServiceImpl danceClassService;

    private DanceClass danceClass;
    private DanceClass updatedClass;
    private Booking booking1;
    private Booking booking2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        danceClass = DanceClass.builder()
                .id(1L)
                .name("Salsa Night")
                .capacity(20)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(2))
                .category(null)
                .build();

        updatedClass = DanceClass.builder()
                .id(1L)
                .name("Salsa Fiesta")
                .capacity(25)
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .category(null)
                .build();

        booking1 = Booking.builder()
                .id(10L)
                .user(User.builder().id(100L).build())
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.CONFIRMED)
                .build();

        booking2 = Booking.builder()
                .id(11L)
                .user(User.builder().id(101L).build())
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.CONFIRMED)
                .build();
    }

    @Test
    void create_shouldReturnCreatedDanceClass() {
        when(danceClassRepository.create(danceClass)).thenReturn(danceClass);

        DanceClass result = danceClassService.create(danceClass);

        assertNotNull(result);
        assertEquals(danceClass, result);
        verify(danceClassRepository, times(1)).create(danceClass);
    }

    @Test
    void update_shouldUpdateExistingDanceClass() {
        when(danceClassRepository.findById(1L)).thenReturn(Optional.of(danceClass));
        when(danceClassRepository.create(any(DanceClass.class))).thenReturn(updatedClass);

        DanceClass result = danceClassService.update(1L, updatedClass);

        assertNotNull(result);
        assertEquals("Salsa Fiesta", result.getName());
        assertEquals(25, result.getCapacity());
        verify(danceClassRepository, times(1)).findById(1L);
        verify(danceClassRepository, times(1)).create(any(DanceClass.class));
    }

    @Test
    void update_shouldThrowExceptionWhenDanceClassNotFound() {
        when(danceClassRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                danceClassService.update(99L, updatedClass));
        assertEquals("DanceClass not found", ex.getMessage());
        verify(danceClassRepository, times(1)).findById(99L);
    }

    @Test
    void getAll_shouldReturnAllDanceClasses() {
        List<DanceClass> classes = Arrays.asList(danceClass, updatedClass);
        when(danceClassRepository.findAll()).thenReturn(classes);

        List<DanceClass> result = danceClassService.getAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(danceClass));
        assertTrue(result.contains(updatedClass));
        verify(danceClassRepository, times(1)).findAll();
    }

    @Test
    void getById_shouldReturnDanceClass() {
        when(danceClassRepository.findById(1L)).thenReturn(Optional.of(danceClass));

        DanceClass result = danceClassService.getById(1L);

        assertNotNull(result);
        assertEquals(danceClass, result);
        verify(danceClassRepository, times(1)).findById(1L);
    }

    @Test
    void getById_shouldThrowExceptionWhenDanceClassNotFound() {
        when(danceClassRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                danceClassService.getById(99L));
        assertEquals("DanceClass not found", ex.getMessage());
        verify(danceClassRepository, times(1)).findById(99L);
    }

    @Test
    void cancel_shouldCancelDanceClassAndAllBookings() {
        // Arrange
        Long danceClassId = 1L;

        // Mock that the dance class exists
        when(danceClassRepository.findById(danceClassId)).thenReturn(Optional.of(danceClass));

        // Mock bookings for the class
        when(bookingService.getBookingsByDanceClassId(danceClassId))
                .thenReturn(Arrays.asList(booking1, booking2));

        // Act
        danceClassService.cancel(danceClassId);

        // Assert
        verify(danceClassRepository, times(1)).cancel(danceClassId);
        verify(bookingService, times(1)).getBookingsByDanceClassId(danceClassId);
        verify(bookingRepository, times(1)).cancelBooking(booking1.getId());
        verify(bookingRepository, times(1)).cancelBooking(booking2.getId());
    }

    @Test
    void cancel_shouldThrowExceptionWhenDanceClassNotFound() {
        when(danceClassRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(DanceClassNotFoundException.class, () ->
                danceClassService.cancel(999L));
        assertEquals("DanceClass not found", ex.getMessage());
        verify(danceClassRepository, times(1)).findById(999L);
        verify(danceClassRepository, never()).cancel(anyLong());
        verify(bookingService, never()).getBookingsByDanceClassId(anyLong());
    }

}
