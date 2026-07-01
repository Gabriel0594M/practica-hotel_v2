package com.uti.svcreservations.service;

import com.uti.svcreservations.client.RoomsRestTemplateClient;
import com.uti.svcreservations.client.RoomsWebClient;
import com.uti.svcreservations.dto.RoomAvailabilityResponse;
import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.exception.RoomServiceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomIntegrationService {

    private final RoomsRestTemplateClient roomsRestTemplateClient;
    private final RoomsWebClient roomsWebClient;

    @CircuitBreaker(name = "roomServices", fallbackMethod = "roomAvailabilityFallback")
    @Retry(name = "roomServices")
    public RoomAvailabilityResponse fetchRoomAvailability(Long roomId) {
        return roomsRestTemplateClient.getRoomAvailability(roomId);
    }

    @CircuitBreaker(name = "roomServices", fallbackMethod = "roomByIdRestTemplateFallback")
    @Retry(name = "roomServices")
    public RoomResponse fetchRoomByIdWithRestTemplate(Long roomId) {
        return roomsRestTemplateClient.getRoomById(roomId);
    }

    @CircuitBreaker(name = "roomServices", fallbackMethod = "roomByIdWebClientCreateFallback")
    @Retry(name = "roomServices")
    public RoomResponse fetchRoomByIdWithWebClientForCreate(Long roomId) {
        return roomsWebClient.getRoomById(roomId);
    }

    @CircuitBreaker(name = "roomServices", fallbackMethod = "roomByIdWebClientListFallback")
    @Retry(name = "roomServices")
    public RoomResponse fetchRoomByIdWithWebClientForList(Long roomId) {
        return roomsWebClient.getRoomById(roomId);
    }

    @CircuitBreaker(name = "roomServices", fallbackMethod = "roomUpdateFallback")
    @Retry(name = "roomServices")
    public RoomResponse updateRoomAvailability(Long roomId, Integer availableRooms) {
        return roomsWebClient.updateRoomAvailability(roomId, availableRooms);
    }

    public RoomAvailabilityResponse roomAvailabilityFallback(Long roomId, Throwable throwable) {
        log.warn("Fallback availability activated for roomId {}: {}", roomId, throwable.getMessage());
        throw new RoomServiceException("La informacion de la habitacion no esta disponible temporalmente");
    }

    public RoomResponse roomByIdWebClientCreateFallback(Long roomId, Throwable throwable) {
        log.warn("Fallback room detail (create) activated for roomId {}: {}", roomId, throwable.getMessage());
        throw new RoomServiceException("La informacion de la habitacion no esta disponible temporalmente");
    }

    public RoomResponse roomByIdRestTemplateFallback(Long roomId, Throwable throwable) {
        log.warn("Fallback room detail (rest template) activated for roomId {}: {}", roomId, throwable.getMessage());
        return RoomResponse.builder()
                .id(roomId)
                .roomNumber("Informacion de habitacion temporalmente no disponible")
                .type("UNKNOWN")
                .pricePerNight(0.0)
                .build();
    }

    public RoomResponse roomByIdWebClientListFallback(Long roomId, Throwable throwable) {
        log.warn("Fallback room detail (list) activated for roomId {}: {}", roomId, throwable.getMessage());
        return RoomResponse.builder()
                .id(roomId)
                .roomNumber("Informacion de habitacion temporalmente no disponible")
                .type("UNKNOWN")
                .pricePerNight(0.0)
                .build();
    }

    public RoomResponse roomUpdateFallback(Long roomId, Integer availableRooms, Throwable throwable) {
        log.warn("Fallback room update activated for roomId {}: {}", roomId, throwable.getMessage());
        throw new RoomServiceException("No fue posible actualizar la disponibilidad de la habitacion");
    }
}