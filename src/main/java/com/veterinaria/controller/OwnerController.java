package com.veterinaria.controller;

import com.veterinaria.model.dto.OwnerDTO;
import com.veterinaria.service.OwnerService;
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
@RequestMapping("/api/v1/owners")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "3. Propietarios (Catálogo)", description = "Operaciones CRUD para la gestión de propietarios o clientes de la veterinaria")
public class OwnerController {

    private final OwnerService ownerService;

    @Operation(
            summary = "Registrar un nuevo propietario",
            description = "Crea un registro de cliente/dueño en el catálogo general."
    )
    @SecurityRequirement(name = "BearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Propietario creado con éxito"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o correo duplicado"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Prohibido - No cuenta con permisos suficientes")
    })
    @PostMapping
    public ResponseEntity<OwnerDTO> create(
            @RequestBody(
                    description = "Información del nuevo propietario",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = OwnerDTO.class),
                            examples = @ExampleObject(
                                    name = "Ejemplo Propietario",
                                    value = "{\n  \"firstName\": \"Carlos\",\n  \"lastName\": \"Mendoza\",\n  \"email\": \"carlos.mendoza@email.com\",\n  \"phone\": \"+52 55 9876 5432\",\n  \"address\": \"Av. Insurgentes Sur 1234, CDMX\"\n}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody OwnerDTO dto) {
        return new ResponseEntity<>(ownerService.create(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar información de un propietario",
            description = "Modifica los datos personales y de contacto de un propietario existente."
    )
    @SecurityRequirement(name = "BearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Propietario actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Propietario no encontrado con el ID indicado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<OwnerDTO> update(
            @Parameter(description = "ID único del propietario a actualizar", example = "1")
            @PathVariable Long id,
            @RequestBody(
                    description = "Datos actualizados del propietario",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = OwnerDTO.class),
                            examples = @ExampleObject(
                                    name = "Actualización Propietario",
                                    value = "{\n  \"firstName\": \"Carlos\",\n  \"lastName\": \"Mendoza García\",\n  \"email\": \"carlos.mendoza@email.com\",\n  \"phone\": \"+52 55 1122 3344\",\n  \"address\": \"Colonia Del Valle, CDMX\"\n}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody OwnerDTO dto) {
        return ResponseEntity.ok(ownerService.update(id, dto));
    }

    @Operation(
            summary = "Consultar propietario por ID",
            description = "Devuelve los datos de un cliente o dueño a partir de su ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Propietario encontrado"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Propietario no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<OwnerDTO> findById(
            @Parameter(description = "ID del propietario a consultar", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(ownerService.findById(id));
    }

    @Operation(
            summary = "Listar todos los propietarios",
            description = "Devuelve el catálogo completo de dueños registrados en el sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido")
    })
    @GetMapping
    public ResponseEntity<List<OwnerDTO>> findAll() {
        return ResponseEntity.ok(ownerService.findAll());
    }

    @Operation(
            summary = "Eliminar un propietario por ID",
            description = "Borra el registro del cliente y en cascada sus mascotas asociadas."
    )
    @SecurityRequirement(name = "BearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Propietario eliminado correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Propietario no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID del propietario a eliminar", example = "1")
            @PathVariable Long id) {
        ownerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
