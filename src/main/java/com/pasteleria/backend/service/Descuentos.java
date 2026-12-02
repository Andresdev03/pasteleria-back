package com.pasteleria.backend.service;

import com.pasteleria.backend.model.Usuario;

/** Reglas de descuento de la pastelería. Viven solo en el servidor para que el front no pueda alterarlas. */
public final class Descuentos {

    public static final String CODIGO_PROMO = "FELICES50";
    public static final int EDAD_MAYOR = 50;

    private Descuentos() {
    }

    public static boolean codigoValido(String codigo) {
        return codigo != null && CODIGO_PROMO.equalsIgnoreCase(codigo.trim());
    }

    /** 50 % para mayores de 50 años; si no, 10 % con el código FELICES50; si no, 0 %. No se acumulan. */
    public static int porcentaje(Usuario usuario) {
        if (usuario == null) {
            return 0;
        }
        if (usuario.getEdad() > EDAD_MAYOR) {
            return 50;
        }
        return codigoValido(usuario.getCodigoPromo()) ? 10 : 0;
    }
}
