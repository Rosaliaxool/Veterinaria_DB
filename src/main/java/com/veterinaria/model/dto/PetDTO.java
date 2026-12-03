package com.veterinaria.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetDTO {

    private Long id;

    @NotBlank(message = "El nombre de la mascota es requerido")
    private String name;

    @NotBlank(message = "La especie es requerida (Canino, Felino, etc.)")
    private String species;

    private String breed;
    private Integer age;
    private String gender;
    private Double weight;
    private LocalDate birthDate;

    @NotNull(message = "El ID del dueño es requerido")
    private Long ownerId;

    private String ownerName;

    private Long secondaryOwnerId;

    private String secondaryOwnerName;
}
