package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.exception.UnauthorizedDataAccessException;
import org.example.danceacademy.configuration.security.token.AccessToken;
import org.example.danceacademy.configuration.security.token.TokenEncoder;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.domain.UserRole;
import org.example.danceacademy.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private AccessToken requestAccessToken;


    private static final User sampleUser = User.builder()
            .id(1L)
            .firstName("Sevdiye")
            .lastName("Islyamova")
            .email("sevdiye@outlook.com")
            .password("Password@123")
            .userRole(UserRole.STUDENT)
            .membershipType(null)
            .build();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void getUserByEmail_shouldReturnUserWhenExists() {
        when(userRepository.getByEmail(sampleUser.getEmail())).thenReturn(Optional.of(sampleUser));

        Optional<User> result = userService.getUserByEmail(sampleUser.getEmail());

        assertTrue(result.isPresent());
        assertEquals(sampleUser, result.get());
        verify(userRepository).getByEmail(sampleUser.getEmail());
    }

    @Test
    void getUserByEmail_shouldReturnEmptyWhenUserNotFound() {
        when(userRepository.getByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.getUserByEmail("nonexistent@outlook.com");

        assertTrue(result.isEmpty());
        verify(userRepository).getByEmail("nonexistent@outlook.com");
    }

    @Test
    void getAllUsers_shouldReturnUserList() {
        List<User> users = Arrays.asList(sampleUser);
        when(userRepository.getAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals(sampleUser, result.get(0));
        verify(userRepository).getAll();
    }

    @Test
    void createUser_shouldReturnNewUserId() {
        when(userRepository.create(sampleUser)).thenReturn(1L);

        Long userId = userService.createUser(sampleUser);

        assertEquals(1L, userId);
        verify(userRepository).create(sampleUser);
    }

    @Test
    void updateUser_shouldCallRepositoryUpdate() {
        doNothing().when(userRepository).update(sampleUser);

        userService.updateUser(sampleUser);

        verify(userRepository).update(sampleUser);
    }

    @Test
    void deleteUser_shouldCallRepositoryDelete() {
        doNothing().when(userRepository).delete(1L);

        userService.deleteUser(1L);

        verify(userRepository).delete(1L);
    }

    @Test
    void changePassword_shouldCallUpdatePassword() {
        doNothing().when(userRepository).updatePassword(1L, "newPassword@123");

        userService.changePassword(1L, "newPassword@123");

        verify(userRepository).updatePassword(1L, "newPassword@123");
    }

    @Test
    void getUserById_shouldThrowExceptionWhenUnauthorized() {
        when(requestAccessToken.getUserId()).thenReturn(2L);

        assertThrows(UnauthorizedDataAccessException.class, () -> {
            userService.getUserById(1L);
        });

        verify(userRepository, never()).get(any());
    }
    @Test
    void getUserById_shouldReturnUserWhenAuthorized() throws UnauthorizedDataAccessException {
        when(requestAccessToken.getUserId()).thenReturn(1L);
        when(userRepository.get(1L)).thenReturn(Optional.of(sampleUser));

        Optional<User> result = userService.getUserById(1L);

        assertTrue(result.isPresent());
        assertEquals(sampleUser, result.get());
        verify(userRepository).get(1L);
    }

}
