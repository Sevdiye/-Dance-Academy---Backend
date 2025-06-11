package org.example.danceacademy.business.impl;

import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.persistence.MembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.*;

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

    private Membership membership1;
    private Membership membership2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        membership1 = Membership.builder().id(1L).name("Basic").price(30.0).build();
        membership2 = Membership.builder().id(2L).name("Premium").price(50.0).build();
    }

    @Test
    void createMembership_shouldReturnCreatedMembership() {
        when(membershipRepository.create(membership1)).thenReturn(membership1);

        Membership result = membershipService.createMembership(membership1);

        assertNotNull(result);
        assertEquals(membership1, result);
        verify(membershipRepository, times(1)).create(membership1);
    }

    @Test
    void updateMembership_shouldReturnUpdatedMembership() {
        when(membershipRepository.update(1L, membership1)).thenReturn(membership1);

        Membership result = membershipService.updateMembership(1L, membership1);

        assertNotNull(result);
        assertEquals(membership1, result);
        verify(membershipRepository, times(1)).update(1L, membership1);
    }

    @Test
    void getAllMemberships_shouldReturnAllMemberships() {
        List<Membership> memberships = Arrays.asList(membership1, membership2);
        when(membershipRepository.findAll()).thenReturn(memberships);

        List<Membership> result = membershipService.getAllMemberships();

        assertEquals(2, result.size());
        assertTrue(result.contains(membership1));
        assertTrue(result.contains(membership2));
        verify(membershipRepository, times(1)).findAll();
    }

    @Test
    void getMembershipById_shouldReturnMembership() {
        when(membershipRepository.findById(1L)).thenReturn(membership1);

        Membership result = membershipService.getMembershipById(1L);

        assertNotNull(result);
        assertEquals(membership1, result);
        verify(membershipRepository, times(1)).findById(1L);
    }

    @Test
    void deleteMembership_shouldCallRepositoryDelete() {
        membershipService.deleteMembership(1L);

        verify(membershipRepository, times(1)).delete(1L);
    }
}
