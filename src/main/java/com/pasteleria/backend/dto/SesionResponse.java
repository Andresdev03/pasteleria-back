package com.pasteleria.backend.dto;

/** Respuesta del registro, del inicio de sesión y de la renovación: el token JWT y los datos del usuario. */
public record SesionResponse(String token, UsuarioResponse usuario) {
}
