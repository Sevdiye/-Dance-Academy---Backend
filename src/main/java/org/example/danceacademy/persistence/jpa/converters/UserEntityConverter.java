package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.jpa.entity.UserEntity;

public class UserEntityConverter {

    public static UserEntity convertToEntity(User user) {
        if (user == null) {
            return null;
        }

        return new UserEntity(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPassword(),
                user.getUserRole(),
                MembershipConverter.convertToEntity(user.getMembershipType())
        );
    }

    public static User convertToDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        return new User(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getPassword(),
                entity.getUserRole(),
                MembershipConverter.convertToDomain(entity.getMembershipType())
        );
    }
}
