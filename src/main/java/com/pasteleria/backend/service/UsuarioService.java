package com.pasteleria.backend.service;

import com.pasteleria.backend.dto.RegistroRequest;
import com.pasteleria.backend.model.Usuario;
import com.pasteleria.backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(RegistroRequest datos) {
        String email = datos.email().trim();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ese correo ya está registrado.",
                    Map.of("email", "Ese correo ya está registrado."));
        }
        String promo = datos.codigoPromo() == null ? "" : datos.codigoPromo().trim();
        if (!promo.isEmpty() && !Descuentos.codigoValido(promo)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Código promocional no válido.",
                    Map.of("codigoPromo", "Código promocional no válido."));
        }
        Usuario usuario = new Usuario(datos.nombre().trim(), email, datos.edad(), promo.toUpperCase(),
                passwordEncoder.encode(datos.password()), Usuario.CLIENTE);
        return repository.save(usuario);
    }

    /** Devuelve el usuario solo si el correo existe y la contraseña coincide con su hash. */
    public Optional<Usuario> login(String email, String password) {
        return repository.findByEmailIgnoreCase(email.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPassword()));
    }

    /**
     * Busca al usuario del token (el id lo deja JwtFiltro). Responde 401 si no hay token
     * o si el usuario ya no existe (por ejemplo, si se reinició la base de datos).
     */
    public Usuario requerir(Long usuarioId) {
        if (usuarioId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión.");
        }
        return repository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no válido. Inicia sesión nuevamente."));
    }
}
