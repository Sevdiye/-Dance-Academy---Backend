package org.example.danceacademy.business;

import org.example.danceacademy.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    Optional<User> getUserById(Long userId);

    Optional<User> getUserByEmail(String email);

    List<User> getAllUsers();

    Long createUser(User user);

    void updateUser(User user);

    void deleteUser(Long userId);

    void changePassword(Long userId, String newPassword);
}
