package com.veterinaria.controller;

import com.veterinaria.model.dto.PetDTO;
import com.veterinaria.service.PetService;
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
@RequestMapping("/api/v1/pets")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "3. Mascotas (Catálogo)", description = "Operaciones CRUD para la gestión de pacientes caninos, felinos y otras mascotas")
public class PetController {

    private final PetService petService;

    @Operation(
            summary = "Registrar una nueva mascota",
            description = "Crea un registro de paciente vinculado a un propietario existente."
    )
    @SecurityRequirement(name = "BearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mascota creada con éxito"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "El propietario especificado no existe")
    })
    @PostMapping
    public ResponseEntity<PetDTO> create(
            @RequestBody(
                    description = "Información del nuevo paciente veterinario",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = PetDTO.class),
                            examples = @ExampleObject(
                                    name = "Ejemplo Mascota",
                                    value = "{\n  \"name\": \"Max\",\n  \"species\": \"Canino\",\n  \"breed\": \"Golden Retriever\",\n  \"age\": 3,\n  \"gender\": \"Macho\",\n  \"weight\": 28.5,\n  \"birthDate\": \"2023-04-15\",\n  \"ownerId\": 1\n}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody PetDTO dto) {
        return new ResponseEntity<>(petService.create(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar información de una mascota",
            description = "Modifica los datos clínicos básicos o dueño de una mascota existente."
    )
    @SecurityRequirement(name = "BearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Mascota o propietario no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<PetDTO> update(
            @Parameter(description = "ID único de la mascota", example = "1")
            @PathVariable Long id,
            @RequestBody(
                    description = "Datos actualizados de la mascota",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = PetDTO.class),
                            examples = @ExampleObject(
                                    name = "Actualizar Mascota",
                                    value = "{\n  \"name\": \"Max\",\n  \"species\": \"Canino\",\n  \"breed\": \"Golden Retriever\",\n  \"age\": 4,\n  \"gender\": \"Macho\",\n  \"weight\": 30.2,\n  \"birthDate\": \"2023-04-15\",\n  \"ownerId\": 1\n}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody PetDTO dto) {
        return ResponseEntity.ok(petService.update(id, dto));
    }

    @Operation(
            summary = "Consultar mascota por ID",
            description = "Devuelve el perfil y datos del paciente por su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PetDTO> findById(
            @Parameter(description = "ID de la mascota", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(petService.findById(id));
    }

    @Operation(
            summary = "Listar todas las mascotas",
            description = "Devuelve el catálogo de todos los pacientes registrados en la clínica."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de mascotas obtenido con éxito"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido")
    })
    @GetMapping
    public ResponseEntity<List<PetDTO>> findAll() {
        return ResponseEntity.ok(petService.findAll());
    }

    @Operation(
            summary = "Listar mascotas por propietario",
            description = "Filtra y devuelve todos los pacientes que pertenecen a un cliente específico."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascotas del propietario encontradas"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido")
    })
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<PetDTO>> findByOwnerId(
            @Parameter(description = "ID del propietario", example = "1")
            @PathVariable Long ownerId) {
        return ResponseEntity.ok(petService.findByOwnerId(ownerId));
    }

    @Operation(
            summary = "Eliminar mascota por ID",
            description = "Borra el registro de la mascota y sus citas médicas vinculadas."
    )
    @SecurityRequirement(name = "BearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mascota eliminada"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la mascota a eliminar", example = "1")
            @PathVariable Long id) {
        petService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
