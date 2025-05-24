package org.example.danceacademy.controller.converters;

import org.example.danceacademy.controller.dto.membership.CreateMembershipRequest;
import org.example.danceacademy.controller.dto.membership.CreateMembershipResponse;
import org.example.danceacademy.controller.dto.membership.GetAllMembershipsResponse;
import org.example.danceacademy.domain.Membership;

public class MembershipConverter {

    public static Membership fromCreateRequest(CreateMembershipRequest request) {
        return new Membership(null, request.getName(), request.getPrice());
    }

    public static CreateMembershipResponse toCreateResponse(Membership membership) {
        return new CreateMembershipResponse(membership.getId(), membership.getName(), membership.getPrice());
    }

    public static GetAllMembershipsResponse toGetAllResponse(Membership membership) {
        return new GetAllMembershipsResponse(membership.getId(), membership.getName(), membership.getPrice());
    }

}
