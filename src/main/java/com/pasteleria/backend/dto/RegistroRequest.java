package com.pasteleria.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos del formulario de registro. La confirmación de contraseña se valida en el front. */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres.")
        String nombre,

        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "Ingresa un correo electrónico válido.")
        String email,

        @NotNull(message = "La edad es obligatoria.")
        @Min(value = 1, message = "Ingresa una edad válida entre 1 y 120.")
        @Max(value = 120, message = "Ingresa una edad válida entre 1 y 120.")
        Integer edad,

        /** Opcional. Solo se acepta FELICES50. */
        String codigoPromo,

        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres.")
        String password) {
}
