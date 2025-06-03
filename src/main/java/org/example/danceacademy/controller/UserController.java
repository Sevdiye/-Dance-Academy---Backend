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

    @PostMapping
    public ResponseEntity<CreateUserResponse> createUser(@RequestBody CreateUserRequest request) {
        User user = UserConverter.createUserRequestToUser(request);
        Long userId = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateUserResponse(userId));
    }

//    @PutMapping("/{id}")
//    public ResponseEntity<Void> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
//        User user = UserConverter.updateUserRequestToUser(request);
//        user.setId(id);
//        userService.updateUser(user);
//        return ResponseEntity.noContent().build();
//    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<GetAllUsersResponse>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<GetAllUsersResponse> response = users.stream()
                .map(user -> new GetAllUsersResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetAllUsersResponse> getUserById(@PathVariable Long id) {

        try {
            Optional<User> user = userService.getUserById(id);
            return user
                    .map(u -> ResponseEntity.ok(new GetAllUsersResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail())))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        }catch (UnauthorizedDataAccessException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

    }
}
