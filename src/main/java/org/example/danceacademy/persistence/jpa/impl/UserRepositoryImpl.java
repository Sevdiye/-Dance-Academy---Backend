package org.example.danceacademy.persistence.jpa.impl;

import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.UserRepository;
import org.example.danceacademy.persistence.jpa.JpaUser;
import org.example.danceacademy.persistence.jpa.converters.UserEntityConverter;
import org.example.danceacademy.persistence.jpa.entity.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final JpaUser jpaUser;

    @Autowired
    public UserRepositoryImpl(JpaUser jpaUser) {
        this.jpaUser = jpaUser;
    }

    @Override
    public Optional<User> get(Long id) {
        return jpaUser.findById(id)
                .map(UserEntityConverter::entityToDomain);
    }

    @Override
    public Optional<User> getByEmail(String email) {
        return jpaUser.findByEmail(email)
                .map(UserEntityConverter::entityToDomain);
    }


    @Override
    public List<User> getAll() {
        List<UserEntity> userEntities = jpaUser.findAll();
        List<User> users = new ArrayList<>();
        for (UserEntity entity : userEntities) {
            users.add(UserEntityConverter.entityToDomain(entity));
        }
        return users;
    }

    @Override
    public Long create(User user) {
        UserEntity entity = UserEntityConverter.domainToEntity(user);
        UserEntity saved = jpaUser.saveAndFlush(entity);
        return saved.getId();
    }

    @Override
    public void update(User user) {
        UserEntity entity = UserEntityConverter.domainToEntity(user);
        jpaUser.save(entity);
    }

    @Override
    public void delete(Long id) {
        jpaUser.deleteById(id);
    }

    @Override
    public void updatePassword(Long id, String newPassword) {
        Optional<UserEntity> optional = jpaUser.findById(id);
        if (optional.isPresent()) {
            UserEntity userEntity = optional.get();
            userEntity.setPassword(newPassword);
            jpaUser.save(userEntity);
        }
    }
}
