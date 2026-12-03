package com.veterinaria.controller;

import com.veterinaria.model.dto.AuthResponseDTO;
import com.veterinaria.model.dto.LoginRequestDTO;
import com.veterinaria.model.dto.RegisterRequestDTO;
import com.veterinaria.model.dto.UserDTO;
import com.veterinaria.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "1. Autenticación", description = "Endpoints públicos para registro de usuarios e inicio de sesión para obtención del token JWT")
public class AuthController {

    private final AuthService authService;

    @Operation(
            summary = "Iniciar sesión y obtener Token JWT",
            description = "Valida las credenciales del usuario y retorna un token JWT válido para consumir endpoints protegidos."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa, token retornado"),
            @ApiResponse(responseCode = "400", description = "Petición inválida o campos vacíos"),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @RequestBody(
                    description = "Credenciales de acceso",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = LoginRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "Login Exitoso",
                                    value = "{\n  \"username\": \"admin\",\n  \"password\": \"admin123\"\n}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody LoginRequestDTO loginDto) {
        AuthResponseDTO response = authService.login(loginDto);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Registrar nuevo usuario",
            description = "Crea una nueva cuenta de usuario en el sistema con roles asignados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de registro inválidos"),
            @ApiResponse(responseCode = "409", description = "Conflicto - El ID, nombre de usuario o correo ya están registrados")
    })
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody(
                    description = "Datos de registro del usuario",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = RegisterRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "Nuevo Usuario",
                                    value = "{\n  \"username\": \"veterinario1\",\n  \"email\": \"vet1@veterinaria.com\",\n  \"password\": \"password123\",\n  \"roles\": [\"ROLE_USER\", \"ROLE_ADMIN\"]\n}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody RegisterRequestDTO registerDto) {
        String response = authService.register(registerDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
