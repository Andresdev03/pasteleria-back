package com.pasteleria.backend.controller;

import com.pasteleria.backend.dto.PedidoRequest;
import com.pasteleria.backend.dto.PedidoResponse;
import com.pasteleria.backend.model.Usuario;
import com.pasteleria.backend.service.PedidoService;
import com.pasteleria.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * El usuario que hace la petición sale del token JWT: @AuthenticationPrincipal entrega el id que dejó JwtFiltro
 * (o null si la petición no trae token).
 */
@Tag(name = "Pedidos", description = "Cotización del carrito, compras e historial")
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;
    private final UsuarioService usuarios;

    public PedidoController(PedidoService service, UsuarioService usuarios) {
        this.service = service;
        this.usuarios = usuarios;
    }

    /**
     * Calcula el carrito con los precios y descuentos del servidor, sin guardar nada.
     * Sin sesión se cotiza sin descuento; con sesión se aplica el descuento del usuario.
     */
    @Operation(summary = "Cotiza el carrito (público; con token aplica el descuento del usuario)")
    @PostMapping("/cotizar")
    public PedidoResponse cotizar(@AuthenticationPrincipal Long usuarioId, @Valid @RequestBody PedidoRequest request) {
        Usuario usuario = usuarioId == null ? null : usuarios.requerir(usuarioId);
        return PedidoResponse.desde(service.cotizar(request.items(), usuario));
    }

    @Operation(summary = "Confirma la compra y descuenta el stock (requiere token)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(@AuthenticationPrincipal Long usuarioId, @Valid @RequestBody PedidoRequest request) {
        Usuario usuario = usuarios.requerir(usuarioId);
        return PedidoResponse.desde(service.crear(request.items(), usuario));
    }

    @Operation(summary = "Historial: el cliente ve los suyos; administrador y vendedor ven todos (requiere token)")
    @GetMapping
    public List<PedidoResponse> listar(@AuthenticationPrincipal Long usuarioId) {
        Usuario usuario = usuarios.requerir(usuarioId);
        return service.listar(usuario).stream().map(PedidoResponse::desde).toList();
    }
}
