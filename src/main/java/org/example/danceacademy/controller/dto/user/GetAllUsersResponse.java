package org.example.danceacademy.controller.dto.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetAllUsersResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String membershipName;
}
