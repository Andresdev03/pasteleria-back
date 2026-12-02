package com.pasteleria.backend.config;

import com.pasteleria.backend.security.JwtFiltro;
import com.pasteleria.backend.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/**
 * Reglas de acceso de la API. Aquí se decide qué puede hacer cada rol:
 *
 * - Público: ver productos y categorías, registrarse, iniciar sesión, cotizar el carrito y la documentación Swagger.
 * - ADMIN: crear, editar (incluido el stock) y eliminar productos.
 * - VENDEDOR: puede ver productos y todos los pedidos, pero NO crear, editar ni eliminar productos,
 *   por lo tanto tampoco puede modificar el stock (corrección pedida en la retroalimentación).
 * - Cualquier usuario con sesión: confirmar compras, ver pedidos y renovar su token.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http
                // La API no usa cookies de sesión (el token viaja en cada petición), así que CSRF no aplica.
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                // Sin sesión en el servidor: cada petición se identifica solo por su token JWT.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/usuarios/registro", "/api/usuarios/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/pedidos/cotizar").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/productos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                // Las respuestas 401 y 403 salen con el mismo formato JSON que el resto de los errores.
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                escribirError(res, HttpServletResponse.SC_UNAUTHORIZED, "Debes iniciar sesión."))
                        .accessDeniedHandler((req, res, ex) ->
                                escribirError(res, HttpServletResponse.SC_FORBIDDEN, "No tienes permiso para realizar esta acción.")))
                .addFilterBefore(new JwtFiltro(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void escribirError(HttpServletResponse res, int status, String mensaje) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"mensaje\":\"" + mensaje + "\",\"errores\":{}}");
    }
}
