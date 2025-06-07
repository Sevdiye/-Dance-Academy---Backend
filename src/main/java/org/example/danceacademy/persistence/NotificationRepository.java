package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.Notification;
import org.example.danceacademy.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface NotificationRepository {
    void saveNotification(Notification result, User user);

    Optional<Notification> findById(Long id);

    Page<Notification> findByIsReadAndUserId(boolean isRead, Long userId, Pageable pageable);

    void updateNotification(Notification notification);

    int getUnreadCountByUserId(Long userId);
}