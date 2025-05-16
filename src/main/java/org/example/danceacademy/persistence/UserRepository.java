package org.example.danceacademy.persistence;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.example.danceacademy.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> get(Long id);

    Optional<User> getByEmail(String email);

    List<User> getAll();

    Long create(User user);

    void update(User user);

    void delete(Long id);

    void updatePassword(Long id, String newPassword);


}
