package org.example.danceacademy.persistence.jpa.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.persistence.MembershipRepository;
import org.example.danceacademy.persistence.jpa.converters.MembershipEntityConverter;
import org.example.danceacademy.persistence.jpa.JpaMembership;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class MembershipRepositoryImpl implements MembershipRepository {

    private final JpaMembership jpaMembership;

    @Override
    public Membership create(Membership membership) {
        var entity = MembershipEntityConverter.domainToEntity(membership);
        var savedEntity = jpaMembership.save(entity);
        return MembershipEntityConverter.entityToDomain(savedEntity);
    }

    @Override
    public Membership update(Long id, Membership membership) {
        var existing = jpaMembership.findById(id)
                .orElseThrow(() -> new RuntimeException("Membership not found with ID: " + id));
        existing.setName(membership.getName());
        existing.setPrice(membership.getPrice());
        var updated = jpaMembership.save(existing);
        return MembershipEntityConverter.entityToDomain(updated);
    }

    @Override
    public List<Membership> findAll() {
        return jpaMembership.findAll().stream()
                .map(MembershipEntityConverter::entityToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Membership findById(Long id) {
        return jpaMembership.findById(id)
                .map(MembershipEntityConverter::entityToDomain)
                .orElseThrow(() -> new RuntimeException("Membership not found with ID: " + id));
    }

    @Override
    public void delete(Long id) {
        if (!jpaMembership.existsById(id)) {
            throw new RuntimeException("Cannot delete. Membership not found with ID: " + id);
        }
        jpaMembership.deleteById(id);
    }
}
