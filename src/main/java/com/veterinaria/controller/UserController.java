package com.veterinaria.controller;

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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "2. Usuarios", description = "Operaciones CRUD para consultar, editar y eliminar usuarios registrados")
public class UserController {

    private final AuthService authService;

    @Operation(
            summary = "Listar todos los usuarios registrados",
            description = "Devuelve el listado de usuarios registrados en el sistema (sin exponer contraseñas)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de usuarios obtenido con éxito"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido")
    })
    @GetMapping
    public ResponseEntity<List<UserDTO>> findAll() {
        return ResponseEntity.ok(authService.findAllUsers());
    }

    @Operation(
            summary = "Consultar usuario por ID",
            description = "Devuelve los datos de un usuario registrado a partir de su ID (sin exponer la contraseña)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado con el ID indicado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> findById(
            @Parameter(description = "ID único del usuario a consultar", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(authService.findUserById(id));
    }

    @Operation(
            summary = "Actualizar usuario por ID",
            description = "Modifica el nombre de usuario, correo, contraseña o roles de un usuario existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflicto - El nombre de usuario o correo ya están en uso")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> update(
            @Parameter(description = "ID único del usuario a actualizar", example = "1")
            @PathVariable Long id,
            @RequestBody(
                    description = "Datos actualizados del usuario",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = RegisterRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "Actualizar Usuario",
                                    value = "{\n  \"username\": \"veterinario1\",\n  \"email\": \"vet1@veterinaria.com\",\n  \"password\": \"nuevaClave123\",\n  \"roles\": [\"ROLE_USER\"]\n}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody RegisterRequestDTO dto) {
        return ResponseEntity.ok(authService.updateUser(id, dto));
    }

    @Operation(
            summary = "Eliminar usuario por ID",
            description = "Elimina permanentemente una cuenta de usuario del sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID del usuario a eliminar", example = "1")
            @PathVariable Long id) {
        authService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
