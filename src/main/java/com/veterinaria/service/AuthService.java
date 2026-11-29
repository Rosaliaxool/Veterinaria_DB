package com.veterinaria.service;

import com.veterinaria.model.dto.AuthResponseDTO;
import com.veterinaria.model.dto.LoginRequestDTO;
import com.veterinaria.model.dto.RegisterRequestDTO;

public interface AuthService {
    AuthResponseDTO login(LoginRequestDTO loginDto);
    String register(RegisterRequestDTO registerDto);
}
