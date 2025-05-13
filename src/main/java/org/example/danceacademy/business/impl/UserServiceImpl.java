package org.example.danceacademy.business.impl;

import org.example.danceacademy.business.UserService;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> getUserById(Long userId) {
        return userRepository.get(userId);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.getByEmail(email);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.getAll();
    }

    @Override
    public Long createUser(User user) {
        return userRepository.create(user);
    }

    @Override
    public void updateUser(User user) {
        userRepository.update(user);
    }

    @Override
    public void deleteUser(Long userId) {
        userRepository.delete(userId);
    }

    @Override
    public void changePassword(Long userId, String newPassword) {
        userRepository.updatePassword(userId, newPassword);
    }
}
