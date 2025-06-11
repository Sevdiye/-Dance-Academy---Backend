package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.exception.InvalidCredentialsException;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.Notification;
import org.example.danceacademy.business.exception.NotificationNotFoundException;
import org.example.danceacademy.business.exception.UnauthorizedDataAccessException;
import org.example.danceacademy.configuration.security.token.AccessToken;
import org.example.danceacademy.controller.converters.NotificationConverter;
import org.example.danceacademy.controller.dto.NotificationDTO;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final AccessToken requestAccessToken;

    public Page<NotificationDTO> getNotifications(String status, int page, int size, Long userId) throws UnauthorizedDataAccessException, InvalidCredentialsException {
        // Ensure the logged-in user is accessing their own data
        if (!Objects.equals(requestAccessToken.getUserId(), userId)) {
            throw new UnauthorizedDataAccessException();
        }
        Pageable pageable;
        try {
            pageable = PageRequest.of(page - 1, size);
        } catch (Exception e) {
            throw new InvalidCredentialsException();
        }


        boolean isRead = "read".equalsIgnoreCase(status);

        // Fetch user-specific notifications with the given read status
        Page<Notification> notifications = notificationRepository.findByIsReadAndUserId(isRead, userId, pageable);

        return notifications.map(NotificationConverter::toDTO);
    }

    public void markAsRead(Long notificationId) throws UnauthorizedDataAccessException {
        // Find and update the notification as read
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found"));
        if (!Objects.equals(requestAccessToken.getUserId(), notification.getUser().getId())) {
            throw new UnauthorizedDataAccessException();
        }
        notification.setRead(true);
        notificationRepository.updateNotification(notificationId, notification);
    }

    public void sendNotification(Long userId, int unreadCount) {
        // Send a WebSocket message to notify the user of unread notifications
        messagingTemplate.convertAndSend("/topic/notifications/" + userId, unreadCount);
    }

    public int getUnreadCountForUser(Long userId) throws UnauthorizedDataAccessException {
        if (!Objects.equals(requestAccessToken.getUserId(), userId)) {
            throw new UnauthorizedDataAccessException();
        }

        return notificationRepository.getUnreadCountByUserId(userId);
    }

    public void createNotification(User user, DanceClass danceClass) {
        Notification newNotification = Notification.builder()
                .date(new Date())
                .user(user)
                .message("There is an available spot for the " + danceClass.getName() + " class.")
                .isRead(false)
                .build();
        notificationRepository.saveNotification(newNotification);
    }
}