package com.veterinaria.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerDTO {

    private Long id;

    @NotBlank(message = "El nombre es requerido")
    private String firstName;

    @NotBlank(message = "El apellido es requerido")
    private String lastName;

    @NotBlank(message = "El correo electrónico es requerido")
    @Email(message = "Formato de correo electrónico no válido")
    private String email;

    @NotBlank(message = "El teléfono es requerido")
    private String phone;

    private String address;
}
