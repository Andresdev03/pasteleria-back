package com.pasteleria.backend.service;

import com.pasteleria.backend.model.Producto;
import com.pasteleria.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<Producto> listar(String categoria, String texto) {
        return repository.buscar(categoria == null ? "" : categoria.trim(), texto == null ? "" : texto.trim());
    }

    public List<String> categorias() {
        return repository.categorias();
    }

    public Producto obtener(String codigo) {
        return repository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + codigo));
    }

    public Producto crear(Producto producto) {
        if (repository.existsByCodigoIgnoreCase(producto.getCodigo().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese código.",
                    Map.of("codigo", "Ya existe un producto con ese código."));
        }
        producto.setId(null);
        producto.setCodigo(producto.getCodigo().trim().toUpperCase());
        return repository.save(producto);
    }

    /**
     * El código identifica al producto y no se cambia; se actualizan nombre, categoría, precio y stock.
     * Solo el administrador llega hasta aquí (ver SecurityConfig): el vendedor no puede modificar el stock.
     */
    public Producto actualizar(String codigo, Producto datos) {
        Producto actual = obtener(codigo);
        actual.setNombre(datos.getNombre());
        actual.setCategoria(datos.getCategoria());
        actual.setPrecio(datos.getPrecio());
        actual.setStock(datos.getStock());
        return repository.save(actual);
    }

    public void eliminar(String codigo) {
        repository.delete(obtener(codigo));
    }
}
