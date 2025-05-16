package org.example.danceacademy.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.danceacademy.domain.UserRole;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterDTO {

    @NotNull(message = "First name is required.")
    @Size(min = 1, message = "First name must not be empty.")
    private String firstName;

    @NotNull(message = "Last name is required.")
    @Size(min = 1, message = "Last name must not be empty.")
    private String lastName;

    @NotNull(message = "Email is required.")
    @Email(message = "The email should be valid.")
    private String email;


    @NotNull(message = "Password is required.")
    @Size(min = 10, message = "Password must be at least 10 characters.")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{10,}$",
            message = "Password must be at least 10 characters long, contain at least one uppercase letter, one lowercase letter, one number, and one special character."
    )
    private String password;

    //private final UserRole userRole = UserRole.STUDENT;

    @NotNull(message = "Membership is required.")
    private Long membershipId;
}
