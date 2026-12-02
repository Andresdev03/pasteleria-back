package com.pasteleria.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Se ejecuta una vez en cada petición, antes de llegar al controlador.
 * Si la petición trae el header "Authorization: Bearer <token>" y el token es válido,
 * deja registrado quién es el usuario (su id) y su rol, para que Spring Security
 * decida si puede usar el endpoint (ver SecurityConfig).
 * Si no trae token o el token no es válido, la petición sigue como anónima:
 * los endpoints públicos responden igual y los protegidos responden 401.
 *
 * No es un @Component a propósito: se crea en SecurityConfig para que corra solo dentro de Spring Security.
 */
public class JwtFiltro extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFiltro(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims datos = jwtService.validar(header.substring(7));
                Long usuarioId = Long.valueOf(datos.getSubject());
                String rol = datos.get("rol", String.class);
                // Spring Security trabaja con "autoridades"; por convención los roles llevan el prefijo ROLE_.
                var autenticacion = new UsernamePasswordAuthenticationToken(
                        usuarioId, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            } catch (JwtException | IllegalArgumentException e) {
                // Token alterado, mal formado o vencido: se ignora y la petición sigue sin usuario.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
