package org.example.danceacademy.business.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.MembershipService;
import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.persistence.MembershipRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipServiceImpl implements MembershipService {

    private final MembershipRepository membershipRepository;

    @Override
    public Membership createMembership(Membership membership) {
        return membershipRepository.create(membership);
    }

    @Override
    public Membership updateMembership(Long id, Membership membership) {
        return membershipRepository.update(id, membership);
    }

    @Override
    public List<Membership> getAllMemberships() {
        return membershipRepository.findAll();
    }

    @Override
    public Membership getMembershipById(Long id) {
        return membershipRepository.findById(id);
    }

    @Override
    public void deleteMembership(Long id) {
        membershipRepository.delete(id);
    }
}
