package org.example.danceacademy.controller;

import org.example.danceacademy.business.UserService;
import org.example.danceacademy.business.exception.UnauthorizedDataAccessException;
import org.example.danceacademy.controller.dto.CreateUserRequest;
import org.example.danceacademy.controller.dto.CreateUserResponse;
import org.example.danceacademy.controller.dto.user.GetAllUsersResponse;
import org.example.danceacademy.controller.converters.UserConverter;
import org.example.danceacademy.domain.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<GetAllUsersResponse>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<GetAllUsersResponse> response = users.stream()
                .map(user -> new GetAllUsersResponse(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getMembershipType() != null ? user.getMembershipType().getName() : "-"
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{id}")
    public ResponseEntity<GetAllUsersResponse> getUserById(@PathVariable Long id) {
        try {
            Optional<User> user = userService.getUserById(id);
            return user
                    .map(u -> ResponseEntity.ok(
                            new GetAllUsersResponse(
                                    u.getId(),
                                    u.getFirstName(),
                                    u.getLastName(),
                                    u.getEmail(),
                                    u.getMembershipType() != null ? u.getMembershipType().getName() : "-"
                            )
                    ))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (UnauthorizedDataAccessException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

}
