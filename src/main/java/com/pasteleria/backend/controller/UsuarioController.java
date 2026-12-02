package com.pasteleria.backend.controller;

import com.pasteleria.backend.dto.LoginRequest;
import com.pasteleria.backend.dto.RegistroRequest;
import com.pasteleria.backend.dto.SesionResponse;
import com.pasteleria.backend.dto.UsuarioResponse;
import com.pasteleria.backend.model.Usuario;
import com.pasteleria.backend.security.JwtService;
import com.pasteleria.backend.service.ApiException;
import com.pasteleria.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Usuarios", description = "Registro, inicio de sesión y renovación del token JWT")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;
    private final JwtService jwtService;

    public UsuarioController(UsuarioService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Registra un cliente y deja la sesión iniciada (devuelve token)")
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public SesionResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return sesion(service.registrar(request));
    }

    @Operation(summary = "Inicia sesión con correo y contraseña (devuelve token)")
    @PostMapping("/login")
    public SesionResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request.email(), request.password())
                .map(this::sesion)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
    }

    /**
     * Renovación del token: con un token todavía válido se obtiene uno nuevo con el plazo completo.
     * El front la llama al recargar la página, así la sesión se mantiene y se confirma que el usuario sigue existiendo.
     */
    @Operation(summary = "Renueva el token JWT de la sesión actual (requiere token)")
    @PostMapping("/renovar")
    public SesionResponse renovar(@AuthenticationPrincipal Long usuarioId) {
        return sesion(service.requerir(usuarioId));
    }

    private SesionResponse sesion(Usuario usuario) {
        return new SesionResponse(jwtService.generar(usuario), UsuarioResponse.desde(usuario));
    }
}
