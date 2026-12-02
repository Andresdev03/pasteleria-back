package com.pasteleria.backend.security;

import com.pasteleria.backend.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Genera y verifica los tokens JWT.
 *
 * Un JWT tiene tres partes separadas por puntos: cabecera, datos (claims) y firma.
 * La firma se calcula con una clave secreta que solo conoce el servidor (HMAC-SHA256),
 * así que si alguien modifica los datos del token (por ejemplo, cambia su rol a ADMIN), la firma
 * deja de coincidir y el token se rechaza.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(@Value("${jwt.secreto}") String secreto,
                      @Value("${jwt.expiracion-minutos}") long expiracionMinutos) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionMs = expiracionMinutos * 60_000;
    }

    /** Crea un token firmado con el id (subject), el correo y el rol del usuario. Vence en jwt.expiracion-minutos. */
    public String generar(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("rol", usuario.getRol())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
    }

    /**
     * Verifica la firma y la fecha de vencimiento, y devuelve los datos del token.
     * Lanza JwtException si el token fue alterado, está mal formado o ya venció.
     */
    public Claims validar(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
