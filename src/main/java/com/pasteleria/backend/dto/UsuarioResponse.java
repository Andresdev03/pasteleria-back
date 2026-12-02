package com.pasteleria.backend.dto;

import com.pasteleria.backend.model.Usuario;
import com.pasteleria.backend.service.Descuentos;

/** Datos del usuario que se devuelven al front (sin la contraseña). */
public record UsuarioResponse(Long id, String nombre, String email, int edad, String codigoPromo, String rol,
                              int descuentoPorcentaje) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getEdad(), u.getCodigoPromo(),
                u.getRol(), Descuentos.porcentaje(u));
    }
}
