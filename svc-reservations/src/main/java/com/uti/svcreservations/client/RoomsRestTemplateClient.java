package com.uti.svcreservations.client;

import com.uti.svcreservations.dto.RoomAvailabilityResponse;
import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.exception.RoomServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class RoomsRestTemplateClient {

    private final RestTemplate restTemplate;

    @Value("${rooms.service.url}")
    private String roomsServiceUrl;

    public RoomsRestTemplateClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public RoomAvailabilityResponse getRoomAvailability(Long roomId) {
        String url = roomsServiceUrl + "/api/v1/rooms/" + roomId + "/availability";
        log.info("RestTemplate - calling rooms service: GET {}", url);
        try {
            ResponseEntity<RoomAvailabilityResponse> response = restTemplate.getForEntity(url, RoomAvailabilityResponse.class);
            return response.getBody();
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RoomServiceException("Habitacion no encontrada en el servicio de habitaciones con id: " + roomId);
            }
            throw new RoomServiceException("Error de cliente al llamar al servicio de habitaciones: " + ex.getMessage(), ex);
        } catch (ResourceAccessException ex) {
            throw new RoomServiceException("No se pudo conectar con el servicio de habitaciones: " + ex.getMessage(), ex);
        }
    }

    public RoomResponse getRoomById(Long roomId) {
        String url = roomsServiceUrl + "/api/v1/rooms/" + roomId;
        log.info("RestTemplate - calling rooms service: GET {}", url);
        try {
            ResponseEntity<RoomResponse> response = restTemplate.getForEntity(url, RoomResponse.class);
            return response.getBody();
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RoomServiceException("Habitacion no encontrada en el servicio de habitaciones con id: " + roomId);
            }
            throw new RoomServiceException("Error de cliente al llamar al servicio de habitaciones: " + ex.getMessage(), ex);
        } catch (ResourceAccessException ex) {
            throw new RoomServiceException("No se pudo conectar con el servicio de habitaciones: " + ex.getMessage(), ex);
        }
    }
}