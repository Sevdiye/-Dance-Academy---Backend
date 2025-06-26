package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.exception.EmailAlreadyInUseException;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.business.exception.InvalidCredentialsException;
import org.example.danceacademy.controller.dto.LoginDTO;
import org.example.danceacademy.controller.dto.AuthResponse;
import org.example.danceacademy.configuration.security.token.TokenEncoder;
import org.example.danceacademy.domain.UserRole;
import org.example.danceacademy.persistence.MembershipRepository;
import org.example.danceacademy.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class AuthenticationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MembershipRepository membershipRepository;

    @Mock
    private TokenEncoder accessTokenEncoder;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private static final Membership membership = Membership.builder()
            .id(1L)
            .name("Basic")
            .price(35.0)
            .build();

    private static final User user = User.builder()
            .id(1L)
            .firstName("Sevdiye")
            .lastName("Islyamova")
            .email("sevdiye@outlook.com")
            .password("Password@123")
            .userRole(UserRole.STUDENT)
            .membershipType(membership)
            .build();

    private static final LoginDTO loginDTO = LoginDTO.builder()
            .email("sevdiye@outlook.com")
            .password("Password@123")
            .build();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize mocks before each test
    }

    @Test
    void login_shouldReturnAuthResponseWhenValidCredentials() throws InvalidCredentialsException {
        when(userRepository.getByEmail(user.getEmail())).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())).thenReturn(true);
        String accessToken = "mockAccessToken";
        when(accessTokenEncoder.encode(any())).thenReturn(accessToken);

        AuthResponse authResponse = authenticationService.login(loginDTO);

        assertNotNull(authResponse);
        assertEquals(accessToken, authResponse.getAccessToken());
        verify(userRepository, times(1)).getByEmail(user.getEmail());
        verify(passwordEncoder, times(1)).matches(loginDTO.getPassword(), user.getPassword());
        verify(accessTokenEncoder, times(1)).encode(any());
    }

    @Test
    void login_shouldThrowInvalidCredentialsExceptionWhenUserNotFound() {
        when(userRepository.getByEmail(loginDTO.getEmail())).thenReturn(java.util.Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authenticationService.login(loginDTO));
        verify(userRepository, times(1)).getByEmail(loginDTO.getEmail());
    }

    @Test
    void login_shouldThrowInvalidCredentialsExceptionWhenPasswordDoesNotMatch() {
        when(userRepository.getByEmail(user.getEmail())).thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authenticationService.login(loginDTO));
        verify(userRepository, times(1)).getByEmail(user.getEmail());
        verify(passwordEncoder, times(1)).matches(loginDTO.getPassword(), user.getPassword());
    }

    @Test
    void signup_shouldReturnAuthResponseWhenUserIsCreated() throws InvalidCredentialsException {
        when(userRepository.getByEmail(user.getEmail())).thenReturn(java.util.Optional.empty());
        when(passwordEncoder.encode(user.getPassword())).thenReturn("encodedPassword");

        when(membershipRepository.findById(membership.getId()))
                .thenReturn(membership);

        when(userRepository.create(any(User.class))).thenReturn(1L);
        when(userRepository.get(1L)).thenReturn(java.util.Optional.of(user));
        String accessToken = "mockAccessToken";
        when(accessTokenEncoder.encode(any())).thenReturn(accessToken);

        AuthResponse authResponse = authenticationService.signup(user, membership.getId());

        assertNotNull(authResponse);
        assertEquals(accessToken, authResponse.getAccessToken());
        verify(userRepository, times(1)).getByEmail(user.getEmail());
        verify(passwordEncoder, times(1)).encode("Password@123");
        verify(userRepository, times(1)).create(any(User.class));
        verify(userRepository, times(1)).get(1L);
        verify(accessTokenEncoder, times(1)).encode(any());
        verify(membershipRepository, times(1)).findById(membership.getId());
    }


    @Test
    void signup_shouldThrowEmailAlreadyInUseException() {
        when(userRepository.getByEmail(user.getEmail())).thenReturn(java.util.Optional.of(user));

        assertThrows(EmailAlreadyInUseException.class, () -> authenticationService.signup(user, membership.getId()));
        verify(userRepository, times(1)).getByEmail(user.getEmail());
        verify(userRepository, never()).create(user);
    }



//    @Test
//    void signup_shouldThrowInvalidCredentialsExceptionWhenMembershipNotFound() {
//        when(userRepository.getByEmail(user.getEmail())).thenReturn(Optional.empty());
//        when(membershipRepository.findById(membership.getId())).thenReturn(null);
//
//        InvalidCredentialsException thrown = assertThrows(InvalidCredentialsException.class,
//                () -> authenticationService.signup(user, membership.getId()));
//
//        assertEquals("Membership not found", thrown.getMessage());
//        verify(membershipRepository).findById(membership.getId());
//        verify(userRepository, never()).create(any());
//    }
//
//    @Test
//    void signup_shouldThrowInvalidCredentialsExceptionWhenMembershipIdIsNull() {
//        assertThrows(InvalidCredentialsException.class,
//                () -> authenticationService.signup(user, null));
//        verify(membershipRepository, never()).findById(any());
//        verify(userRepository, never()).create(any());
//    }
//
//    @Test
//    void signup_shouldThrowInvalidCredentialsExceptionWhenUserIsNull() {
//        assertThrows(InvalidCredentialsException.class,
//                () -> authenticationService.signup(null, membership.getId()));
//        verify(userRepository, never()).getByEmail(anyString());
//        verify(userRepository, never()).create(any());
//    }
//
//    @Test
//    void login_shouldThrowInvalidCredentialsExceptionWhenLoginDTOIsNull() {
//        assertThrows(InvalidCredentialsException.class,
//                () -> authenticationService.login(null));
//        verify(userRepository, never()).getByEmail(anyString());
//        verify(passwordEncoder, never()).matches(anyString(), anyString());
//    }
}
