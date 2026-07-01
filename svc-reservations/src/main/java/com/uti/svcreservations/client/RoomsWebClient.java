package com.uti.svcreservations.client;

import com.uti.svcreservations.dto.AvailabilityUpdateRequest;
import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.exception.RoomServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@Slf4j
public class RoomsWebClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${rooms.service.url}")
    private String roomsServiceUrl;

    public RoomsWebClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public RoomResponse getRoomById(Long roomId) {
        String url = roomsServiceUrl + "/api/v1/rooms/" + roomId;
        log.info("WebClient - calling rooms service: GET {}", url);
        try {
            return webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(RoomResponse.class)
                    .block();
        } catch (WebClientResponseException ex) {
            throw new RoomServiceException("Respuesta de error del servicio de habitaciones: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new RoomServiceException("No se pudo conectar con el servicio de habitaciones: " + ex.getMessage(), ex);
        }
    }

    public RoomResponse updateRoomAvailability(Long roomId, Integer availableRooms) {
        String url = roomsServiceUrl + "/api/v1/rooms/" + roomId + "/availability";
        log.info("WebClient - calling rooms service: PATCH {} with availableRooms={}", url, availableRooms);
        try {
            return webClientBuilder.build()
                    .patch()
                    .uri(url)
                    .bodyValue(AvailabilityUpdateRequest.builder().availableRooms(availableRooms).build())
                    .retrieve()
                    .bodyToMono(RoomResponse.class)
                    .block();
        } catch (WebClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RoomServiceException("Habitacion no encontrada en el servicio de habitaciones con id: " + roomId);
            }
            throw new RoomServiceException("Respuesta de error del servicio de habitaciones: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new RoomServiceException("No se pudo conectar con el servicio de habitaciones: " + ex.getMessage(), ex);
        }
    }
}