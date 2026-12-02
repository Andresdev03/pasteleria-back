package com.pasteleria.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    public static final String CLIENTE = "CLIENTE";
    /** Puede consultar productos, stock y todos los pedidos, pero no modificar productos ni stock. */
    public static final String VENDEDOR = "VENDEDOR";
    public static final String ADMIN = "ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String email;

    private int edad;

    /** Código promocional válido (FELICES50) o vacío. */
    private String codigoPromo;

    /** Hash BCrypt de la contraseña. */
    @Column(nullable = false)
    private String password;

    /** Perfil: CLIENTE, VENDEDOR o ADMIN. */
    @Column(nullable = false)
    private String rol = CLIENTE;

    public Usuario() {
    }

    public Usuario(String nombre, String email, int edad, String codigoPromo, String password, String rol) {
        this.nombre = nombre;
        this.email = email;
        this.edad = edad;
        this.codigoPromo = codigoPromo;
        this.password = password;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public String getCodigoPromo() { return codigoPromo; }
    public void setCodigoPromo(String codigoPromo) { this.codigoPromo = codigoPromo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
