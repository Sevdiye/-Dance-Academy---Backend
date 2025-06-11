package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.exception.InvalidCredentialsException;
import org.example.danceacademy.business.exception.NotificationNotFoundException;
import org.example.danceacademy.business.exception.UnauthorizedDataAccessException;
import org.example.danceacademy.configuration.security.token.AccessToken;
import org.example.danceacademy.controller.converters.NotificationConverter;
import org.example.danceacademy.controller.dto.NotificationDTO;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.Notification;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private AccessToken requestAccessToken;

    @InjectMocks
    private NotificationService notificationService;

    private User user;
    private DanceClass danceClass;
    private Notification notification;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = User.builder().id(1L).firstName("Anna").build();
        danceClass = DanceClass.builder().id(10L).name("Jazz").build();
        notification = Notification.builder()
                .id(100L)
                .user(user)
                .message("Test message")
                .isRead(false)
                .date(new Date())
                .build();
    }

    @Test
    void getNotifications_shouldReturnNotificationsForUser() throws Exception {
        when(requestAccessToken.getUserId()).thenReturn(user.getId());
        PageRequest pageable = PageRequest.of(0, 5);
        List<Notification> notifications = List.of(notification);
        Page<Notification> page = new PageImpl<>(notifications, pageable, 1);
        when(notificationRepository.findByIsReadAndUserId(false, user.getId(), pageable)).thenReturn(page);

        Page<NotificationDTO> result = notificationService.getNotifications("unread", 1, 5, user.getId());

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(notificationRepository).findByIsReadAndUserId(false, user.getId(), pageable);
    }

    @Test
    void getNotifications_shouldThrowUnauthorizedDataAccessExceptionForWrongUser() {
        when(requestAccessToken.getUserId()).thenReturn(2L);

        assertThrows(UnauthorizedDataAccessException.class, () ->
                notificationService.getNotifications("unread", 1, 5, user.getId()));
    }

    @Test
    void getNotifications_shouldThrowInvalidCredentialsExceptionForInvalidPage() {
        when(requestAccessToken.getUserId()).thenReturn(user.getId());

        assertThrows(InvalidCredentialsException.class, () ->
                notificationService.getNotifications("unread", -1, 5, user.getId()));
    }

//    @Test
//    void markAsRead_shouldUpdateNotification() {
//        when(notificationRepository.findById(notification.getId())).thenReturn(Optional.of(notification));
//        when(requestAccessToken.getUserId()).thenReturn(user.getId());
//
//        notificationService.markAsRead(notification.getId());
//
//        assertTrue(notification.isRead());
//        verify(notificationRepository).updateNotification(notification.getId(), notification);
//    }

    @Test
    void markAsRead_shouldThrowNotificationNotFoundException() {
        when(notificationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class, () ->
                notificationService.markAsRead(999L));
    }

    @Test
    void markAsRead_shouldThrowUnauthorizedDataAccessException() {
        when(notificationRepository.findById(notification.getId())).thenReturn(Optional.of(notification));
        when(requestAccessToken.getUserId()).thenReturn(99L);

        assertThrows(UnauthorizedDataAccessException.class, () ->
                notificationService.markAsRead(notification.getId()));
    }

    @Test
    void sendNotification_shouldSendWebSocketMessage() {
        notificationService.sendNotification(user.getId(), 3);

        verify(messagingTemplate).convertAndSend("/topic/notifications/" + user.getId(), 3);
    }

//    @Test
//    void getUnreadCountForUser_shouldReturnCount() {
//        when(requestAccessToken.getUserId()).thenReturn(user.getId());
//        when(notificationRepository.getUnreadCountByUserId(user.getId())).thenReturn(7);
//
//        int count = notificationService.getUnreadCountForUser(user.getId());
//
//        assertEquals(7, count);
//        verify(notificationRepository).getUnreadCountByUserId(user.getId());
//    }

    @Test
    void getUnreadCountForUser_shouldThrowUnauthorizedDataAccessException() {
        when(requestAccessToken.getUserId()).thenReturn(2L);

        assertThrows(UnauthorizedDataAccessException.class, () ->
                notificationService.getUnreadCountForUser(user.getId()));
    }

    @Test
    void createNotification_shouldSaveNotification() {
        notificationService.createNotification(user, danceClass);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).saveNotification(captor.capture());
        Notification saved = captor.getValue();
        assertEquals(user, saved.getUser());
        assertEquals("There is an available spot for the Jazz class.", saved.getMessage());
        assertFalse(saved.isRead());
        assertNotNull(saved.getDate());
    }
}
