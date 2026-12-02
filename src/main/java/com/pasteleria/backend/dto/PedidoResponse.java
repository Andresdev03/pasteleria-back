package com.pasteleria.backend.dto;

import com.pasteleria.backend.model.Pedido;

import java.time.LocalDateTime;
import java.util.List;

/** Pedido o cotización. En una cotización, id, usuarioId, cliente y fecha vienen nulos. */
public record PedidoResponse(Long id, Long usuarioId, String cliente, LocalDateTime fecha, List<ItemResponse> items,
                             long subtotal, int porcentajeDescuento, long descuento, long total) {

    public static PedidoResponse desde(Pedido p) {
        return new PedidoResponse(p.getId(), p.getUsuarioId(), p.getCliente(), p.getFecha(),
                p.getItems().stream().map(ItemResponse::desde).toList(),
                p.getSubtotal(), p.getPorcentajeDescuento(), p.getDescuento(), p.getTotal());
    }
}
