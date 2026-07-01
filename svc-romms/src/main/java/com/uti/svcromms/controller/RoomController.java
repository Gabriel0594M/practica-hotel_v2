package com.uti.svcromms.controller;

import com.uti.svcromms.dto.AvailabilityResponse;
import com.uti.svcromms.dto.AvailabilityUpdateRequest;
import com.uti.svcromms.dto.RoomRequest;
import com.uti.svcromms.dto.RoomResponse;
import com.uti.svcromms.services.RoomService;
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
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
@Slf4j
public class RoomController {

    private final RoomService roomService;

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAllRooms() {
        log.info("GET /api/v1/rooms - Listing all rooms");
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getRoomById(@PathVariable Long id) {
        log.info("GET /api/v1/rooms/{} - Getting room by id", id);
        return ResponseEntity.ok(roomService.getRoomById(id));
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        log.info("POST /api/v1/rooms - Creating room {}", request.getRoomNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.createRoom(request));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getRoomAvailability(@PathVariable Long id) {
        log.info("GET /api/v1/rooms/{}/availability - Getting room availability", id);
        return ResponseEntity.ok(roomService.getRoomAvailability(id));
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<RoomResponse> updateAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityUpdateRequest request
    ) {
        log.info("PATCH /api/v1/rooms/{}/availability - Updating available rooms to {}", id, request.getAvailableRooms());
        return ResponseEntity.ok(roomService.updateAvailability(id, request.getAvailableRooms()));
    }
}