package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaUser extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
}
