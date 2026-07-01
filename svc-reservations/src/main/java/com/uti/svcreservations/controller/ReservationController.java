package com.uti.svcreservations.controller;

import com.uti.svcreservations.dto.ReservationRequest;
import com.uti.svcreservations.dto.ReservationResponse;
import com.uti.svcreservations.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Slf4j
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationRequest request) {
        log.info("POST /api/v1/reservations - Creating reservation for room {}", request.getRoomId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.createReservation(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        log.info("GET /api/v1/reservations/{} - Getting reservation", id);
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @GetMapping("/guest/{email}")
    public ResponseEntity<List<ReservationResponse>> getReservationsByGuestEmail(@PathVariable String email) {
        log.info("GET /api/v1/reservations/guest/{} - Getting reservations by email", email);
        return ResponseEntity.ok(reservationService.getReservationsByGuestEmail(email));
    }

    @PatchMapping("/{id}/checkout")
    public ResponseEntity<ReservationResponse> checkout(@PathVariable Long id) {
        log.info("PATCH /api/v1/reservations/{}/checkout - Performing checkout", id);
        return ResponseEntity.ok(reservationService.checkout(id));
    }
}