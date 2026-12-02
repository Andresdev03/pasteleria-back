package com.pasteleria.backend.controller;

import com.pasteleria.backend.model.Producto;
import com.pasteleria.backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** CRUD de productos. Quién puede usar cada endpoint se define en SecurityConfig (crear/editar/eliminar: solo ADMIN). */
@Tag(name = "Productos", description = "Catálogo (público) y mantenedor de productos (solo administrador)")
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @Operation(summary = "Lista productos, con filtro opcional por categoría y búsqueda por nombre")
    @GetMapping
    public List<Producto> listar(@RequestParam(required = false) String categoria,
                                 @RequestParam(required = false) String q) {
        return service.listar(categoria, q);
    }

    @Operation(summary = "Lista las categorías existentes")
    @GetMapping("/categorias")
    public List<String> categorias() {
        return service.categorias();
    }

    @Operation(summary = "Detalle de un producto por su código")
    @GetMapping("/{codigo}")
    public Producto obtener(@PathVariable String codigo) {
        return service.obtener(codigo);
    }

    @Operation(summary = "Crea un producto (solo ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody Producto producto) {
        return service.crear(producto);
    }

    @Operation(summary = "Actualiza nombre, categoría, precio y stock (solo ADMIN; el vendedor recibe 403)")
    @PutMapping("/{codigo}")
    public Producto actualizar(@PathVariable String codigo, @Valid @RequestBody Producto producto) {
        return service.actualizar(codigo, producto);
    }

    @Operation(summary = "Elimina un producto (solo ADMIN)")
    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String codigo) {
        service.eliminar(codigo);
    }
}
