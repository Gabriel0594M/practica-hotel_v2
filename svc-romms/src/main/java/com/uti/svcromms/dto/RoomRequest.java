package com.uti.svcromms.dto;

import com.uti.svcromms.model.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequest {

    @NotBlank(message = "El numero de habitacion es obligatorio")
    private String roomNumber;

    @NotNull(message = "El tipo de habitacion es obligatorio")
    private RoomType type;

    @NotNull(message = "El precio por noche es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio por noche debe ser mayor a 0")
    private Double pricePerNight;

    @NotNull(message = "La capacidad total es obligatoria")
    @Min(value = 1, message = "La capacidad total debe ser al menos 1")
    private Integer totalCapacity;

    @NotNull(message = "La cantidad de habitaciones disponibles es obligatoria")
    @Min(value = 0, message = "La cantidad de habitaciones disponibles debe ser mayor o igual a 0")
    private Integer availableRooms;

    private Integer floor;

    private String description;
}