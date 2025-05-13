package org.example.danceacademy.controller;

import org.example.danceacademy.controller.dto.CreateMembershipRequest;
import org.example.danceacademy.controller.dto.UpdateMembershipRequest;
import org.example.danceacademy.controller.dto.CreateMembershipResponse;
import org.example.danceacademy.controller.dto.GetAllMembershipsResponse;
import org.example.danceacademy.business.MembershipService;
import org.example.danceacademy.controller.converters.MembershipConverter;
import org.example.danceacademy.domain.Membership;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PostMapping
    public ResponseEntity<CreateMembershipResponse> createMembership(@RequestBody CreateMembershipRequest request) {
        Membership membership = MembershipConverter.fromCreateRequest(request);
        Membership createdMembership = membershipService.createMembership(membership);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MembershipConverter.toCreateResponse(createdMembership));
    }

//    @PutMapping("/{id}")
//    public ResponseEntity<Void> updateMembership(@PathVariable Long id, @RequestBody UpdateMembershipRequest request) {
//        Membership membership = MembershipConverter.fromUpdateRequest(request);
//        membership.setId(id);
//        membershipService.updateMembership(membership);
//        return ResponseEntity.noContent().build();
//    }

    @DeleteMapping("/{id}")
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

//    @GetMapping("/{id}")
//    public ResponseEntity<GetAllMembershipsResponse> getMembershipById(@PathVariable Long id) {
//        Optional<Membership> membership = membershipService.getMembershipById(id);
//        return membership
//                .map(m -> ResponseEntity.ok(MembershipConverter.toGetAllResponse(m)))
//                .orElseGet(() -> ResponseEntity.notFound().<GetAllMembershipsResponse>build());
//    }
}
