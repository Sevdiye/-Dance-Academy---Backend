package org.example.danceacademy.controller;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.example.danceacademy.business.DanceClassService;
import org.example.danceacademy.business.BookingService;
import org.example.danceacademy.business.exception.DanceClassNotFoundException;
import org.example.danceacademy.business.exception.InvalidDanceClassException;
import org.example.danceacademy.business.exception.NotificationNotFoundException;
import org.example.danceacademy.business.impl.NotificationService;
import org.example.danceacademy.controller.converters.DanceClassConverter;
import org.example.danceacademy.controller.dto.danceClass.*;
import org.example.danceacademy.domain.BookingStatus;
import org.example.danceacademy.domain.DanceClass;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(DanceClassController.class);

    @PostMapping
    @RolesAllowed("ADMIN")
    public ResponseEntity<?> createDanceClass(@RequestBody CreateDanceClassRequest request) {
        try {
            DanceClass danceClass = DanceClassConverter.createRequestToDanceClass(request);
            DanceClass created = danceClassService.create(danceClass);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(DanceClassConverter.danceClassToCreateResponse(created));
        } catch (InvalidDanceClassException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in createDanceClass: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @PutMapping("/{id}")
    @RolesAllowed("ADMIN")
    public ResponseEntity<?> updateDanceClass(@PathVariable Long id,
                                              @RequestBody UpdateDanceClassRequest request) {
        try {
            request.setId(id);
            DanceClass updated = DanceClassConverter.updateRequestToDanceClass(request);
            danceClassService.update(id, updated);
            return ResponseEntity.noContent().build();
        } catch (DanceClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (InvalidDanceClassException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in updateDanceClass: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @PutMapping("/{id}/cancel")
    @RolesAllowed("ADMIN")
    public ResponseEntity<?> cancelDanceClass(@PathVariable Long id) {
        try {
            danceClassService.cancel(id);
            return ResponseEntity.noContent().build();
        } catch (DanceClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (NotificationNotFoundException e) {
            log.error("Unexpected error in cancelDanceClass: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("An unexpected error occurred.");
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllDanceClasses() {
        try {
            List<GetAllDanceClassesResponse> response = danceClassService.getAll().stream()
                    .map(DanceClassConverter::toGetAllResponse)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Unexpected error in getAllDanceClasses: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDanceClassById(@PathVariable Long id) {
        try {
            DanceClass danceClass = danceClassService.getById(id);
            return ResponseEntity.ok(DanceClassConverter.toGetResponse(danceClass));
        } catch (DanceClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in getDanceClassById: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @GetMapping("/{id}/available-spots")
    public ResponseEntity<?> getAvailableSpots(@PathVariable Long id) {
        try {
            int capacity = danceClassService.getById(id).getCapacity();
            long confirmedBookings = bookingService.getBookingsByDanceClassId(id).stream()
                    .filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED)
                    .count();
            int availableSpots = capacity - (int) confirmedBookings;
            return ResponseEntity.ok(availableSpots);
        } catch (DanceClassNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in getAvailableSpots: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }
}
