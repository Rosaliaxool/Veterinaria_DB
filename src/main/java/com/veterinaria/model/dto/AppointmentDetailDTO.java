package com.veterinaria.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDetailDTO {

    private Long id;

    @NotBlank(message = "La descripción del tratamiento es requerida")
    private String treatmentDescription;

    private String medication;

    private String dosage;

    @NotNull(message = "La cantidad es requerida")
    private Integer quantity;

    @NotNull(message = "El precio unitario es requerido")
    @DecimalMin(value = "0.0", inclusive = true, message = "El precio unitario debe ser mayor o igual a 0")
    private BigDecimal unitPrice;

    private BigDecimal subtotal;
}
