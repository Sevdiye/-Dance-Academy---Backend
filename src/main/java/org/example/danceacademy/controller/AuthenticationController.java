package org.example.danceacademy.controller;

import org.example.danceacademy.business.AuthenticationService;
import org.example.danceacademy.business.exception.EmailAlreadyInUseException;
import org.example.danceacademy.business.exception.InvalidMembershipException;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.business.exception.InvalidCredentialsException;
import org.example.danceacademy.controller.converters.UserConverter;
import org.example.danceacademy.controller.dto.AuthResponse;
import org.example.danceacademy.controller.dto.LoginDTO;
import org.example.danceacademy.controller.dto.RegisterDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.danceacademy.domain.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/authentication")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginDTO loginRequest) {
        try {
            AuthResponse loginResponse = authService.login(loginRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(loginResponse);
        }
        catch (InvalidCredentialsException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody  RegisterDTO registerDTO) {
        try {
            User user = UserConverter.convertFromRegisterDTOToUser(registerDTO);
            user.setUserRole(UserRole.STUDENT);
            AuthResponse response = authService.signup(user, registerDTO.getMembershipId());
            return ResponseEntity.ok(response);
        } catch (EmailAlreadyInUseException  e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        } catch (InvalidMembershipException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

}
