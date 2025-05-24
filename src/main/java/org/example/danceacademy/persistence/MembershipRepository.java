package org.example.danceacademy.persistence;

import org.example.danceacademy.domain.Membership;

import java.util.List;

public interface MembershipRepository {
    Membership create(Membership membership);
    Membership update(Long id, Membership membership);
    List<Membership> findAll();
    Membership findById(Long id);
    void delete(Long id);
}
