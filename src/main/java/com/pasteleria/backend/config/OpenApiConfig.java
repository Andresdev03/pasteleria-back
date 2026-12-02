package com.pasteleria.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Datos que muestra Swagger (http://localhost:8080/swagger-ui.html).
 * Se declara el esquema "bearerAuth" para que el botón "Authorize" de Swagger permita pegar un token JWT
 * y probar los endpoints protegidos.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiPasteleria() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Pastelería Mil Sabores")
                        .version("1.0")
                        .description("Productos, usuarios (JWT) y pedidos de la Pastelería Mil Sabores."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
