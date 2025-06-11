package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.DanceClassStatus;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.jpa.entity.BookingEntity;
import org.example.danceacademy.persistence.jpa.entity.DanceClassEntity;
import org.example.danceacademy.persistence.jpa.entity.UserEntity;

public class BookingEntityConverter {

    public static BookingEntity domainToEntity(Booking booking) {
        return new BookingEntity(
                booking.getId(),
                new UserEntity(booking.getUser().getId(), null, null, null, null, null, null),
                new DanceClassEntity(
                        booking.getDanceClass().getId(),
                        null,
                        null,
                        null,
                        0,
                        null,
                        booking.getDanceClass().getStatus()
                ),
                booking.getBookingDate(),
                booking.getBookingStatus()
        );
    }

    public static Booking entityToDomain(BookingEntity entity) {
        return new Booking(
                entity.getId(),
                new User(entity.getUser().getId(), null, null, null, null, null, null),
                new DanceClass(
                        entity.getDanceClass().getId(),
                        entity.getDanceClass().getName(),
                        entity.getDanceClass().getStartTime(),
                        entity.getDanceClass().getEndTime(),
                        entity.getDanceClass().getCapacity(),
                        CategoryEntityConverter.entityToDomain(entity.getDanceClass().getCategory()),
                        entity.getDanceClass().getStatus()
                ),
                entity.getBookingDate(),
                entity.getBookingStatus()
        );
    }
}
