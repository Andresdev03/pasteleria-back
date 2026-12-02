package com.pasteleria.backend;

import com.pasteleria.backend.model.Producto;
import com.pasteleria.backend.model.Usuario;
import com.pasteleria.backend.repository.ProductoRepository;
import com.pasteleria.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** En el primer arranque carga el catálogo del caso y los usuarios de prueba (administrador y vendedor). */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(ProductoRepository productos, UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.productos = productos;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (productos.count() == 0) {
            productos.saveAll(List.of(
                    new Producto("TC001", "Torta Cuadrada de Chocolate", "Tortas Cuadradas", 45000, 10),
                    new Producto("TC002", "Torta Cuadrada de Frutas", "Tortas Cuadradas", 50000, 8),
                    new Producto("TT001", "Torta Circular de Vainilla", "Tortas Circulares", 40000, 10),
                    new Producto("TT002", "Torta Circular de Manjar", "Tortas Circulares", 42000, 6),
                    new Producto("PI001", "Mousse de Chocolate", "Postres Individuales", 5000, 30),
                    new Producto("PI002", "Tiramisú Clásico", "Postres Individuales", 5500, 25),
                    new Producto("PSA001", "Torta Sin Azúcar de Naranja", "Productos Sin Azúcar", 48000, 5),
                    new Producto("PSA002", "Cheesecake Sin Azúcar", "Productos Sin Azúcar", 47000, 5),
                    new Producto("PT001", "Empanada de Manzana", "Pastelería Tradicional", 3000, 40),
                    new Producto("PT002", "Tarta de Santiago", "Pastelería Tradicional", 6000, 20),
                    new Producto("PG001", "Brownie Sin Gluten", "Productos Sin Gluten", 4000, 30),
                    new Producto("PG002", "Pan Sin Gluten", "Productos Sin Gluten", 3500, 15),
                    new Producto("PV001", "Torta Vegana de Chocolate", "Productos Vegana", 50000, 4),
                    new Producto("PV002", "Galletas Veganas de Avena", "Productos Vegana", 4500, 50),
                    new Producto("TE001", "Torta Especial de Cumpleaños", "Tortas Especiales", 55000, 3),
                    new Producto("TE002", "Torta Especial de Boda", "Tortas Especiales", 60000, 2)));
        }
        crearSiNoExiste("Administrador", "admin@pasteleria.test", "admin2026", Usuario.ADMIN);
        crearSiNoExiste("Vendedor", "vendedor@pasteleria.test", "vendedor2026", Usuario.VENDEDOR);
    }

    private void crearSiNoExiste(String nombre, String email, String password, String rol) {
        if (!usuarios.existsByEmailIgnoreCase(email)) {
            usuarios.save(new Usuario(nombre, email, 30, "", passwordEncoder.encode(password), rol));
        }
    }
}
