package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import org.example.danceacademy.business.exception.DanceClassNotFoundException;
import org.example.danceacademy.controller.dto.membership.CreateMembershipRequest;
import org.example.danceacademy.controller.dto.membership.CreateMembershipResponse;
import org.example.danceacademy.controller.dto.membership.GetAllMembershipsResponse;
import org.example.danceacademy.controller.dto.membership.UpdateMembershipRequest;
import org.example.danceacademy.business.MembershipService;
import org.example.danceacademy.controller.converters.MembershipConverter;
import org.example.danceacademy.domain.Membership;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PostMapping
    @RolesAllowed("ADMIN")
    public ResponseEntity<CreateMembershipResponse> createMembership(@RequestBody CreateMembershipRequest request) {
        Membership membership = MembershipConverter.fromCreateRequest(request);
        Membership createdMembership = membershipService.createMembership(membership);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MembershipConverter.toCreateResponse(createdMembership));
    }

    @PutMapping("/{id}")
    @RolesAllowed("ADMIN")
    public ResponseEntity<Void> updateMembership(@PathVariable Long id, @RequestBody UpdateMembershipRequest request) {
        try {
            Membership membership = MembershipConverter.fromUpdateRequest(request);
            membership.setId(id);
            membershipService.updateMembership(id, membership);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    }

    @DeleteMapping("/{id}")
    @RolesAllowed("ADMIN")
    public ResponseEntity<Void> deleteMembership(@PathVariable Long id) {
        membershipService.deleteMembership(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<GetAllMembershipsResponse>> getAllMemberships() {
        List<Membership> memberships = membershipService.getAllMemberships();
        List<GetAllMembershipsResponse> response = memberships.stream()
                .map(MembershipConverter::toGetAllResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

}
