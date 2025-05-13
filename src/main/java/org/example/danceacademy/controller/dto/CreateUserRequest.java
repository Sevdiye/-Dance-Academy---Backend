package org.example.danceacademy.controller.dto;

import lombok.Data;
import org.example.danceacademy.domain.UserRole;

@Data
public class CreateUserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private UserRole userRole;
    private Long membershipId;
}
