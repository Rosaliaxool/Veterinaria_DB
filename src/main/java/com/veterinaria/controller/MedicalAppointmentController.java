package com.veterinaria.controller;

import com.veterinaria.model.dto.MedicalAppointmentDTO;
import com.veterinaria.service.MedicalAppointmentService;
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
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth") // Candado obligatorio en Swagger UI
@Tag(name = "4. Citas Médicas (Flujo Maestro-Detalle)", description = "Gestión integral de consultas veterinarias y persistencia en cascada de detalles y tratamientos")
public class MedicalAppointmentController {

    private final MedicalAppointmentService appointmentService;

    @Operation(
            summary = "Crear nueva cita médica con detalles (Maestro-Detalle en Cascada)",
            description = "Persiste la consulta médica (Maestro) junto con sus servicios, medicamentos y tratamientos (Detalle) automáticamente en una sola transacción mediante CascadeType.ALL."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita y detalles persistidos exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o sin detalles médicos"),
            @ApiResponse(responseCode = "401", description = "No autorizado - Requiere token JWT válido"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Mascota no encontrada con el ID proporcionado")
    })
    @PostMapping
    public ResponseEntity<MedicalAppointmentDTO> create(
            @RequestBody(
                    description = "JSON Maestro-Detalle con información de la consulta y lista de tratamientos/medicamentos",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = MedicalAppointmentDTO.class),
                            examples = @ExampleObject(
                                    name = "Ejemplo Completo Maestro-Detalle",
                                    value = "{\n" +
                                            "  \"appointmentDate\": \"2026-12-01T10:30:00\",\n" +
                                            "  \"reason\": \"Chequeo general anual y desparasitacion\",\n" +
                                            "  \"veterinarianName\": \"Dra. Sofia Morales\",\n" +
                                            "  \"status\": \"SCHEDULED\",\n" +
                                            "  \"petId\": 1,\n" +
                                            "  \"details\": [\n" +
                                            "    {\n" +
                                            "      \"treatmentDescription\": \"Consulta clinica general y revision de signos vitales\",\n" +
                                            "      \"medication\": \"Ninguno\",\n" +
                                            "      \"dosage\": \"N/A\",\n" +
                                            "      \"quantity\": 1,\n" +
                                            "      \"unitPrice\": 350.00\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"treatmentDescription\": \"Aplicacion de desparasitante interno de amplio espectro\",\n" +
                                            "      \"medication\": \"Drontal Plus Canino\",\n" +
                                            "      \"dosage\": \"1 tableta oral de 10mg\",\n" +
                                            "      \"quantity\": 1,\n" +
                                            "      \"unitPrice\": 180.50\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"treatmentDescription\": \"Vacuna antirrabica anual con certificado\",\n" +
                                            "      \"medication\": \"Rabisin 1ml\",\n" +
                                            "      \"dosage\": \"1 ampolleta subcutanea\",\n" +
                                            "      \"quantity\": 1,\n" +
                                            "      \"unitPrice\": 250.00\n" +
                                            "    }\n" +
                                            "  ]\n" +
                                            "}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody MedicalAppointmentDTO dto) {
        return new ResponseEntity<>(appointmentService.create(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar cita médica y sus detalles",
            description = "Modifica la cita y sincroniza sus detalles (adición, actualización o remoción automática por orphanRemoval)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita médica actualizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso prohibido"),
            @ApiResponse(responseCode = "404", description = "Cita médica o mascota no encontrada")
    })
    @PutMapping("/{id}")
    public ResponseEntity<MedicalAppointmentDTO> update(
            @Parameter(description = "ID de la cita médica a actualizar", example = "1")
            @PathVariable Long id,
            @RequestBody(
                    description = "Estructura Maestro-Detalle actualizada",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = MedicalAppointmentDTO.class),
                            examples = @ExampleObject(
                                    name = "Actualización con Nuevo Tratamiento",
                                    value = "{\n" +
                                            "  \"appointmentDate\": \"2026-12-01T11:00:00\",\n" +
                                            "  \"reason\": \"Chequeo general y curacion de herida en pata\",\n" +
                                            "  \"veterinarianName\": \"Dra. Sofia Morales\",\n" +
                                            "  \"status\": \"COMPLETED\",\n" +
                                            "  \"petId\": 1,\n" +
                                            "  \"details\": [\n" +
                                            "    {\n" +
                                            "      \"treatmentDescription\": \"Consulta clinica y curacion menor\",\n" +
                                            "      \"medication\": \"Clorhexidina solucion 2%\",\n" +
                                            "      \"dosage\": \"Aplicacion topica\",\n" +
                                            "      \"quantity\": 1,\n" +
                                            "      \"unitPrice\": 400.00\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"treatmentDescription\": \"Antibiotico post-curacion\",\n" +
                                            "      \"medication\": \"Amoxicilina con acido clavulanico\",\n" +
                                            "      \"dosage\": \"Cada 12 horas por 7 dias\",\n" +
                                            "      \"quantity\": 2,\n" +
                                            "      \"unitPrice\": 150.00\n" +
                                            "    }\n" +
                                            "  ]\n" +
                                            "}"
                            )
                    )
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody MedicalAppointmentDTO dto) {
        return ResponseEntity.ok(appointmentService.update(id, dto));
    }

    @Operation(
            summary = "Consultar cita médica por ID (con sus detalles)",
            description = "Devuelve el objeto Maestro con toda la colección anidada de detalles y el costo total recalculado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita médica recuperada con éxito"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "404", description = "Cita médica no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MedicalAppointmentDTO> findById(
            @Parameter(description = "ID de la cita médica", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.findById(id));
    }

    @Operation(
            summary = "Listar todas las citas médicas",
            description = "Obtiene el listado completo de todas las consultas registradas con sus tratamientos."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de citas obtenido con éxito"),
            @ApiResponse(responseCode = "401", description = "No autorizado")
    })
    @GetMapping
    public ResponseEntity<List<MedicalAppointmentDTO>> findAll() {
        return ResponseEntity.ok(appointmentService.findAll());
    }

    @Operation(
            summary = "Listar historial de citas por mascota",
            description = "Permite ver el expediente clínico y todas las consultas que ha tenido una mascota particular."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Expediente de citas recuperado exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado")
    })
    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<MedicalAppointmentDTO>> findByPetId(
            @Parameter(description = "ID de la mascota", example = "1")
            @PathVariable Long petId) {
        return ResponseEntity.ok(appointmentService.findByPetId(petId));
    }

    @Operation(
            summary = "Eliminar cita médica por ID",
            description = "Elimina la cita maestra y automáticamente todos sus detalles asociados en cascada."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita y sus detalles eliminados correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID de la cita a eliminar", example = "1")
            @PathVariable Long id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
