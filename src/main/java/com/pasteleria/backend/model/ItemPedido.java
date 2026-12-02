package com.pasteleria.backend.model;

import jakarta.persistence.Embeddable;

/** Línea de un pedido. Guarda nombre y precio del momento de la compra, aunque el catálogo cambie después. */
@Embeddable
public class ItemPedido {

    private String codigo;
    private String nombre;
    private long precioUnitario;
    private int cantidad;

    public ItemPedido() {
    }

    public ItemPedido(String codigo, String nombre, long precioUnitario, int cantidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public long getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(long precioUnitario) { this.precioUnitario = precioUnitario; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
