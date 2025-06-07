package org.example.danceacademy.controller.converters;

import org.example.danceacademy.domain.Notification;
import org.example.danceacademy.controller.dto.NotificationDTO;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationConverter {

    public static NotificationDTO toDTO(Notification domain) {
        return NotificationDTO.builder()
                .id(domain.getId())
                .date(domain.getDate())
                .message(domain.getMessage())
                .isRead(domain.isRead())
                .build();
    }
}
