package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.domain.Membership;
import org.example.danceacademy.persistence.jpa.entity.MembershipEntity;

public class MembershipConverter {

    public static MembershipEntity convertToEntity(Membership membership) {
        if (membership == null) {
            return null;
        }

        return new MembershipEntity(
                membership.getId(),
                membership.getName(),
                membership.getPrice()
        );
    }

    public static Membership convertToDomain(MembershipEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Membership(
                entity.getId(),
                entity.getName(),
                entity.getPrice()
        );
    }
}
