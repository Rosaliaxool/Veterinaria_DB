package com.veterinaria;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Veterinaria API - Sistema de Gestión de Mascotas y Citas Médicas",
                version = "1.0.0",
                description = "API REST completa para la gestión de propietarios, mascotas y consultas médicas veterinarias con arquitectura Maestro-Detalle y seguridad JWT.",
                contact = @Contact(
                        name = "Soporte Veterinario",
                        email = "admin@veterinaria.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                )
        )
)
@SecurityScheme(
        name = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer",
        description = "Ingresa tu token JWT obtenido en el endpoint /api/v1/auth/login para autorizar las peticiones (Ejemplo: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...)"
)
public class VeterinariaApplication {

    public static void main(String[] args) {
        SpringApplication.run(VeterinariaApplication.class, args);
    }
}
