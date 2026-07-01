package com.uti.svcromms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityUpdateRequest {

    @NotNull(message = "La cantidad de habitaciones disponibles es obligatoria")
    @Min(value = 0, message = "La cantidad de habitaciones disponibles debe ser mayor o igual a 0")
    private Integer availableRooms;
}