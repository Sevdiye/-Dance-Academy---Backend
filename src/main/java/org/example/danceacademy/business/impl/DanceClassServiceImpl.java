package org.example.danceacademy.business.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.DanceClassService;
import org.example.danceacademy.domain.Booking;
import org.example.danceacademy.domain.DanceClass;
import org.example.danceacademy.domain.DanceClassStatus;
import org.example.danceacademy.domain.Notification;
import org.example.danceacademy.persistence.BookingRepository;
import org.example.danceacademy.persistence.DanceClassRepository;
import org.example.danceacademy.persistence.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DanceClassServiceImpl implements DanceClassService {

    private final DanceClassRepository danceClassRepository;
    private final BookingService bookingService;
    private final   NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    @Override
    public DanceClass create(DanceClass danceClass) {
        return danceClassRepository.create(danceClass);
    }

    @Override
    public DanceClass update(Long id, DanceClass updatedClass) {
        DanceClass existing = danceClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("DanceClass not found"));

        existing.setName(updatedClass.getName());
        existing.setStartTime(updatedClass.getStartTime());
        existing.setEndTime(updatedClass.getEndTime());
        existing.setCapacity(updatedClass.getCapacity());
        existing.setCategory(updatedClass.getCategory());

        return danceClassRepository.create(existing);
    }

    @Override
    public List<DanceClass> getAll() {
        return danceClassRepository.findAll();
    }

    @Override
    public DanceClass getById(Long id) {
        return danceClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("DanceClass not found"));
    }

    @Override
    public void cancel(Long id) {
        danceClassRepository.cancel(id);

        List<Booking> bookings = bookingService.getBookingsByDanceClassId(id);

        for (Booking booking : bookings) {
            bookingService.cancel(booking.getId());

//            // Create and send notification for each affected user
//            String message = "Your dance class '" + booking.getDanceClass().getName() + "' has been cancelled.";
//            Notification notification = new Notification();
//            notification.setUser(booking.getUser());
//            notification.setMessage(message);
//            notification.setRead(false);
//
//            // Save notification
//
//            notificationRepository.saveNotification(notification, booking.getUser());
//
//            // Send WebSocket notification
//            int unreadCount = notificationRepository.getUnreadCountByUserId(booking.getUser().getId());
//            notificationService.sendNotification(booking.getUser().getId(), unreadCount);
        }
    }


}
