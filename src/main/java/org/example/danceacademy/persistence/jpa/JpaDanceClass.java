package org.example.danceacademy.persistence.jpa;

import org.example.danceacademy.persistence.jpa.entity.DanceClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JpaDanceClass extends JpaRepository<DanceClassEntity, Long> {

    // 1. Number of bookings per category
    @Query(value = "SELECT c.name AS category, COUNT(b.id) AS bookingCount " +
            "FROM booking b " +
            "JOIN dance_class dc ON b.dance_class_id = dc.id " +
            "JOIN category c ON dc.category_id = c.id " +
            "WHERE b.booking_status = 'CONFIRMED' " +
            "GROUP BY c.name " +
            "ORDER BY bookingCount DESC", nativeQuery = true)
    List<Object[]> getBookingCountPerCategory();

    // 2. Average class occupancy per category
    @Query(value = "SELECT c.name AS category, " +
            "ROUND(AVG(class_stats.confirmed_count / class_stats.capacity), 2) AS avgOccupancy " +
            "FROM ( " +
            "  SELECT dc.id, dc.category_id, dc.capacity, " +
            "         COUNT(b.id) AS confirmed_count " +
            "  FROM dance_class dc " +
            "  LEFT JOIN booking b ON dc.id = b.dance_class_id AND b.booking_status = 'CONFIRMED' " +
            "  GROUP BY dc.id " +
            ") AS class_stats " +
            "JOIN category c ON class_stats.category_id = c.id " +
            "GROUP BY c.name", nativeQuery = true)
    List<Object[]> getAverageOccupancyPerCategory();

    // 3. Most popular classes by confirmed bookings
    @Query(value = "SELECT dc.name AS className, COUNT(b.id) AS confirmedBookings " +
            "FROM dance_class dc " +
            "LEFT JOIN booking b ON dc.id = b.dance_class_id AND b.booking_status = 'CONFIRMED' " +
            "GROUP BY dc.id, dc.name " +
            "ORDER BY confirmedBookings DESC " +
            "LIMIT 10", nativeQuery = true)
    List<Object[]> getMostPopularClasses();
}
