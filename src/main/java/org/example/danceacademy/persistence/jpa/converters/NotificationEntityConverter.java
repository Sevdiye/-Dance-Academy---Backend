package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.domain.Notification;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.jpa.entity.NotificationEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationEntityConverter {

    public static NotificationEntity analysisResultToNotificationEntity(Notification result, User user) {
        return NotificationEntity.builder()
                .date(result.getDate())
                .user(UserEntityConverter.domainToEntity(user))
                .message(result.getMessage())
                .isRead(result.isRead())
                .build();
    }

    public static Notification convertToDomain(NotificationEntity entity) {
        return Notification.builder()
                .id(entity.getResultId())
                .date(entity.getDate())
                .message(entity.getMessage())
                .user(UserEntityConverter.entityToDomain(entity.getUser()))
                .isRead(entity.isRead())
                .build();
    }

    public static NotificationEntity domainToEntity(Notification notification) {
        return NotificationEntity.builder()
                .resultId(notification.getId())
                .date(notification.getDate())
                .message(notification.getMessage())
                .user(UserEntityConverter.domainToEntity(notification.getUser()))
                .isRead(notification.isRead())
                .build();
    }
}
