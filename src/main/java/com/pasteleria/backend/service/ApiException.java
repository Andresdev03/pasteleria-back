package com.pasteleria.backend.service;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** Error de negocio con código HTTP y, opcionalmente, el detalle por campo del formulario. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final transient Map<String, String> errores;

    public ApiException(HttpStatus status, String mensaje) {
        this(status, mensaje, Map.of());
    }

    public ApiException(HttpStatus status, String mensaje, Map<String, String> errores) {
        super(mensaje);
        this.status = status;
        this.errores = errores;
    }

    public HttpStatus getStatus() { return status; }
    public Map<String, String> getErrores() { return errores; }
}
