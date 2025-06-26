package org.example.danceacademy.business;

import org.example.danceacademy.business.exception.EmailAlreadyInUseException;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.business.exception.InvalidCredentialsException;
import org.example.danceacademy.controller.dto.LoginDTO;
import org.example.danceacademy.controller.dto.AuthResponse;
public interface AuthenticationService {
    AuthResponse login(LoginDTO loginRequest) throws InvalidCredentialsException;
    AuthResponse signup(User user, Long membershipId) throws EmailAlreadyInUseException;

}
