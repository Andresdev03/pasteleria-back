package com.pasteleria.backend.dto;

import com.pasteleria.backend.model.ItemPedido;

public record ItemResponse(String codigo, String nombre, long precioUnitario, int cantidad, long subtotal) {

    public static ItemResponse desde(ItemPedido i) {
        return new ItemResponse(i.getCodigo(), i.getNombre(), i.getPrecioUnitario(), i.getCantidad(),
                i.getPrecioUnitario() * i.getCantidad());
    }
}
