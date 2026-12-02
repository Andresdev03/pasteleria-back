package com.pasteleria.backend.repository;

import com.pasteleria.backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    /** Filtra por categoría (vacía = todas) y por texto en el nombre (vacío = todos). */
    @Query("""
            select p from Producto p
            where (:categoria = '' or p.categoria = :categoria)
              and lower(p.nombre) like lower(concat('%', :texto, '%'))
            order by p.codigo
            """)
    List<Producto> buscar(String categoria, String texto);

    @Query("select distinct p.categoria from Producto p order by p.categoria")
    List<String> categorias();
}
