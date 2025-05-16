package org.example.danceacademy.controller.converters;

import org.example.danceacademy.controller.dto.CreateUserRequest;
import org.example.danceacademy.controller.dto.CreateUserResponse;
import org.example.danceacademy.controller.dto.RegisterDTO;
import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.domain.UserRole;

public final class UserConverter {

    private UserConverter() {
    }

    public static User createUserRequestToUser(CreateUserRequest request) {
        Membership membership = new Membership();
        membership.setId(request.getMembershipId());

        return new User(
                null,
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getPassword(),
                request.getUserRole(),
                membership
        );
    }

    public static CreateUserResponse userToCreateUserResponse(User user) {
        return new CreateUserResponse(user.getId());
    }

    public static User convertFromRegisterDTOToUser(RegisterDTO dto) {
        return User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .userRole(UserRole.STUDENT)
                .build();

    }

}
