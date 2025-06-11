package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.exception.BookingAlreadyExistsException;
import org.example.danceacademy.business.exception.NoAvailableSpotsException;
import org.example.danceacademy.domain.*;
import org.example.danceacademy.persistence.BookingRepository;
import org.example.danceacademy.persistence.DanceClassRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private DanceClassRepository danceClassRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User user;
    private DanceClass danceClass;
    private Booking booking;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = User.builder().id(1L).firstName("Anna").build();
        danceClass = DanceClass.builder().id(100L).capacity(2).build();
        booking = Booking.builder()
                .id(10L)
                .user(user)
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.CONFIRMED)
                .bookingDate(LocalDateTime.now())
                .build();
    }

    @Test
    void create_shouldCreateBooking_whenNoExistingBookingAndSpotsAvailable() {
        when(bookingRepository.existsByUserIdAndDanceClassId(user.getId(), danceClass.getId())).thenReturn(false);
        when(bookingRepository.countByDanceClassIdAndBookingStatus(danceClass.getId(), BookingStatus.CONFIRMED)).thenReturn(1L);
        when(danceClassRepository.getCapacityById(danceClass.getId())).thenReturn(2);
        when(bookingRepository.create(any(Booking.class))).thenReturn(booking);

        Booking result = bookingService.create(booking);

        assertNotNull(result);
        assertEquals(BookingStatus.CONFIRMED, result.getBookingStatus());
        verify(bookingRepository).create(any(Booking.class));
    }

    @Test
    void create_shouldThrowNoAvailableSpotsException_whenClassIsFull() {
        when(bookingRepository.existsByUserIdAndDanceClassId(user.getId(), danceClass.getId())).thenReturn(false);
        when(bookingRepository.countByDanceClassIdAndBookingStatus(danceClass.getId(), BookingStatus.CONFIRMED)).thenReturn(2L);
        when(danceClassRepository.getCapacityById(danceClass.getId())).thenReturn(2);

        assertThrows(NoAvailableSpotsException.class, () -> bookingService.create(booking));
    }

    @Test
    void create_shouldThrowBookingAlreadyExistsException_whenAlreadyConfirmed() {
        Booking existingBooking = Booking.builder()
                .id(11L)
                .user(user)
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.CONFIRMED)
                .build();
        when(bookingRepository.existsByUserIdAndDanceClassId(user.getId(), danceClass.getId())).thenReturn(true);
        when(bookingRepository.findByDanceClassId(danceClass.getId())).thenReturn(List.of(existingBooking));

        assertThrows(BookingAlreadyExistsException.class, () -> bookingService.create(booking));
    }

    @Test
    void create_shouldUpdateBooking_whenUserHasWaitingBookingAndSpotAvailable() {
        Booking existingBooking = Booking.builder()
                .id(12L)
                .user(user)
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.WAITING_FOR_SPOT)
                .build();
        when(bookingRepository.existsByUserIdAndDanceClassId(user.getId(), danceClass.getId())).thenReturn(true);
        when(bookingRepository.findByDanceClassId(danceClass.getId())).thenReturn(List.of(existingBooking));
        when(bookingRepository.countByDanceClassIdAndBookingStatus(danceClass.getId(), BookingStatus.CONFIRMED)).thenReturn(1L);
        when(danceClassRepository.getCapacityById(danceClass.getId())).thenReturn(2);
        when(bookingRepository.update(eq(existingBooking.getId()), any(Booking.class))).thenReturn(existingBooking);

        Booking result = bookingService.create(booking);

        assertNotNull(result);
        assertEquals(BookingStatus.CONFIRMED, result.getBookingStatus());
        verify(bookingRepository).update(eq(existingBooking.getId()), any(Booking.class));
    }

    @Test
    void createWaitingBooking_shouldCreateWaitingBooking_whenNoExistingBooking() {
        when(bookingRepository.existsByUserIdAndDanceClassId(user.getId(), danceClass.getId())).thenReturn(false);
        when(bookingRepository.create(any(Booking.class))).thenReturn(booking);

        Booking result = bookingService.createWaitingBooking(booking);

        assertNotNull(result);
        assertEquals(BookingStatus.WAITING_FOR_SPOT, result.getBookingStatus());
        verify(bookingRepository).create(any(Booking.class));
    }

    @Test
    void createWaitingBooking_shouldThrowBookingAlreadyExistsException_whenAlreadyConfirmedOrWaiting() {
        Booking existingBooking = Booking.builder()
                .id(13L)
                .user(user)
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.CONFIRMED)
                .build();
        when(bookingRepository.existsByUserIdAndDanceClassId(user.getId(), danceClass.getId())).thenReturn(true);
        when(bookingRepository.findByDanceClassId(danceClass.getId())).thenReturn(List.of(existingBooking));

        assertThrows(BookingAlreadyExistsException.class, () -> bookingService.createWaitingBooking(booking));
    }

    @Test
    void createWaitingBooking_shouldUpdateBookingStatusToWaiting_whenExistingBookingNotConfirmedOrWaiting() {
        Booking existingBooking = Booking.builder()
                .id(14L)
                .user(user)
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.CANCELLED)
                .build();
        when(bookingRepository.existsByUserIdAndDanceClassId(user.getId(), danceClass.getId())).thenReturn(true);
        when(bookingRepository.findByDanceClassId(danceClass.getId())).thenReturn(List.of(existingBooking));
        when(bookingRepository.update(eq(existingBooking.getId()), any(Booking.class))).thenReturn(existingBooking);

        Booking result = bookingService.createWaitingBooking(booking);

        assertNotNull(result);
        assertEquals(BookingStatus.WAITING_FOR_SPOT, result.getBookingStatus());
        verify(bookingRepository).update(eq(existingBooking.getId()), any(Booking.class));
    }

    @Test
    void cancel_shouldSetBookingStatusToCancelled_whenBookingExists() {
        Booking toCancel = Booking.builder()
                .id(20L)
                .user(user)
                .danceClass(danceClass)
                .bookingStatus(BookingStatus.CONFIRMED)
                .build();
        when(bookingRepository.findById(toCancel.getId())).thenReturn(Optional.of(toCancel));
        when(bookingRepository.update(eq(toCancel.getId()), any(Booking.class))).thenReturn(toCancel);

        bookingService.cancel(toCancel.getId());

        assertEquals(BookingStatus.CANCELLED, toCancel.getBookingStatus());
        verify(bookingRepository).update(eq(toCancel.getId()), any(Booking.class));
    }

    @Test
    void cancel_shouldThrowException_whenBookingNotFound() {
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> bookingService.cancel(999L));
    }

    @Test
    void updateBookingTime_shouldUpdateBookingDate_whenBookingExists() {
        LocalDateTime newTime = LocalDateTime.now().plusDays(1);
        Booking toUpdate = Booking.builder()
                .id(30L)
                .user(user)
                .danceClass(danceClass)
                .bookingDate(LocalDateTime.now())
                .build();
        when(bookingRepository.findById(toUpdate.getId())).thenReturn(Optional.of(toUpdate));
        when(bookingRepository.update(eq(toUpdate.getId()), any(Booking.class))).thenReturn(toUpdate);

        Booking result = bookingService.updateBookingTime(toUpdate.getId(), newTime);

        assertEquals(newTime, toUpdate.getBookingDate());
        verify(bookingRepository).update(eq(toUpdate.getId()), any(Booking.class));
    }

    @Test
    void updateBookingTime_shouldThrowException_whenBookingNotFound() {
        when(bookingRepository.findById(888L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> bookingService.updateBookingTime(888L, LocalDateTime.now()));
    }

    @Test
    void getById_shouldReturnBooking() {
        when(bookingRepository.findById(booking.getId())).thenReturn(Optional.of(booking));
        Optional<Booking> result = bookingService.getById(booking.getId());
        assertTrue(result.isPresent());
        assertEquals(booking, result.get());
    }

    @Test
    void getAll_shouldReturnAllBookings() {
        when(bookingRepository.findAll()).thenReturn(List.of(booking));
        List<Booking> result = bookingService.getAll();
        assertEquals(1, result.size());
        assertEquals(booking, result.get(0));
    }

    @Test
    void getBookingsByUserId_shouldReturnUserBookings() {
        when(bookingRepository.findByUserId(user.getId())).thenReturn(List.of(booking));
        List<Booking> result = bookingService.getBookingsByUserId(user.getId());
        assertEquals(1, result.size());
        assertEquals(booking, result.get(0));
    }

    @Test
    void getBookingsByDanceClassId_shouldReturnDanceClassBookings() {
        when(bookingRepository.findByDanceClassId(danceClass.getId())).thenReturn(List.of(booking));
        List<Booking> result = bookingService.getBookingsByDanceClassId(danceClass.getId());
        assertEquals(1, result.size());
        assertEquals(booking, result.get(0));
    }

    @Test
    void getWaitingBookingsByDanceClassId_shouldReturnWaitingUsers() {
        User waitingUser = User.builder().id(2L).firstName("Bob").build();
        when(bookingRepository.findUsersByDanceClassIdAndStatus(danceClass.getId(), BookingStatus.WAITING_FOR_SPOT))
                .thenReturn(List.of(waitingUser));
        List<User> result = bookingService.getWaitingBookingsByDanceClassId(danceClass.getId());
        assertEquals(1, result.size());
        assertEquals(waitingUser, result.get(0));
    }
}
