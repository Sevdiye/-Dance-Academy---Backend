package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.DanceClassService;
import org.example.danceacademy.business.impl.NotificationService;
import org.example.danceacademy.controller.converters.DanceClassConverter;
import org.example.danceacademy.controller.dto.danceClass.*;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.DanceClass;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dance-classes")
@RequiredArgsConstructor
public class DanceClassController {

    private final DanceClassService danceClassService;
    private final BookingService bookingService;
    private final NotificationService notificationService;

    @PostMapping
    @RolesAllowed("ADMIN")
    public ResponseEntity<CreateDanceClassResponse> createDanceClass(@RequestBody CreateDanceClassRequest request) {
        DanceClass danceClass = DanceClassConverter.createRequestToDanceClass(request);
        DanceClass created = danceClassService.create(danceClass);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(DanceClassConverter.danceClassToCreateResponse(created));
    }
    @RolesAllowed("ADMIN")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateDanceClass(@PathVariable Long id,
                                                 @RequestBody UpdateDanceClassRequest request) {
        request.setId(id);
        DanceClass updated = DanceClassConverter.updateRequestToDanceClass(request);
        danceClassService.update(id, updated);

        return ResponseEntity.noContent().build();
    }
    @RolesAllowed("ADMIN")
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelDanceClass(@PathVariable Long id) {
        danceClassService.cancel(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping
    public ResponseEntity<List<GetAllDanceClassesResponse>> getAllDanceClasses() {
        List<GetAllDanceClassesResponse> response = danceClassService.getAll().stream()
                .map(DanceClassConverter::toGetAllResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetDanceClassResponse> getDanceClassById(@PathVariable Long id) {
        DanceClass danceClass = danceClassService.getById(id);
        return ResponseEntity.ok(DanceClassConverter.toGetResponse(danceClass));
    }
    @GetMapping("/{id}/available-spots")
    public ResponseEntity<Integer> getAvailableSpots(@PathVariable Long id) {
        // Get class capacity
        int capacity = danceClassService.getById(id).getCapacity();

        // Count confirmed bookings for this class
        long confirmedBookings = bookingService.getBookingsByDanceClassId(id).stream()
                .filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED)
                .count();

        int availableSpots = capacity - (int) confirmedBookings;
        return ResponseEntity.ok(availableSpots);
    }
}
