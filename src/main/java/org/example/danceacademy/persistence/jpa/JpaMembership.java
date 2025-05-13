package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.MembershipEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaMembership extends JpaRepository<MembershipEntity, Long> {
    boolean existsByName(String name);
}
