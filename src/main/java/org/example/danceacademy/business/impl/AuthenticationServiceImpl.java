package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.AuthenticationService;
import org.example.danceacademy.business.MembershipService;
import org.example.danceacademy.business.exception.EmailAlreadyInUseException;
import org.example.danceacademy.business.exception.InvalidMembershipException;
import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.business.exception.InvalidCredentialsException;
import org.example.danceacademy.configuration.security.token.TokenEncoder;
import org.example.danceacademy.configuration.security.token.AccessToken;
import org.example.danceacademy.controller.dto.AuthResponse;
import org.example.danceacademy.controller.dto.LoginDTO;
import org.example.danceacademy.persistence.UserRepository;
import org.example.danceacademy.persistence.MembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenEncoder accessTokenEncoder;

    @Override
    public AuthResponse login(LoginDTO loginRequest) throws InvalidCredentialsException {
        User user = userRepository.getByEmail(loginRequest.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!matchesPassword(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = generateAccessToken(user);
        return AuthResponse.builder().accessToken(accessToken).build();
    }

    @Override
    public AuthResponse signup(User user, Long membershipId) throws EmailAlreadyInUseException {
        if (userRepository.getByEmail(user.getEmail()).isPresent()) {
            throw new EmailAlreadyInUseException("This email is already registered");
        }

        Membership membership = membershipRepository.findById(membershipId);
        if(membership == null){
            throw new InvalidMembershipException();
        }

        user.setMembershipType(membership);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Long userId = userRepository.create(user);

        User newUser = userRepository.get(userId).get();
        String accessToken = generateAccessToken(newUser);

        return AuthResponse.builder().accessToken(accessToken).build();
    }


    private boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    private String generateAccessToken(User user) {
        Long userId = user.getId();
        String role = user.getUserRole().name();

        return accessTokenEncoder.encode(
                new AccessToken(user.getEmail(), userId, Set.of(role)));
    }
}
