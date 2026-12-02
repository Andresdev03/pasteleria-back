package com.pasteleria.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ItemRequest(
        @NotBlank(message = "El código del producto es obligatorio.") String codigo,
        @Min(value = 1, message = "La cantidad debe ser al menos 1.")
        @Max(value = 999, message = "La cantidad máxima por producto es 999.")
        int cantidad) {
}
