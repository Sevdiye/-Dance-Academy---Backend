package org.example.danceacademy.domain;

import lombok.*;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class Notification {

    private Long id;
    private Date date;
    private String message;
    private User user;
    private boolean isRead;
}
