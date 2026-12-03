package com.veterinaria.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalAppointmentDTO {

    private Long id;

    @NotNull(message = "La fecha y hora de la cita es requerida")
    private LocalDateTime appointmentDate;

    @NotBlank(message = "El motivo de la cita es requerido")
    private String reason;

    @NotBlank(message = "El nombre del veterinario es requerido")
    private String veterinarianName;

    private String status;

    private BigDecimal totalAmount;

    @NotNull(message = "El ID de la mascota es requerido")
    private Long petId;

    private Long ownerId;

    private String petName;
    private String ownerName;

    @NotEmpty(message = "La cita debe incluir al menos un detalle de atención médica")
    @Valid
    private List<AppointmentDetailDTO> details;
}
