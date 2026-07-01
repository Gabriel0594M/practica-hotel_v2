package com.uti.svcreservations.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequest {

    @NotNull(message = "El id de la habitacion es obligatorio")
    private Long roomId;

    @NotBlank(message = "El nombre del huesped es obligatorio")
    private String guestName;

    @NotBlank(message = "El correo del huesped es obligatorio")
    @Email(message = "El correo del huesped debe ser valido")
    private String guestEmail;

    @NotNull(message = "La fecha de check-in es obligatoria")
    private LocalDate checkInDate;

    @NotNull(message = "La fecha de check-out es obligatoria")
    private LocalDate checkOutDate;
}