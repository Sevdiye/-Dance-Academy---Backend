// src/main/java/org/example/danceacademy/persistence/jpa/converters/BookingEntityConverter.java
package org.example.danceacademy.persistence.jpa.converters;

import org.example.danceacademy.business.exception.NotificationNotFoundException;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.jpa.entity.BookingEntity;
import org.example.danceacademy.persistence.jpa.entity.DanceClassEntity;
import org.example.danceacademy.persistence.jpa.entity.UserEntity;

public class BookingEntityConverter {

    private BookingEntityConverter() {} // Private constructor for utility class

    // Corrected: Uses dedicated UserEntityConverter and DanceClassEntityConverter
    public static BookingEntity domainToEntity(Booking booking) {
        if (booking == null) {
            return null;
        }
        UserEntity userEntity = UserEntityConverter.domainToEntity(booking.getUser());
        DanceClassEntity danceClassEntity;
        try {
            danceClassEntity = DanceClassEntityConverter.domainToEntity(booking.getDanceClass());

        } catch (NullPointerException e) {
            throw new NotificationNotFoundException(e.getMessage());
        }

        return new BookingEntity(
                booking.getId(),
                userEntity,
                danceClassEntity,
                booking.getBookingDate(),
                booking.getBookingStatus()
        );
    }

    // Corrected: Uses dedicated UserEntityConverter and DanceClassEntityConverter for full hydration
    public static Booking entityToDomain(BookingEntity entity) {
        if (entity == null) {
            return null;
        }

        // THIS IS THE CRUCIAL FIX:
        // Use the dedicated UserEntityConverter to convert UserEntity to User domain object
        User userDomain;
        DanceClass danceClassDomain;
        try {
            userDomain = UserEntityConverter.entityToDomain(entity.getUser());
            danceClassDomain = DanceClassEntityConverter.entityToDomain(entity.getDanceClass());

        } catch (Exception e) {
            throw new NotificationNotFoundException(e.getMessage());
        }
        // Use the dedicated DanceClassEntityConverter to convert DanceClassEntity to DanceClass domain object

        return new Booking(
                entity.getId(),
                userDomain, // Pass the fully converted User domain object
                danceClassDomain, // Pass the fully converted DanceClass domain object
                entity.getBookingDate(),
                entity.getBookingStatus()
        );
    }
}
