package com.veterinaria.model.dto;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDTO {

    private String accessToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private String username;
    private Set<String> roles;
}
