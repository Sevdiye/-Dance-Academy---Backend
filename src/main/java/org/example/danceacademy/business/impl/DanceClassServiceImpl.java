package org.example.danceacademy.business.impl;

import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.DanceClassService;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.DanceClassNotFoundException;
import org.example.danceacademy.business.exception.InvalidDanceClassException;
import org.example.danceacademy.business.exception.NotificationNotFoundException;
import org.example.danceacademy.domain.*;
import org.example.danceacademy.persistence.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DanceClassServiceImpl implements DanceClassService {

    private final DanceClassRepository danceClassRepository;
    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    @Override
    public DanceClass create(DanceClass danceClass) {
        try {
            if (danceClass == null || danceClass.getName() == null || danceClass.getCapacity() <= 0) {
                throw new InvalidDanceClassException("Invalid dance class data.");
            }
            if (danceClass.getStartTime() == null || danceClass.getEndTime() == null) {
                throw new InvalidDanceClassException("Start time and end time must be provided.");
            }
            if (!danceClass.getEndTime().isAfter(danceClass.getStartTime())) {
                throw new InvalidDanceClassException("End time must be after start time.");
            }
            return danceClassRepository.create(danceClass);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during dance class creation.", e);
        }
    }

    @Override
    public DanceClass update(Long id, DanceClass updatedClass) {
        try {
            DanceClass existing = danceClassRepository.findById(id)
                    .orElseThrow(() -> new DanceClassNotFoundException("DanceClass not found"));

            if (updatedClass.getStartTime() == null || updatedClass.getEndTime() == null) {
                throw new InvalidDanceClassException("Start time and end time must be provided.");
            }
            if (!updatedClass.getEndTime().isAfter(updatedClass.getStartTime())) {
                throw new InvalidDanceClassException("End time must be after start time.");
            }

            existing.setName(updatedClass.getName());
            existing.setStartTime(updatedClass.getStartTime());
            existing.setEndTime(updatedClass.getEndTime());
            existing.setCapacity(updatedClass.getCapacity());
            existing.setCategory(updatedClass.getCategory());

            return danceClassRepository.create(existing);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error during dance class update.", e);
        }
    }

    @Override
    public List<DanceClass> getAll() {
        return danceClassRepository.findAll();
    }

    @Override
    public DanceClass getById(Long id) {
        return danceClassRepository.findById(id)
                .orElseThrow(() -> new DanceClassNotFoundException("DanceClass not found"));
    }

    @Override
    public void cancel(Long id) {

            DanceClass danceClass = danceClassRepository.findById(id)
                    .orElseThrow(() -> new DanceClassNotFoundException("DanceClass not found"));
            danceClassRepository.cancel(id);

        try {
            List<Booking> bookings = bookingService.getBookingsByDanceClassId(id);
            for (Booking booking : bookings) {
                bookingRepository.cancelBooking(booking.getId());
            }
        } catch (Exception e) {
            throw new NotificationNotFoundException("123");
        }
    }
}
