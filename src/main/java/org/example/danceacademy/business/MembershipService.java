package org.example.danceacademy.business;

import org.example.danceacademy.domain.Membership;

import java.util.List;

public interface MembershipService {
    Membership createMembership(Membership membership);
    Membership updateMembership(Long id, Membership membership);
    List<Membership> getAllMemberships();
    Membership getMembershipById(Long id);
    void deleteMembership(Long id);
}
