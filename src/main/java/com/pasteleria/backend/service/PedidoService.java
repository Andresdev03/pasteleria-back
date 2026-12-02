package com.pasteleria.backend.service;

import com.pasteleria.backend.dto.ItemRequest;
import com.pasteleria.backend.model.ItemPedido;
import com.pasteleria.backend.model.Pedido;
import com.pasteleria.backend.model.Producto;
import com.pasteleria.backend.model.Usuario;
import com.pasteleria.backend.repository.PedidoRepository;
import com.pasteleria.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos) {
        this.pedidos = pedidos;
        this.productos = productos;
    }

    /** Calcula subtotal, descuento y total con los precios del catálogo, sin guardar nada. */
    public Pedido cotizar(List<ItemRequest> items, Usuario usuario) {
        Pedido pedido = calcular(items, usuario);
        pedido.setFecha(null);
        return pedido;
    }

    /**
     * Guarda el pedido del usuario y descuenta el stock de cada producto.
     * El total se recalcula aquí: nunca se confía en montos enviados por el front.
     * @Transactional: si algo falla a mitad de camino, no queda ni el pedido ni el stock a medio descontar.
     */
    @Transactional
    public Pedido crear(List<ItemRequest> items, Usuario usuario) {
        Pedido pedido = calcular(items, usuario);
        for (ItemPedido linea : pedido.getItems()) {
            Producto producto = productos.findByCodigoIgnoreCase(linea.getCodigo()).orElseThrow();
            producto.setStock(producto.getStock() - linea.getCantidad());
            productos.save(producto);
        }
        pedido.setUsuarioId(usuario.getId());
        pedido.setCliente(usuario.getEmail());
        return pedidos.save(pedido);
    }

    /** Un cliente ve solo sus pedidos; el administrador y el vendedor ven todos. */
    public List<Pedido> listar(Usuario usuario) {
        if (Usuario.ADMIN.equals(usuario.getRol()) || Usuario.VENDEDOR.equals(usuario.getRol())) {
            return pedidos.findAllByOrderByFechaDesc();
        }
        return pedidos.findByUsuarioIdOrderByFechaDesc(usuario.getId());
    }

    private Pedido calcular(List<ItemRequest> items, Usuario usuario) {
        // Si el mismo producto viene repetido, se suman las cantidades.
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (ItemRequest item : items) {
            cantidades.merge(item.codigo().trim().toUpperCase(), item.cantidad(), Integer::sum);
        }

        List<ItemPedido> lineas = new ArrayList<>();
        long subtotal = 0;
        for (Map.Entry<String, Integer> e : cantidades.entrySet()) {
            Producto producto = productos.findByCodigoIgnoreCase(e.getKey())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                            "Producto no encontrado: " + e.getKey()));
            if (e.getValue() > producto.getStock()) {
                throw new ApiException(HttpStatus.CONFLICT, "Stock insuficiente para " + producto.getNombre()
                        + " (disponibles: " + producto.getStock() + ").");
            }
            lineas.add(new ItemPedido(producto.getCodigo(), producto.getNombre(), producto.getPrecio(), e.getValue()));
            subtotal += producto.getPrecio() * e.getValue();
        }

        int porcentaje = Descuentos.porcentaje(usuario);
        long descuento = subtotal * porcentaje / 100;

        Pedido pedido = new Pedido();
        pedido.setItems(lineas);
        pedido.setSubtotal(subtotal);
        pedido.setPorcentajeDescuento(porcentaje);
        pedido.setDescuento(descuento);
        pedido.setTotal(subtotal - descuento);
        return pedido;
    }
}
