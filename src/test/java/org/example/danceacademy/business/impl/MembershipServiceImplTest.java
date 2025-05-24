package org.example.danceacademy.business.impl;

import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.persistence.MembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class MembershipServiceImplTest {

    @Mock
    private MembershipRepository membershipRepository;

    @InjectMocks
    private MembershipServiceImpl membershipService;

    private Membership basicMembership;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        basicMembership = Membership.builder()
                .id(1L)
                .name("Basic")
                .price(29.99)
                .build();

    }

    @Test
    void createMembership_shouldReturnCreatedMembership() {
        when(membershipRepository.create(basicMembership)).thenReturn(basicMembership);

        Membership result = membershipService.createMembership(basicMembership);

        assertNotNull(result);
        assertEquals(basicMembership.getName(), result.getName());
        verify(membershipRepository).create(basicMembership);
    }

    @Test
    void updateMembership_shouldReturnUpdatedMembership() {
        Membership updated = Membership.builder()
                .id(1L)
                .name("Premium")
                .price(49.99)
                .build();

        when(membershipRepository.update(1L, updated)).thenReturn(updated);

        Membership result = membershipService.updateMembership(1L, updated);

        assertNotNull(result);
        assertEquals("Premium", result.getName());
        verify(membershipRepository).update(1L, updated);
    }

    @Test
    void getAllMemberships_shouldReturnList() {
        List<Membership> memberships = Arrays.asList(basicMembership);
        when(membershipRepository.findAll()).thenReturn(memberships);

        List<Membership> result = membershipService.getAllMemberships();

        assertEquals(1, result.size());
        verify(membershipRepository).findAll();
    }

    @Test
    void getMembershipById_shouldReturnMembership() {
        when(membershipRepository.findById(1L)).thenReturn(basicMembership);

        Membership result = membershipService.getMembershipById(1L);

        assertNotNull(result);
        assertEquals("Basic", result.getName());
        verify(membershipRepository).findById(1L);
    }

    @Test
    void deleteMembership_shouldCallRepository() {
        doNothing().when(membershipRepository).delete(1L);

        membershipService.deleteMembership(1L);

        verify(membershipRepository).delete(1L);
    }
}
